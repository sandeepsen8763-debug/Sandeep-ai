package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        TrackEntity::class,
        PlaylistEntity::class,
        JobEntity::class,
        JobApplicationEntity::class,
        CreatorContentEntity::class,
        WalletTransactionEntity::class,
        ReferralEntity::class,
        ManagedUserEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "your_brand_super_app.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
