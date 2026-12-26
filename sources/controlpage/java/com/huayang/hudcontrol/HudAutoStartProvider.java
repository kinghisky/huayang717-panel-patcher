package com.huayang.hudcontrol;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

/**
 * 进程启动探针：随高德进程被系统创建时自动实例化。
 *
 * <p>它不承载任何数据（query / insert / update / delete 一律返回空），
 * 唯一职责是在 {@link #onCreate()} 里把界面监听装进本进程，
 * 使“打开高德即自动投屏”无需依赖任何广播、入口或用户操作。
 *
 * <p>系统在创建进程时会实例化清单里声明的全部 ContentProvider（无论是否有人访问），
 * 时机早于首个 Activity 启动，因此这里注册的界面监听能捕获到高德的第一个界面。
 *
 * <p>声明见 AndroidManifest.xml 中注入的 &lt;provider&gt; 节点：
 * name 为本类，authorities 为包内唯一标识，exported=false。
 */
public final class HudAutoStartProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx != null) {
            HudAutoStart.install(ctx.getApplicationContext());
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
