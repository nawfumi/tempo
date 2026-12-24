package com.nawfumi.tempo.core.database.converter

import androidx.room.TypeConverter
import com.nawfumi.tempo.core.model.habit.HabitStatus
import com.nawfumi.tempo.core.model.recurrence.RecurrenceKind
import com.nawfumi.tempo.core.model.sync.SyncStatus
import com.nawfumi.tempo.core.model.task.TaskPriority
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Converts domain value types to primitive columns.
 *
 * Dates are stored as ISO-8601 strings so range queries sort chronologically;
 * instants are stored as UTC epoch milliseconds.
 */
class Converters {

    @TypeConverter
    fun localDateToString(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun stringToLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun instantToEpochMillis(value: Instant?): Long? = value?.toEpochMilliseconds()

    @TypeConverter
    fun epochMillisToInstant(value: Long?): Instant? = value?.let(Instant::fromEpochMilliseconds)

    @TypeConverter
    fun taskPriorityToString(value: TaskPriority?): String? = value?.name

    @TypeConverter
    fun stringToTaskPriority(value: String?): TaskPriority? = value?.let(TaskPriority::valueOf)

    @TypeConverter
    fun habitStatusToString(value: HabitStatus?): String? = value?.name

    @TypeConverter
    fun stringToHabitStatus(value: String?): HabitStatus? = value?.let(HabitStatus::valueOf)

    @TypeConverter
    fun syncStatusToString(value: SyncStatus?): String? = value?.name

    @TypeConverter
    fun stringToSyncStatus(value: String?): SyncStatus? = value?.let(SyncStatus::valueOf)

    @TypeConverter
    fun recurrenceKindToString(value: RecurrenceKind?): String? = value?.name

    @TypeConverter
    fun stringToRecurrenceKind(value: String?): RecurrenceKind? =
        value?.let(RecurrenceKind::valueOf)
}
