package com.riveraisrael.gastospersonales

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.riveraisrael.gastospersonales.dao.GastoDao

//  clase abstracta
@Database(entities = [Gasto::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gastoDao(): GastoDao

    // singleton
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gastos_db"
                ).build().also { INSTANCE = it }
            }
        }

    }
}