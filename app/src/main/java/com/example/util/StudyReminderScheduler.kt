package com.example.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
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

object StudyReminderScheduler {

  private const val REQUEST_CODE_ALARM = 4010

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
      val existing = manager?.getNotificationChannel(STUDY_REMINDER_CHANNEL_ID)
      if (existing == null) {
        val channel =
          NotificationChannel(
            STUDY_REMINDER_CHANNEL_ID,
            "Daily Study Reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
          ).apply {
            description = "Gentle daily reminders for your DiplomaMitra study slots and exam prep."
          }
        manager?.createNotificationChannel(channel)
      }
    }
  }

  fun scheduleDailyReminder(
    context: Context,
    hour: Int,
    minute: Int,
    useTelugu: Boolean,
  ) {
    ensureChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

    val cal =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        set(Calendar.MINUTE, minute.coerceIn(0, 59))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }

    val intent =
      Intent(context.applicationContext, StudyReminderReceiver::class.java).apply {
        putExtra(EXTRA_REMINDER_HOUR, hour)
        putExtra(EXTRA_REMINDER_MINUTE, minute)
        putExtra(EXTRA_USE_TELUGU, useTelugu)
      }

    val pendingIntent =
      PendingIntent.getBroadcast(
        context.applicationContext,
        REQUEST_CODE_ALARM,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    // Play-policy compliant: uses inexact setAndAllowWhileIdle without requiring restricted SCHEDULE_EXACT_ALARM
    alarmManager.setAndAllowWhileIdle(
      AlarmManager.RTC_WAKEUP,
      cal.timeInMillis,
      pendingIntent,
    )
  }

  fun cancelReminder(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context.applicationContext, StudyReminderReceiver::class.java)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context.applicationContext,
        REQUEST_CODE_ALARM,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.cancel(pendingIntent)
  }

  fun showConfirmationNotification(
    context: Context,
    hour: Int,
    minute: Int,
    useTelugu: Boolean,
  ) {
    if (!hasNotificationPermission(context)) return
    ensureChannel(context)
    val formattedTime = formatTime12Hour(hour, minute)
    val launchIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        102,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val title =
      if (useTelugu) "రిమైండర్ సెట్ చేయబడింది!"
      else "Daily Study Reminder Active"
    val body =
      if (useTelugu) "ప్రతిరోజూ $formattedTime కి మీకు చదువు రిమైండర్ వస్తుంది."
      else "We will remind you gently every day around $formattedTime."

    val notification =
      NotificationCompat.Builder(context, STUDY_REMINDER_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    val canNotify =
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
    if (canNotify) {
      try {
        NotificationManagerCompat.from(context).notify(2027, notification)
      } catch (_: SecurityException) {
        // Notification permission revoked by user
      }
    }
  }

  fun formatTime12Hour(hour: Int, minute: Int): String {
    val h = hour.coerceIn(0, 23)
    val m = minute.coerceIn(0, 59)
    val amPm = if (h < 12) "AM" else "PM"
    val h12 = when {
      h == 0 -> 12
      h > 12 -> h - 12
      else -> h
    }
    return "%d:%02d %s".format(h12, m, amPm)
  }
}
