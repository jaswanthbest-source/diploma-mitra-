package com.example.util

import android.Manifest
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

const val STUDY_REMINDER_CHANNEL_ID = "diploma_study_reminders"
const val EXTRA_REMINDER_HOUR = "extra_reminder_hour"
const val EXTRA_REMINDER_MINUTE = "extra_reminder_minute"
const val EXTRA_USE_TELUGU = "extra_use_telugu"

class StudyReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val hour = intent.getIntExtra(EXTRA_REMINDER_HOUR, 19)
    val minute = intent.getIntExtra(EXTRA_REMINDER_MINUTE, 30)
    val useTelugu = intent.getBooleanExtra(EXTRA_USE_TELUGU, false)

    StudyReminderScheduler.ensureChannel(context)

    val launchIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        101,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val title =
      if (useTelugu) "చదువు సమయం! (DiplomaMitra)"
      else "Study Time! — DiplomaMitra"
    val body =
      if (useTelugu) "ఈరోజు కేవలం 20 నిమిషాలు C-23 సబ్జెక్ట్ లేదా ఇంగ్లీష్ ప్రాక్టీస్ చేయండి. మీరు తప్పకుండా సాధిస్తారు!"
      else "Just 20 minutes today! Open your C-23 notes, daily 5-min English, or log today's progress."

    val notification =
      NotificationCompat.Builder(context, STUDY_REMINDER_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(contentPendingIntent)
        .setAutoCancel(true)
        .build()

    val canNotify =
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
    if (canNotify) {
      try {
        NotificationManagerCompat.from(context).notify(2026, notification)
      } catch (_: SecurityException) {
        // Notification permission revoked by user
      }
    }

    // Schedule next day's reminder cleanly without restricted exact-alarm permissions
    StudyReminderScheduler.scheduleDailyReminder(context, hour, minute, useTelugu)
  }
}
