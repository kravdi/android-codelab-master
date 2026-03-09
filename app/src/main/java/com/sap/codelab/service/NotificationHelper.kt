package com.sap.codelab.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.sap.codelab.R
import com.sap.codelab.model.Memo
import com.sap.codelab.view.detail.BUNDLE_MEMO_ID
import com.sap.codelab.view.detail.MemoDetail

internal object NotificationHelper {

    private const val CHANNEL_PROXIMITY = "memo_proximity"
    private const val CHANNEL_TRACKING = "location_tracking"
    private const val MEMO_NOTIFICATION_ID_OFFSET = 10_000

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val proximityChannel = NotificationChannel(
            CHANNEL_PROXIMITY,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }

        val trackingChannel = NotificationChannel(
            CHANNEL_TRACKING,
            context.getString(R.string.location_tracking_title),
            NotificationManager.IMPORTANCE_LOW
        )

        manager.createNotificationChannels(listOf(proximityChannel, trackingChannel))
    }

    fun buildMemoNotification(context: Context, memo: Memo): Notification {
        val intent = Intent(context, MemoDetail::class.java).apply {
            putExtra(BUNDLE_MEMO_ID, memo.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, memo.id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val truncatedDescription = memo.description.take(140)

        return NotificationCompat.Builder(context, CHANNEL_PROXIMITY)
            .setSmallIcon(R.drawable.ic_memo_notification)
            .setContentTitle(memo.title)
            .setContentText(truncatedDescription)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
    }

    fun buildServiceNotification(context: Context): Notification {
        return NotificationCompat.Builder(context, CHANNEL_TRACKING)
            .setSmallIcon(R.drawable.ic_memo_notification)
            .setContentTitle(context.getString(R.string.location_tracking_title))
            .setContentText(context.getString(R.string.location_tracking_text))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    fun showMemoNotification(context: Context, memo: Memo) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(MEMO_NOTIFICATION_ID_OFFSET + memo.id.toInt(), buildMemoNotification(context, memo))
    }
}
