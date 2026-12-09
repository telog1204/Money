package com.telog1204.kashikari.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * アプリのデータベース。
 * 記録はスマホの中にしかないため、版を上げるときは必ず Migration を書き、
 * 破棄して作り直す設定（fallbackToDestructiveMigration）は使わない。
 */
@Database(entities = [Record::class, Preset::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
    abstract fun presetDao(): PresetDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "kashikari.db").build()
    }
}
