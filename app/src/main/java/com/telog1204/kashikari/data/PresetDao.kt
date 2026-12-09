package com.telog1204.kashikari.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PresetDao {
    /** 設定画面で決めた並び順 */
    @Query("SELECT * FROM presets ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<Preset>>

    @Query("SELECT * FROM presets WHERE id = :id")
    suspend fun findById(id: Long): Preset?

    @Insert
    suspend fun insert(preset: Preset): Long

    @Update
    suspend fun update(preset: Preset)

    @Update
    suspend fun updateAll(presets: List<Preset>)

    @Delete
    suspend fun delete(preset: Preset)

    @Query("DELETE FROM presets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM presets")
    suspend fun maxSortOrder(): Int

    @Query("UPDATE presets SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Long, sortOrder: Int)
}
