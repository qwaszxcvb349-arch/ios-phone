package com.hamo.iosphone.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.hamo.iosphone.data.Prefs
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object Alarms {

    data class Alarm(val id: Int, val hour: Int, val minute: Int, val enabled: Boolean, val label: String)

    private const val KEY = "alarms_json"

    fun load(context: Context): List<Alarm> {
        Prefs.init(context)
        val raw = Prefs.raw().getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                Alarm(
                    id = obj.optInt("id"),
                    hour = obj.optInt("hour"),
                    minute = obj.optInt("minute"),
                    enabled = obj.optBoolean("enabled"),
                    label = obj.optString("label")
                )
            }.sortedBy { it.hour * 60 + it.minute }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, alarms: List<Alarm>) {
        Prefs.init(context)
        val array = JSONArray()
        alarms.forEach {
            array.put(
                JSONObject()
                    .put("id", it.id)
                    .put("hour", it.hour)
                    .put("minute", it.minute)
                    .put("enabled", it.enabled)
                    .put("label", it.label)
            )
        }
        Prefs.raw().edit().putString(KEY, array.toString()).apply()
        reschedule(context)
    }

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 31) return true
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return manager.canScheduleExactAlarms()
    }

    fun reschedule(context: Context) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        load(context).filter { it.enabled }.forEach { alarm ->
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("alarm_id", alarm.id)
                putExtra("alarm_label", alarm.label)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                alarm.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val trigger = nextTrigger(alarm.hour, alarm.minute)
            runCatching {
                if (canScheduleExact(context)) {
                    manager.setAlarmClock(AlarmManager.AlarmClockInfo(trigger, pending), pending)
                } else {
                    manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
                }
            }
        }
    }

    fun nextTrigger(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }
}
