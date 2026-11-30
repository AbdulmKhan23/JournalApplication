package com.khan.journalapplication.notification


import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar
import kotlin.jvm.java

object ReminderScheduler {

    private const val REQUEST_CODE = 1001

    fun schedule(
        context: Context,
        hour: Int,
        minute: Int
    ) {
        ReminderPreferences.save(
            context = context,
            hour = hour,
            minute = minute
        )

        scheduleNext(context)
    }

    fun scheduleNext(context: Context) {
        if (!ReminderPreferences.isEnabled(context)) return

        val hour = ReminderPreferences.getHour(context)
        val minute = ReminderPreferences.getMinute(context)

        val nextReminder = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextReminder.timeInMillis,
            reminderPendingIntent(context)
        )
    }

    fun cancel(context: Context) {
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        alarmManager.cancel(reminderPendingIntent(context))
        ReminderPreferences.disable(context)
    }

    private fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(
            context,
            ReminderReceiver::class.java
        )

        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }
}