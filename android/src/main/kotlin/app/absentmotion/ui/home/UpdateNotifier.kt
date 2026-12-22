package app.absentmotion.ui.home

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.absentmotion.MainActivity
import app.absentmotion.R

internal object UpdateNotifier {
    private const val CHANNEL = "re_glow_updates"
    private const val ID = 4201

    fun available(context: Context, release: Release) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val system = context.getSystemService(NotificationManager::class.java) ?: return
        if (system.getNotificationChannel(CHANNEL) == null) {
            system.createNotificationChannel(
                NotificationChannel(CHANNEL, "ReGlow updates", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = context.getString(R.string.update_available_body)
                },
            )
        }
        val open = android.app.PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.update_available, release.version))
            .setContentText(context.getString(R.string.update_available_body))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(ID, notification)
    }
}
