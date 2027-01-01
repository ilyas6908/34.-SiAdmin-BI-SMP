package com.example.core

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

/**
 * Penjadwal notifikasi lokal pengingat jam mengajar (v2.2).
 * Patuh kebijakan Google Play: menggunakan AlarmManager inexact/window (tanpa SCHEDULE_EXACT_ALARM)
 * dan memeriksa izin POST_NOTIFICATIONS pada Android 13+.
 */
object ScheduleReminderScheduler {
    const val CHANNEL_ID = "siadmin_schedule_reminders"
    private const val CHANNEL_NAME = "Pengingat Jadwal Mengajar"
    private const val CHANNEL_DESC = "Notifikasi sebelum jam pelajaran Bahasa Indonesia dimulai."

    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    private const val PREFS_NAME = "siadmin_reminder_prefs"
    private const val KEY_REGISTERED_IDS = "registered_request_codes"
    private const val KEY_GLOBAL_ENABLED = "global_reminder_enabled"

    fun isGlobalEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_GLOBAL_ENABLED, true)

    fun setGlobalEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_GLOBAL_ENABLED, enabled)
            .apply()
        if (enabled) {
            scheduleAll(context, ScheduleStore.loadAll(context))
        } else {
            cancelAll(context)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
                    description = CHANNEL_DESC
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    fun scheduleAll(context: Context, schedules: List<ScheduleEntry>) {
        ensureChannel(context)
        cancelAll(context)
        if (!isGlobalEnabled(context)) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val savedCodes = mutableSetOf<String>()

        schedules.filter { it.reminderEnabled }.forEach { entry ->
            val requestCode = (entry.id.hashCode() and 0x7FFFFFFF).coerceAtLeast(100)
            val triggerAt = nextTriggerMillis(
                dayOfWeek = entry.dayOfWeek,
                startTime = entry.startTime,
                minutesBefore = entry.reminderMinutesBefore
            ) ?: return@forEach

            val title = "Mengajar Kelas ${entry.classGroup} (${entry.startTime})"
            val roomPart = if (entry.room.isNotBlank()) " • Ruang ${entry.room}" else ""
            val body = "Jam ke-${entry.lessonPeriod}$roomPart akan dimulai dalam ${entry.reminderMinutesBefore} menit. Ketuk untuk isi jurnal & presensi."

            val intent = Intent(context, ScheduleReminderReceiver::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_NOTIFICATION_ID, requestCode)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching {
                alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    AlarmManager.INTERVAL_DAY * 7,
                    pi
                )
                savedCodes.add(requestCode.toString())
            }
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_REGISTERED_IDS, savedCodes)
            .apply()
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val codes = sp.getStringSet(KEY_REGISTERED_IDS, emptySet()).orEmpty()
        codes.forEach { raw ->
            val code = raw.toIntOrNull() ?: return@forEach
            val intent = Intent(context, ScheduleReminderReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
        sp.edit().remove(KEY_REGISTERED_IDS).apply()
    }

    fun showTestNotification(context: Context, sampleEntry: ScheduleEntry? = null): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false
        val title = sampleEntry?.let { "Pengingat: Kelas ${it.classGroup} (${it.startTime})" }
            ?: "Pengingat Jadwal SiAdmin BI SMP"
        val body = sampleEntry?.let {
            "Jam ke-${it.lessonPeriod}${if (it.room.isNotBlank()) " • Ruang ${it.room}" else ""}. Ketuk untuk membuka Jurnal & Presensi."
        } ?: "Notifikasi pengingat jam mengajar Bahasa Indonesia sudah aktif dan siap digunakan."
        dispatchNotification(context, title, body, notificationId = 9001)
        return true
    }

    fun dispatchNotification(context: Context, title: String, body: String, notificationId: Int) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    private fun nextTriggerMillis(dayOfWeek: Int, startTime: String, minutesBefore: Int): Long? {
        val parts = startTime.trim().split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 7
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        val calDay = when (dayOfWeek) {
            1 -> Calendar.MONDAY
            2 -> Calendar.TUESDAY
            3 -> Calendar.WEDNESDAY
            4 -> Calendar.THURSDAY
            5 -> Calendar.FRIDAY
            6 -> Calendar.SATURDAY
            else -> return null
        }

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, calDay)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, -minutesBefore.coerceIn(5, 60))
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 7)
        }
        return target.timeInMillis
    }
}

class ScheduleReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ScheduleReminderScheduler.EXTRA_TITLE)
            ?: "Pengingat Jam Mengajar"
        val body = intent.getStringExtra(ScheduleReminderScheduler.EXTRA_BODY)
            ?: "Saatnya mengajar Bahasa Indonesia. Jangan lupa isi jurnal & presensi."
        val notifId = intent.getIntExtra(ScheduleReminderScheduler.EXTRA_NOTIFICATION_ID, 7001)
        ScheduleReminderScheduler.dispatchNotification(context, title, body, notifId)
    }
}
