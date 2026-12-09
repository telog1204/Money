package com.telog1204.kashikari.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class PresetRepository(private val database: AppDatabase, private val dao: PresetDao) {
    /** 設定画面で決めた並び順 */
    val presets: Flow<List<Preset>> = dao.observeAll()

    suspend fun find(id: Long): Preset? = dao.findById(id)

    /** 一覧の最後に加える */
    suspend fun add(preset: Preset): Long = database.withTransaction {
        dao.insert(preset.copy(id = 0, sortOrder = dao.maxSortOrder() + 1))
    }

    suspend fun update(preset: Preset) = dao.update(preset)

    suspend fun delete(id: Long) = dao.deleteById(id)

    /** ids の順を、新しい並び順にする */
    suspend fun reorder(ids: List<Long>) = database.withTransaction {
        ids.forEachIndexed { index, id -> dao.updateSortOrder(id, index) }
    }
}
