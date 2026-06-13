package com.espa.mybiblio.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BookEntity::class], version = 1, exportSchema = false)
abstract class MyBiblioDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao

    companion object {
        @Volatile
        private var INSTANCE: MyBiblioDatabase? = null

        fun getDatabase(context: Context): MyBiblioDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MyBiblioDatabase::class.java,
                    "mybiblio_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
