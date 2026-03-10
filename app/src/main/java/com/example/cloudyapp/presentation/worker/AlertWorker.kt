package com.example.cloudyapp.presentation.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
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

        const val NOTIFICATION_CHANNEL_ID = "weather_notification_channel"
        const val ALARM_CHANNEL_ID = "weather_alarm_channel"

        const val TYPE_NOTIFICATION = "NOTIFICATION"
        const val TYPE_ALARM = "ALARM"
    }

    override suspend fun doWork(): Result {

        val alertType = inputData.getString(KEY_ALERT_TYPE) ?: TYPE_NOTIFICATION
        val alertId = inputData.getInt(KEY_ALERT_ID, 0)

        createNotificationChannels()

        when (alertType) {
            TYPE_NOTIFICATION -> sendNotification(
                alertId = alertId,
                channelId = NOTIFICATION_CHANNEL_ID
            )

            TYPE_ALARM -> sendNotification(
                alertId = alertId,
                channelId = ALARM_CHANNEL_ID
            )
        }

        return Result.success()
    }

    private fun createNotificationChannels() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager


            val notificationChannel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Weather Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Normal weather notifications"
                setSound(null, null)
                enableVibration(false)

            }


            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

            val alarmChannel = NotificationChannel(
                ALARM_CHANNEL_ID,
                "Weather Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Weather alarm with sound"
                setSound(
                    alarmSound,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(notificationChannel)
            notificationManager.createNotificationChannel(alarmChannel)
        }
    }

    private fun sendNotification(alertId: Int, channelId: String) {

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val builder = NotificationCompat.Builder(context, channelId)
            .setContentTitle("⛅ Weather Alert!")
            .setContentText("Check the weather conditions now.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(alertId, builder.build())
    }
}