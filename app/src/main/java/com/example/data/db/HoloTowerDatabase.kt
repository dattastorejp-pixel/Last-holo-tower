package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [GameItemEntity::class],
  version = 4,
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

    private val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE items ADD COLUMN critResistance INTEGER")
      }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
      override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE items ADD COLUMN starTier INTEGER NOT NULL DEFAULT 0")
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
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { INSTANCE = it }
      }
    }
  }
}
