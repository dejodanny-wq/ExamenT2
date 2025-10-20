package com.cibertec.dannyjoyoexament2.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "finantial_tracker_db"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}
