package com.androidmd3.voyage.data

import android.content.Context

/**
 * 演示工程的最小依赖注入：两个进程级单例。
 * 不做 DI 框架；Repository 与设置必须跨屏共享同一份状态。
 */
object ServiceLocator {

    @Volatile
    private var tripRepository: TripRepository? = null

    @Volatile
    private var settingsRepository: SettingsRepository? = null

    fun trips(context: Context): TripRepository = tripRepository ?: synchronized(this) {
        tripRepository ?: TripRepository(context.applicationContext).also { tripRepository = it }
    }

    fun settings(context: Context): SettingsRepository = settingsRepository ?: synchronized(this) {
        settingsRepository ?: SettingsRepository(context.applicationContext).also { settingsRepository = it }
    }
}
