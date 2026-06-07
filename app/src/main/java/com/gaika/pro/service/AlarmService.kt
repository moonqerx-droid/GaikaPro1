package com.gaika.pro.service

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.gaika.pro.GaikaApp
import com.gaika.pro.R
import com.gaika.pro.receiver.AlarmReceiver
import com.gaika.pro.ui.alarm.MathChallengeActivity

class AlarmService : Service() {

    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmId = intent?.getIntExtra(AlarmReceiver.EXTRA_ALARM_ID, -1) ?: -1
        val label = intent?.getStringExtra(AlarmReceiver.EXTRA_LABEL) ?: ""
        val type = intent?.getIntExtra(AlarmReceiver.EXTRA_TYPE, AlarmReceiver.TYPE_ALARM)
            ?: AlarmReceiver.TYPE_ALARM

        startForeground(NOTIFICATION_ID, buildNotification(label, type))
        playAlarm()

        val activityIntent = Intent(this, MathChallengeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmReceiver.EXTRA_LABEL, label)
            putExtra(AlarmReceiver.EXTRA_TYPE, type)
        }
        startActivity(activityIntent)

        return START_NOT_STICKY
    }

    private fun buildNotification(label: String, type: Int): Notification {
        val channelId = when (type) {
            AlarmReceiver.TYPE_PROCRASTINATION -> GaikaApp.CHANNEL_PROCRASTINATION
            AlarmReceiver.TYPE_TASK -> GaikaApp.CHANNEL_TASK
            AlarmReceiver.TYPE_HABIT -> GaikaApp.CHANNEL_HABIT
            else -> GaikaApp.CHANNEL_ALARM
        }

        val title = when (type) {
            AlarmReceiver.TYPE_PROCRASTINATION -> "Борьба с прокрастинацией"
            AlarmReceiver.TYPE_TASK -> "Напоминание"
            AlarmReceiver.TYPE_HABIT -> "Цель / привычка"
            else -> "Будильник"
        }

        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(title)
            .setContentText(label.ifEmpty { "Время действовать!" })
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
    }

    private fun playAlarm() {
        stopAlarmSound()
        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val ringtone = RingtoneManager.getRingtone(this, ringtoneUri)
        ringtone.audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .build()
        ringtone.play()
        activeRingtone = ringtone

        vibrator = getSystemService(Vibrator::class.java)
        vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 500), 0))
    }

    override fun onDestroy() {
        vibrator?.cancel()
        stopAlarmSound()
        super.onDestroy()
    }

    companion object {
        const val NOTIFICATION_ID = 1001
        private var activeRingtone: Ringtone? = null

        fun stopAlarmSound() {
            activeRingtone?.stop()
            activeRingtone = null
        }
    }
}
