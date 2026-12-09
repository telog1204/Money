package com.telog1204.kashikari

import android.app.Application
import com.telog1204.kashikari.data.AppDatabase
import com.telog1204.kashikari.data.RecordRepository

class KashikariApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val recordRepository: RecordRepository by lazy { RecordRepository(database.recordDao()) }
}
