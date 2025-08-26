package com.notislive.app.fcm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.notislive.app.MainActivity
import com.notislive.app.NotisLiveApplication
import com.notislive.app.R
import com.notislive.app.data.repository.TokenRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotisFirebaseMessagingService : FirebaseMessagingService() {

    private val tokenRepository by lazy { TokenRepository(this) }
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "From: ${remoteMessage.from}")
        Log.d(TAG, "Message data: ${remoteMessage.data}")

        // Handle notification
        remoteMessage.notification?.let { notification ->
            val title = notification.title ?: "Notis Live"
            val body = notification.body ?: "New notification"
            val topic = remoteMessage.from?.removePrefix("/topics/") ?: "unknown"
            
            showNotification(title, body, topic, remoteMessage.data)
        }

        // Handle data payload (even when app is in foreground)
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: ${remoteMessage.data}")
            handleDataPayload(remoteMessage.data)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token: $token")
        
        // Save token locally and send to server if needed
        serviceScope.launch {
            tokenRepository.saveToken(token)
            // TODO: Send token to app server
        }
    }

    private fun showNotification(
        title: String,
        body: String,
        topic: String,
        data: Map<String, String>
    ) {
        val notificationManager = getSystemService<NotificationManager>()
        
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("topic", topic)
            putExtra("title", title)
            putExtra("body", body)
            data.forEach { (key, value) ->
                putExtra("data_$key", value)
            }
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Determine channel based on topic
        val channelId = when (topic) {
            "app-store-demo" -> NotisLiveApplication.CHANNEL_DEMO
            "lostt-in" -> NotisLiveApplication.CHANNEL_LOSTT_IN
            "tlyt-lol" -> NotisLiveApplication.CHANNEL_TLYT_LOL
            else -> NotisLiveApplication.CHANNEL_DEFAULT
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .apply {
                // Add topic-specific styling
                when (topic) {
                    "app-store-demo" -> {
                        setColor(android.graphics.Color.BLUE)
                        setSubText("Demo")
                    }
                    "lostt-in" -> {
                        setColor(android.graphics.Color.GREEN)
                        setSubText("Lostt-In")
                    }
                    "tlyt-lol" -> {
                        setColor(android.graphics.Color.MAGENTA)
                        setSubText("TLYT LOL")
                    }
                }
            }
            .build()

        notificationManager?.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun handleDataPayload(data: Map<String, String>) {
        // Handle any data-only payloads here
        // This could include updating local database, triggering actions, etc.
        Log.d(TAG, "Handling data payload: $data")
    }

    companion object {
        private const val TAG = "FCMService"
    }
}