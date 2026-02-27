package com.example.cloudyapp.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.cloudyapp.R

class AlertWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val KEY_ALERT_TYPE = "ALERT_TYPE"
        const val KEY_ALERT_ID = "ALERT_ID"
        const val CHANNEL_ID = "weather_alert_channel"
        const val TYPE_NOTIFICATION = "NOTIFICATION"
        const val TYPE_ALARM = "ALARM"
    }

    override suspend fun doWork(): Result {
        val alertType = inputData.getString(KEY_ALERT_TYPE) ?: TYPE_NOTIFICATION
        val alertId = inputData.getInt(KEY_ALERT_ID, 0)

        createNotificationChannel()

        when (alertType) {
            TYPE_NOTIFICATION -> sendNotification(alertId, silent = true)
            TYPE_ALARM -> sendNotification(alertId, silent = false)
        }

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Weather Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for weather alerts"
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendNotification(alertId: Int, silent: Boolean) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("⛅ Weather Alert!")
            .setContentText("Check the weather conditions now.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (!silent) {
            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            builder.setSound(alarmSound)
        }

        notificationManager.notify(alertId, builder.build())
    }
}