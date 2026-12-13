package com.example.finalproject

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants ORDER BY id")
    fun getPlants(): Flow<List<Plant>>

    @Query("SELECT * FROM care_events")
    fun getEvents(): Flow<List<CareEvent>>

    @Query("SELECT COUNT(*) FROM plants")
    suspend fun plantCount(): Int

    @Insert
    suspend fun insertPlants(plants: List<Plant>)

    @Insert
    suspend fun insertEvents(events: List<CareEvent>)

    @Insert
    suspend fun insertEvent(event: CareEvent)

    @Insert
    suspend fun insertPlant(plant: Plant)

    @Update
    suspend fun updatePlant(plant: Plant)

    @Delete
    suspend fun deletePlant(plant: Plant)
}