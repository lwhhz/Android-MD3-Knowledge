package com.androidmd3.prism.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri

/**
 * 轻量持久化：授权文件夹 Uri、收藏集合、界面偏好。
 *
 * 用 SharedPreferences 而不是 DataStore：这里只有 6 个标量键和 1 个字符串集合，
 * 引入 DataStore 会额外带 coroutine/protobuf 依赖，与本项目「少依赖、官方组件优先」的取舍不符。
 */
class PrismPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var treeUri: Uri?
        get() = prefs.getString(KEY_TREE_URI, null)?.let(Uri::parse)
        set(value) = prefs.edit().apply {
            if (value == null) remove(KEY_TREE_URI) else putString(KEY_TREE_URI, value.toString())
        }.apply()

    var folderLabel: String?
        get() = prefs.getString(KEY_FOLDER_LABEL, null)
        set(value) = prefs.edit().apply {
            if (value == null) remove(KEY_FOLDER_LABEL) else putString(KEY_FOLDER_LABEL, value)
        }.apply()

    var readOnly: Boolean
        get() = prefs.getBoolean(KEY_READ_ONLY, false)
        set(value) = prefs.edit().putBoolean(KEY_READ_ONLY, value).apply()

    var favorites: Set<String>
        get() = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet(KEY_FAVORITES, value).apply()

    var gridColumns: Int
        get() = prefs.getInt(KEY_COLUMNS, 3)
        set(value) = prefs.edit().putInt(KEY_COLUMNS, value).apply()

    var dynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, value).apply()

    var expressiveMotion: Boolean
        get() = prefs.getBoolean(KEY_EXPRESSIVE_MOTION, true)
        set(value) = prefs.edit().putBoolean(KEY_EXPRESSIVE_MOTION, value).apply()

    var sortMode: SortMode
        get() = runCatching { SortMode.valueOf(prefs.getString(KEY_SORT, null) ?: "") }
            .getOrDefault(SortMode.Newest)
        set(value) = prefs.edit().putString(KEY_SORT, value.name).apply()

    private companion object {
        const val FILE = "prism_prefs"
        const val KEY_TREE_URI = "tree_uri"
        const val KEY_FOLDER_LABEL = "folder_label"
        const val KEY_READ_ONLY = "read_only"
        const val KEY_FAVORITES = "favorites"
        const val KEY_COLUMNS = "grid_columns"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_EXPRESSIVE_MOTION = "expressive_motion"
        const val KEY_SORT = "sort_mode"
    }
}
