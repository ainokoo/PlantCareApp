package com.example.finalproject

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale


val dayMonthFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
val fullDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
val addedFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)
val eventFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM · h:mm a", Locale.ENGLISH)
enum class CareType { WATERING, FERTILIZING }

@Entity(
    tableName = "care_events",
    foreignKeys = [ForeignKey(
        entity = Plant::class,
        parentColumns = ["id"],
        childColumns = ["plantId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("plantId")]
)
data class CareEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val plantId: Int,
    val type: CareType,
    val dateTime: LocalDateTime
)
@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val location: String,
    val wateringIntervalDays: Int,
    val fertilizingIntervalDays: Int,
    val lightNeed: String,
    val addedDate: LocalDate,
    val lastWatered: LocalDate?,
    val lastFertilized: LocalDate?
) {
    val nextWatering: LocalDate?
        get() = lastWatered?.plusDays(wateringIntervalDays.toLong())

    val nextFertilizing: LocalDate?
        get() = lastFertilized?.plusDays(fertilizingIntervalDays.toLong())

    fun daysUntilWatering(today: LocalDate = LocalDate.now()): Long? =
        nextWatering?.let { ChronoUnit.DAYS.between(today, it) }

    fun daysUntilFertilizing(today: LocalDate = LocalDate.now()): Long? =
        nextFertilizing?.let { ChronoUnit.DAYS.between(today, it) }
}


fun wateringText(days: Long?): String = when {
    days == null -> "No watering logged"
    days <= 0L -> "Watering today"
    days == 1L -> "Watering tomorrow"
    else -> "Watering in $days days"
}

fun fertilizingText(days: Long?): String = when {
    days == null -> "No fertilizing logged"
    days <= 0L -> "Fertilizing today"
    days == 1L -> "Fertilizing tomorrow"
    else -> "Fertilizing in $days days"
}
