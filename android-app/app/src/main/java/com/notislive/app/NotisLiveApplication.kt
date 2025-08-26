package com.notislive.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.content.getSystemService

class NotisLiveApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService<NotificationManager>()

            // Default channel for general notifications
            val defaultChannel = NotificationChannel(
                CHANNEL_DEFAULT,
                "General Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "General push notifications"
                enableLights(true)
                enableVibration(true)
            }

            // Demo channel for app store demo
            val demoChannel = NotificationChannel(
                CHANNEL_DEMO,
                "App Store Demo",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Demo notifications for app store review"
                enableLights(true)
                enableVibration(true)
            }

            // Topic-specific channels
            val losttChannel = NotificationChannel(
                CHANNEL_LOSTT_IN,
                "Lostt-In",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications from Lostt-In"
                enableLights(true)
                enableVibration(true)
            }

            val tlytChannel = NotificationChannel(
                CHANNEL_TLYT_LOL,
                "TLYT LOL",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications from TLYT LOL"
                enableLights(true)
                enableVibration(true)
            }

            notificationManager?.createNotificationChannels(
                listOf(defaultChannel, demoChannel, losttChannel, tlytChannel)
            )
        }
    }

    companion object {
        const val CHANNEL_DEFAULT = "default"
        const val CHANNEL_DEMO = "app_store_demo"
        const val CHANNEL_LOSTT_IN = "lostt_in"
        const val CHANNEL_TLYT_LOL = "tlyt_lol"
    }
}