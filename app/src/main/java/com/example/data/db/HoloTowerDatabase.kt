package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [GameItemEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class HoloTowerDatabase : RoomDatabase() {
  abstract fun itemDao(): ItemDao

  companion object {
    @Volatile
    private var INSTANCE: HoloTowerDatabase? = null

    fun getInstance(context: Context): HoloTowerDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          HoloTowerDatabase::class.java,
          "holo_tower_items.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
