package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TransactionEntity::class,
        TrashEntity::class,
        SmartItemEntity::class,
        CustomCategoryEntity::class,
        CustomWalletEntity::class,
        SettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KhorochDatabase : RoomDatabase() {
    abstract fun dao(): KhorochDao

    companion object {
        @Volatile
        private var INSTANCE: KhorochDatabase? = null

        fun getInstance(context: Context): KhorochDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KhorochDatabase::class.java,
                    "khoroch_tracker.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
