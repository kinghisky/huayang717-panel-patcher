#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
axml_edit.py —— 轻量 AndroidManifest.xml（二进制 AXML）注入器。

只做一件事：在 <application> 结束标签前插入若干组件元素（activity / receiver
及其 intent-filter），并把需要的新字符串追加进字符串池。不改动 resources.arsc、
不反编译其它资源，因此对原包破坏面极小。

依赖零第三方库；用 aapt2 dump xmltree 做注入前后的结构校验。

公开接口：
    inject_components(axml_bytes, components) -> new_axml_bytes
    where components = [Component, ...]
"""
import struct
import sys

# ---------------------------------------------------------------------------
# 常量
# ---------------------------------------------------------------------------
RES_XML_TYPE = 0x0003
RES_STRING_POOL_TYPE = 0x0001
RES_XML_RESOURCE_MAP_TYPE = 0x0180
RES_XML_START_NAMESPACE_TYPE = 0x0100
RES_XML_END_NAMESPACE_TYPE = 0x0101
RES_XML_START_ELEMENT_TYPE = 0x0102
RES_XML_END_ELEMENT_TYPE = 0x0103

FLAG_UTF8 = 0x00000100
FLAG_SORTED = 0x00000001

TYPE_STRING = 0x03
TYPE_INT_DEC = 0x10
TYPE_INT_BOOLEAN = 0x12

NO_ENTRY = 0xFFFFFFFF

# android 标准属性资源 ID
ATTR_ID_LABEL = 0x01010001
ATTR_ID_ICON = 0x01010002
ATTR_ID_NAME = 0x01010003
ATTR_ID_ENABLED = 0x0101000e
ATTR_ID_EXPORTED = 0x01010010
ATTR_ID_PROCESS = 0x01010011
ATTR_ID_AUTHORITIES = 0x01010018

ANDROID_NS_URI = "http://schemas.android.com/apk/res/android"

# 标准 android 属性资源 ID -> 属性名；原包未使用某属性时需补进字符串池和 resource map
RES_ATTR_NAMES = {
    ATTR_ID_LABEL: "label",
    ATTR_ID_ICON: "icon",
    ATTR_ID_NAME: "name",
    ATTR_ID_ENABLED: "enabled",
    ATTR_ID_EXPORTED: "exported",
    ATTR_ID_PROCESS: "process",
    ATTR_ID_AUTHORITIES: "authorities",
}


# ---------------------------------------------------------------------------
# 字符串池
# ---------------------------------------------------------------------------
def _decode_len8(buf, pos):
    n = buf[pos]
    if n & 0x80:
        n = ((n & 0x7F) << 8) | buf[pos + 1]
        return n, pos + 2
    return n, pos + 1


def _decode_len16(buf, pos):
    n = struct.unpack_from("<H", buf, pos)[0]
    if n & 0x8000:
        n2 = struct.unpack_from("<H", buf, pos + 2)[0]
        n = ((n & 0x7FFF) << 16) | n2
        return n, pos + 4
    return n, pos + 2


def _encode_len8(n):
    if n > 0x7F:
        return bytes([(n >> 8) | 0x80, n & 0xFF])
    return bytes([n])


def _encode_len16(n):
    if n > 0x7FFF:
        return struct.pack("<HH", (n >> 16) | 0x8000, n & 0xFFFF)
    return struct.pack("<H", n)


def _read_utf8_string(data, off):
    utf16_len, p = _decode_len8(data, off)
    utf8_len, p = _decode_len8(data, p)
    raw = data[p:p + utf8_len]
    return raw.decode("utf-8", "replace")


def _read_utf16_string(data, off):
    n, p = _decode_len16(data, off)
    raw = data[p:p + n * 2]
    return raw.decode("utf-16-le", "replace")


def _enc_utf8_string(s):
    b = s.encode("utf-8")
    u16 = len(s.encode("utf-16-le")) // 2
    return _encode_len8(u16) + _encode_len8(len(b)) + b + b"\x00"


def _enc_utf16_string(s):
    b = s.encode("utf-16-le")
    u16 = len(b) // 2
    return _encode_len16(u16) + b + b"\x00\x00"


class StringPool(object):
    def __init__(self, strings, utf8, flags=0, style_offsets=None, styles=b""):
        self.strings = list(strings)
        self.utf8 = utf8
        self.flags = flags
        self.style_offsets = list(style_offsets or [])
        self.styles = styles

    @property
    def style_count(self):
        return len(self.style_offsets)

    @classmethod
    def parse(cls, data, chunk_off):
        (ctype, hsize, csize) = struct.unpack_from("<HHI", data, chunk_off)
        assert ctype == RES_STRING_POOL_TYPE, "not a string pool"
        string_count, style_count, flags, strings_start, styles_start = \
            struct.unpack_from("<IIIII", data, chunk_off + 8)
        utf8 = bool(flags & FLAG_UTF8)
        offs = []
        p = chunk_off + hsize
        for i in range(string_count):
            offs.append(struct.unpack_from("<I", data, p + i * 4)[0])
        data_start = chunk_off + strings_start
        strings = []
        for off in offs:
            if utf8:
                strings.append(_read_utf8_string(data, data_start + off))
            else:
                strings.append(_read_utf16_string(data, data_start + off))
        style_offsets = []
        styles = b""
        if style_count and styles_start:
            # style 偏移表紧跟 string 偏移表；stylesStart 指向 style 数据区
            soff = chunk_off + hsize + string_count * 4
            style_offsets = list(struct.unpack_from("<%dI" % style_count, data, soff))
            styles = data[chunk_off + styles_start:chunk_off + csize]
        return cls(strings, utf8, flags, style_offsets, styles), (chunk_off, csize)

    def index_of(self, s):
        try:
            return self.strings.index(s)
        except ValueError:
            return -1

    def add(self, s):
        i = self.index_of(s)
        if i >= 0:
            return i
        self.strings.append(s)
        return len(self.strings) - 1

    def encode(self):
        string_count = len(self.strings)
        # 偏移表 + 字符串数据
        offsets = []
        payload = bytearray()
        for s in self.strings:
            off = len(payload)
            offsets.append(off)
            if self.utf8:
                payload += _enc_utf8_string(s)
            else:
                payload += _enc_utf16_string(s)
            while len(payload) % 4 != 0:
                payload += b"\x00"
        # styles 原样保留
        styles_block = self.styles if self.style_count else b""
        header_size = 28
        offsets_size = string_count * 4 + self.style_count * 4
        strings_start = header_size + offsets_size
        styles_start = strings_start + len(payload) if self.style_count else 0
        size = strings_start + len(payload) + len(styles_block)
        pad = (-size) % 4
        size += pad

        out = bytearray()
        # 保留原池 flags（如 UTF-8）；追加字符串会破坏字典序，故清除 SORTED 标志
        flags = (self.flags | (FLAG_UTF8 if self.utf8 else 0)) & ~FLAG_SORTED
        out += struct.pack("<HHIIIIII", RES_STRING_POOL_TYPE, header_size, size,
                           string_count, self.style_count, flags,
                           strings_start, styles_start)
        for o in offsets:
            out += struct.pack("<I", o)
        for o in self.style_offsets:
            out += struct.pack("<I", o)
        out += payload
        out += styles_block
        out += b"\x00" * pad
        return bytes(out)


# ---------------------------------------------------------------------------
# AXML 主体
# ---------------------------------------------------------------------------
class Axml(object):
    def __init__(self, data):
        self.raw = data
        ctype, hsize, csize = struct.unpack_from("<HHI", data, 0)
        assert ctype == RES_XML_TYPE, "not an AXML file"
        self.file_header = struct.unpack_from("<HHI", data, 0)

        # 字符串池紧跟文件头
        self.pool, (pool_off, pool_size) = StringPool.parse(data, hsize)
        body_start = hsize + pool_size
        self.body = bytearray(data[body_start:])

        # 资源映射（与字符串池前段一一对应）
        self.resmap = []
        rm_type, rm_hsize, rm_size = struct.unpack_from("<HHI", self.body, 0)
        if rm_type == RES_XML_RESOURCE_MAP_TYPE:
            n = (rm_size - rm_hsize) // 4
            for i in range(n):
                self.resmap.append(struct.unpack_from("<I", self.body, rm_hsize + i * 4)[0])
            self.resmap_chunk_size = rm_size
        else:
            self.resmap_chunk_size = 0

        self.ns_uri_idx = self._find_android_ns()

    def _find_android_ns(self):
        off = 0
        body = self.body
        while off < len(body):
            ctype, hsize, csize = struct.unpack_from("<HHI", body, off)
            if ctype == RES_XML_START_NAMESPACE_TYPE:
                prefix = struct.unpack_from("<i", body, off + 16)[0]
                uri = struct.unpack_from("<i", body, off + 20)[0]
                if uri >= 0 and self.pool.strings[uri] == ANDROID_NS_URI:
                    return uri
            off += csize
        return -1

    def attr_name_index(self, res_id):
        """
        由资源 ID 反查属性名字符串索引；若原包未声明该属性（如 android:authorities），
        则把标准属性名追加到字符串池与 resource map 末尾，保持两者前段严格平行。
        """
        for i, rid in enumerate(self.resmap):
            if rid == res_id and i < len(self.pool.strings):
                return i
        name = RES_ATTR_NAMES.get(res_id)
        if name is None:
            raise RuntimeError("无法为属性 0x%08x 推断属性名" % res_id)
        # 必须在追加任何普通字符串（组件名 / 动作名）之前调用，确保池前段与 resmap 对齐
        while len(self.resmap) < len(self.pool.strings):
            self.resmap.append(0)
        idx = len(self.pool.strings)
        self.pool.strings.append(name)
        self.resmap.append(res_id)
        return idx

    def _iter_chunks(self):
        off = 0
        body = self.body
        while off < len(body):
            ctype, hsize, csize = struct.unpack_from("<HHI", body, off)
            yield off, ctype, hsize, csize
            if csize == 0:
                break
            off += csize

    def find_application_end(self):
        """返回 <application> 结束标签 chunk 的起始偏移。"""
        body = self.body
        depth = 0
        started = False
        app_name_idx = self.pool.index_of("application")
        for off, ctype, hsize, csize in self._iter_chunks():
            if ctype == RES_XML_START_ELEMENT_TYPE:
                name_idx = struct.unpack_from("<i", body, off + 20)[0]
                if not started and name_idx == app_name_idx:
                    started = True
                    depth = 1
                    continue
                if started:
                    depth += 1
            elif ctype == RES_XML_END_ELEMENT_TYPE:
                if started:
                    depth -= 1
                    if depth == 0:
                        return off
        raise RuntimeError("未找到 <application> 的结束标签")

    def find_application_start(self):
        """返回 <application> 起始标签 chunk 的起始偏移（用于在它之前插 <uses-permission>）。"""
        body = self.body
        app_name_idx = self.pool.index_of("application")
        for off, ctype, hsize, csize in self._iter_chunks():
            if ctype == RES_XML_START_ELEMENT_TYPE:
                name_idx = struct.unpack_from("<i", body, off + 20)[0]
                if name_idx == app_name_idx:
                    return off
        raise RuntimeError("未找到 <application> 的起始标签")

    def _tag_name(self, off):
        idx = struct.unpack_from("<i", self.body, off + 20)[0]
        return self.pool.strings[idx] if 0 <= idx < len(self.pool.strings) else ""

    def _attr_values(self, off, hsize):
        """解析一个 START_ELEMENT 的字符串型属性，返回 {属性名: 字符串值}。"""
        if hsize < 16 or off + 36 > len(self.body):
            return {}
        astart, asize, acount = struct.unpack_from("<HHH", self.body, off + 24)
        if asize < 20:
            return {}
        p = off + 16 + astart
        out = {}
        for i in range(acount):
            ap = p + i * asize
            ans, aname, araw = struct.unpack_from("<iiI", self.body, ap)
            dsize, res0, dtype, adata = struct.unpack_from("<HBBI", self.body, ap + 12)
            if dtype == TYPE_STRING and 0 <= adata < len(self.pool.strings):
                key = self.pool.strings[aname]
                out[key] = self.pool.strings[adata]
        return out

    def existing_components(self):
        """已声明的 (tag, android:name) 集合，用于幂等注入。"""
        names = set()
        for off, ctype, hsize, csize in self._iter_chunks():
            if ctype == RES_XML_START_ELEMENT_TYPE:
                vals = self._attr_values(off, hsize)
                if "name" in vals:
                    names.add((self._tag_name(off), vals["name"]))
        return names

    def existing_permissions(self):
        """已声明的 <uses-permission android:name> 集合。"""
        perms = set()
        for off, ctype, hsize, csize in self._iter_chunks():
            if ctype == RES_XML_START_ELEMENT_TYPE and self._tag_name(off) == "uses-permission":
                vals = self._attr_values(off, hsize)
                if "name" in vals:
                    perms.add(vals["name"])
        return perms

    # -- 元素构造 ---------------------------------------------------------
    def _start_element(self, tag, line, attrs):
        """attrs: list of (ns_idx, name_idx, raw_idx, data_type, data)"""
        name_idx = self.pool.add(tag)
        body = struct.pack("<HHI", RES_XML_START_ELEMENT_TYPE, 16, 0)
        body += struct.pack("<iI", line, NO_ENTRY)
        body += struct.pack("<i", -1)              # ns
        body += struct.pack("<i", name_idx)        # name
        body += struct.pack("<HHHHHH", 0x14, 0x14, len(attrs), 0, 0, 0)
        for (ans, aname, araw, dtype, adata) in attrs:
            body += struct.pack("<iiI", ans, aname, araw)
            body += struct.pack("<HBBI", 8, 0, dtype, adata)
        size = len(body)
        # 回填 size 字段（前 8 字节中的 size）
        body = struct.pack("<HHI", RES_XML_START_ELEMENT_TYPE, 16, size) + body[8:]
        return body

    def _end_element(self, tag, line):
        name_idx = self.pool.add(tag)
        body = struct.pack("<HHI", RES_XML_END_ELEMENT_TYPE, 16, 24)
        body += struct.pack("<iI", line, NO_ENTRY)
        body += struct.pack("<i", -1)
        body += struct.pack("<i", name_idx)
        return body

    def _attr(self, res_id, value, vtype=TYPE_STRING):
        if self.ns_uri_idx < 0:
            raise RuntimeError("manifest 缺少 android 命名空间声明")
        name_idx = self.attr_name_index(res_id)
        if vtype == TYPE_STRING:
            data = self.pool.add(value)
            raw = data
        elif vtype == TYPE_INT_BOOLEAN:
            data = 0xFFFFFFFF if value else 0
            raw = NO_ENTRY
        else:
            data = value
            raw = NO_ENTRY
        return (self.ns_uri_idx, name_idx, raw, vtype, data)

    def build_component(self, comp):
        """comp: dict(tag, name, exported, label, authorities?, actions[])"""
        out = bytearray()
        line = 1
        attrs = [self._attr(ATTR_ID_NAME, comp["name"])]
        if comp.get("label"):
            attrs.append(self._attr(ATTR_ID_LABEL, comp["label"]))
        if comp.get("authorities"):
            attrs.append(self._attr(ATTR_ID_AUTHORITIES, comp["authorities"]))
        attrs.append(self._attr(ATTR_ID_EXPORTED, comp.get("exported", True),
                                TYPE_INT_BOOLEAN))
        out += self._start_element(comp["tag"], line, attrs)
        if comp.get("actions"):
            out += self._start_element("intent-filter", line, [])
            for act in comp["actions"]:
                out += self._start_element("action", line,
                                           [self._attr(ATTR_ID_NAME, act)])
                out += self._end_element("action", line)
            out += self._start_element("category", line,
                                       [self._attr(ATTR_ID_NAME,
                                                   "android.intent.category.DEFAULT")])
            out += self._end_element("category", line)
            out += self._end_element("intent-filter", line)
        out += self._end_element(comp["tag"], line)
        return bytes(out)

    def build_permission(self, name):
        """构造 <uses-permission android:name="..."/> 元素（插在 <application> 之前）。"""
        out = bytearray()
        line = 1
        out += self._start_element("uses-permission", line, [self._attr(ATTR_ID_NAME, name)])
        out += self._end_element("uses-permission", line)
        return bytes(out)

    def inject(self, components, permissions=None):
        """在 <application> 结束标签前插入组件，在其起始标签前插入权限声明（幂等）。"""
        permissions = permissions or []
        app_start = self.find_application_start()
        app_end = self.find_application_end()

        # 先收集已有声明再构造新元素：重复执行不会插入同名组件 / 权限
        existing = self.existing_components()
        existing_perms = self.existing_permissions()

        # 预注册所需 android 属性名到字符串池前段 + resource map，
        # 必须在 build_component 追加普通字符串之前完成，保证两者索引严格对应。
        for comp in components:
            if (comp["tag"], comp["name"]) in existing:
                continue
            ids = [ATTR_ID_NAME, ATTR_ID_EXPORTED]
            if comp.get("label"):
                ids.append(ATTR_ID_LABEL)
            if comp.get("authorities"):
                ids.append(ATTR_ID_AUTHORITIES)
            for rid in ids:
                self.attr_name_index(rid)
        for p in permissions:
            if p not in existing_perms:
                self.attr_name_index(ATTR_ID_NAME)

        comp_payload = bytearray()
        for comp in components:
            if (comp["tag"], comp["name"]) in existing:
                continue
            comp_payload += self.build_component(comp)

        perm_payload = bytearray()
        for p in permissions:
            if p in existing_perms:
                continue
            perm_payload += self.build_permission(p)

        body = bytearray(self.body)
        # 先插靠后的组件（application 结束标签前），再插靠前的权限（application 起始标签前），
        # 保证前一处偏移不受后一处插入影响。
        body = body[:app_end] + comp_payload + body[app_end:]
        body = body[:app_start] + perm_payload + body[app_start:]

        # 若新增了属性名，重建 resource map chunk（与池前段等长）
        if self.resmap:
            rm = struct.pack("<HHI", RES_XML_RESOURCE_MAP_TYPE, 8, 8 + 4 * len(self.resmap))
            rm += b"".join(struct.pack("<I", rid) for rid in self.resmap)
            body = bytearray(rm) + bytes(body[self.resmap_chunk_size:])

        pool_bytes = self.pool.encode()
        header = struct.pack("<HHI", RES_XML_TYPE, 8, 8 + len(pool_bytes) + len(body))
        return header + pool_bytes + bytes(body)


# ---------------------------------------------------------------------------
# 高层接口
# ---------------------------------------------------------------------------
DEFAULT_COMPONENTS = [
    {
        "tag": "activity",
        "name": "com.huayang.hudcontrol.HudControlActivity",
        "label": "HUD控制",
        "exported": True,
        "actions": ["com.huayang.hudcontrol.action.SHOW_CONTROL"],
    },
    {
        "tag": "receiver",
        "name": "com.huayang.hudcontrol.HudControlReceiver",
        "label": "HUD控制入口",
        "exported": True,
        "actions": ["com.huayang.hudcontrol.action.SHOW_CONTROL"],
    },
    {
        # 全局高德帧接收器：静态注册，进程级常驻，收下高德每一帧导航数据
        "tag": "receiver",
        "name": "com.huayang.hudcontrol.AmapFrameReceiver",
        "label": "HUD导航帧接收",
        "exported": False,
        "actions": ["AUTONAVI_STANDARD_BROADCAST_SEND"],
    },
    {
        # 开机自启：系统保护广播，O+ 静态注册亦可收到，用于恢复全局收帧器与副屏
        "tag": "receiver",
        "name": "com.huayang.hudcontrol.HudBootReceiver",
        "label": "HUD开机自启",
        "exported": False,
        "actions": ["android.intent.action.BOOT_COMPLETED",
                    "android.intent.action.QUICKBOOT_POWERON"],
    },
    {
        # 进程启动探针：随进程创建自动实例化，装入“打开高德即自动投屏”的界面监听
        "tag": "provider",
        "name": "com.huayang.hudcontrol.HudAutoStartProvider",
        "authorities": "com.autonavi.amapauto.hud.autostart",
        "exported": False,
    },
    {
        # 多屏模块的服务组件：悬浮地图控制（随模块按需启动，无 intent-filter 不会自启）
        "tag": "service",
        "name": "autohelper.floatmap.FloatMapControlService",
        "exported": True,
    },
]

# <manifest> 级权限声明（插在 <application> 之前，只需 name 属性）
DEFAULT_PERMISSIONS = [
    "android.permission.RECEIVE_BOOT_COMPLETED",
    "android.permission.RECORD_AUDIO",
    "android.car.permission.CAR_VENDOR_EXTENSION",
]


def inject_manifest_file(src_path, dst_path, components=None, permissions=None):
    with open(src_path, "rb") as f:
        data = f.read()
    comps = components if components is not None else DEFAULT_COMPONENTS
    perms = permissions if permissions is not None else DEFAULT_PERMISSIONS
    out = Axml(data).inject(comps, perms)
    with open(dst_path, "wb") as f:
        f.write(out)
    return len(data), len(out)


if __name__ == "__main__":
    if len(sys.argv) != 3:
        print("用法: python3 axml_edit.py <源AndroidManifest.xml> <输出>")
        sys.exit(2)
    a, b = inject_manifest_file(sys.argv[1], sys.argv[2])
    print("注入完成：%d -> %d 字节" % (a, b))
