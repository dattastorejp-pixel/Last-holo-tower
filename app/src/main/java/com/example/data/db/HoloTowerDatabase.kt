package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [GameItemEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class HoloTowerDatabase : RoomDatabase() {
  abstract fun itemDao(): ItemDao

  companion object {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE items ADD COLUMN abilityTrigger TEXT NOT NULL DEFAULT 'on_activate'")
        database.execSQL("ALTER TABLE items ADD COLUMN abilityDataJson TEXT NOT NULL DEFAULT ''")
      }
    }

    @Volatile
    private var INSTANCE: HoloTowerDatabase? = null

    fun getInstance(context: Context): HoloTowerDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          HoloTowerDatabase::class.java,
          "holo_tower_items.db",
        ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
      }
    }
  }
}
