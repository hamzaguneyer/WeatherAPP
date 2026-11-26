package com.example.weatherapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WeatherEntity)

    @Update
    suspend fun update(entity: WeatherEntity)

    @Query("SELECT * FROM weather ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<WeatherEntity>>
}
