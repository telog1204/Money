package com.telog1204.kashikari.data

import com.telog1204.kashikari.domain.Balance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigInteger

class RecordRepository(private val dao: RecordDao) {
    val records: Flow<List<Record>> = dao.observeAll()

    /** 残り（「貸した」の合計 −「借りた」の合計） */
    val balance: Flow<BigInteger> = records.map { list ->
        Balance.calculate(list.map { it.type to it.amount })
    }

    suspend fun add(record: Record): Long = dao.insert(record)
    suspend fun update(record: Record) = dao.update(record)
    suspend fun delete(id: Long) = dao.deleteById(id)
    suspend fun find(id: Long): Record? = dao.findById(id)
}
