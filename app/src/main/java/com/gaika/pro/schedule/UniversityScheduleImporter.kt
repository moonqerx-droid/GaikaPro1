package com.gaika.pro.schedule

import android.content.Context
import com.gaika.pro.AlarmScheduler
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.data.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

/**
 * Загружает демо-расписание из assets/demo_schedule.json
 * и создаёт дела с дедлайном во вкладке «К дате» на текущую неделю.
 */
class UniversityScheduleImporter(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun importIfNeeded(): ImportResult = withContext(Dispatchers.IO) {
        val weekKey = currentWeekKey()
        if (prefs.getString(KEY_IMPORTED_WEEK, null) == weekKey) {
            return@withContext ImportResult.AlreadyImported
        }
        importCurrentWeek(weekKey)
    }

    suspend fun forceReimport(): ImportResult = withContext(Dispatchers.IO) {
        importCurrentWeek(currentWeekKey())
    }

    private suspend fun importCurrentWeek(weekKey: String): ImportResult {
        val db = AppDatabase.getInstance(context)
        val dao = db.taskDao()
        dao.deleteAllSchedule()

        val json = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
        val root = JSONObject(json)
        val university = root.optString("university", "Университет")
        val lessons = root.getJSONArray("lessons")

        val weekStart = mondayOfCurrentWeek()
        var count = 0
        val now = System.currentTimeMillis()

        for (i in 0 until lessons.length()) {
            val o = lessons.getJSONObject(i)
            val day = o.getInt("day")
            val sh = o.getInt("sh")
            val sm = o.getInt("sm")
            val type = o.getString("type")
            val subject = o.getString("subject")
            val room = o.optString("room", "")
            val teacher = o.optString("teacher", "")

            val startCal = Calendar.getInstance(Locale.getDefault()).apply {
                timeInMillis = weekStart
                add(Calendar.DAY_OF_YEAR, day - 1)
                set(Calendar.HOUR_OF_DAY, sh)
                set(Calendar.MINUTE, sm)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startMillis = startCal.timeInMillis
            val timeLabel = String.format(Locale.getDefault(), "%02d:%02d", sh, sm)
            val scheduleKey = "$weekKey-$day-$sh$sm-${subject.hashCode()}"

            val desc = buildString {
                append(university)
                if (room.isNotBlank()) append(" • ").append(room)
                if (teacher.isNotBlank()) append(" • ").append(teacher)
            }

            val reminderMillis = startMillis - REMINDER_MINUTES_BEFORE * 60_000L
            val hasAlarm = reminderMillis > now

            val task = Task(
                title = "📚 $type $subject ($timeLabel)",
                description = desc,
                deadlineMillis = startMillis,
                hasAlarm = hasAlarm,
                alarmMillis = if (hasAlarm) reminderMillis else 0L,
                isTodo = false,
                isSchedule = true,
                scheduleKey = scheduleKey
            )
            val id = dao.insert(task).toInt()
            val saved = task.copy(id = id)
            if (saved.hasAlarm) AlarmScheduler.scheduleTaskReminder(context, saved)
            count++
        }

        prefs.edit()
            .putString(KEY_IMPORTED_WEEK, weekKey)
            .putInt(KEY_LAST_COUNT, count)
            .apply()

        return ImportResult.Success(count, university)
    }

    fun lastImportedCount(): Int = prefs.getInt(KEY_LAST_COUNT, 0)

    fun isImportedThisWeek(): Boolean =
        prefs.getString(KEY_IMPORTED_WEEK, null) == currentWeekKey()

    private fun currentWeekKey(): String {
        val cal = Calendar.getInstance(Locale.getDefault())
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return "$year-W$week"
    }

    private fun mondayOfCurrentWeek(): Long {
        val cal = Calendar.getInstance(Locale.getDefault())
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val daysFromMonday = when (dow) {
            Calendar.SUNDAY -> 6
            else -> dow - Calendar.MONDAY
        }
        cal.add(Calendar.DAY_OF_YEAR, -daysFromMonday)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    sealed class ImportResult {
        data object AlreadyImported : ImportResult()
        data class Success(val count: Int, val university: String) : ImportResult()
    }

    companion object {
        private const val PREFS_NAME = "university_schedule"
        private const val KEY_IMPORTED_WEEK = "imported_week"
        private const val KEY_LAST_COUNT = "last_count"
        private const val ASSET_FILE = "demo_schedule.json"
        private const val REMINDER_MINUTES_BEFORE = 15
    }
}
