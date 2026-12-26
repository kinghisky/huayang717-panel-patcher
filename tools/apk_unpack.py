#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
apk_unpack.py  ——  解包 APK，保留原始压缩方式记录，跳过旧签名

与普通解压的区别：
  1) 跳过 META-INF/ 与目录条目（重打包后由 apksigner 重新生成签名）；
  2) 同时把原始 APK 的每个条目信息（压缩方式/CRC/大小）写入 manifest JSON，
     供 apk_repack.py 复刻压缩方式，避免"重打包后结构漂移"。

用法：
  python3 tools/apk_unpack.py <input.apk> <outdir> [--keep-meta]
"""

import argparse
import json
import os
import sys
import zipfile


def main():
    ap = argparse.ArgumentParser(description="解包 APK")
    ap.add_argument("apk", help="输入 APK")
    ap.add_argument("outdir", help="输出目录")
    ap.add_argument("--keep-meta", action="store_true", help="保留 META-INF/（默认跳过）")
    a = ap.parse_args()

    if not os.path.isfile(a.apk):
        print("错误: APK 不存在: " + a.apk)
        return 2

    entries = []
    with zipfile.ZipFile(a.apk) as z:
        infos = z.infolist()
        for info in infos:
            name = info.filename
            if name.endswith("/"):
                continue
            if (not a.keep_meta) and name.startswith("META-INF/"):
                continue
            out = os.path.join(a.outdir, name.replace("/", os.sep))
            os.makedirs(os.path.dirname(out), exist_ok=True)
            with z.open(info) as src, open(out, "wb") as dst:
                dst.write(src.read())
            entries.append({
                "name": name,
                "compress_type": info.compress_type,
                "crc": info.CRC,
                "file_size": info.file_size,
                "compress_size": info.compress_size,
            })

    os.makedirs(a.outdir, exist_ok=True)
    meta = {
        "source_apk": os.path.abspath(a.apk),
        "entry_count": len(entries),
        "entries": entries,
    }
    meta_path = os.path.join(a.outdir, ".unpack_meta.json")
    with open(meta_path, "w", encoding="utf-8") as f:
        json.dump(meta, f, ensure_ascii=False, indent=2)

    total = sum(e["file_size"] for e in entries)
    print("解包完成: %d 个条目, 未压缩合计 %d 字节" % (len(entries), total))
    print("输出目录: " + os.path.abspath(a.outdir))
    print("元数据  : " + os.path.abspath(meta_path))
    return 0


if __name__ == "__main__":
    sys.exit(main())
