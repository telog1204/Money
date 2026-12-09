package com.telog1204.kashikari.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {
    /** 新しい順 */
    @Query("SELECT * FROM records ORDER BY occurredAt DESC, id DESC")
    fun observeAll(): Flow<List<Record>>

    @Query("SELECT * FROM records WHERE id = :id")
    suspend fun findById(id: Long): Record?

    @Insert
    suspend fun insert(record: Record): Long

    @Update
    suspend fun update(record: Record)

    @Delete
    suspend fun delete(record: Record)

    @Query("DELETE FROM records WHERE id = :id")
    suspend fun deleteById(id: Long)
}
