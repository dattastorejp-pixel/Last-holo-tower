package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
  @Query("SELECT * FROM items ORDER BY id ASC")
  fun getAllItems(): Flow<List<GameItemEntity>>

  @Query("SELECT * FROM items WHERE packId = :packId OR secondaryPackId = :packId ORDER BY id ASC")
  fun getItemsForPack(packId: String): Flow<List<GameItemEntity>>

  @Query("DELETE FROM items")
  suspend fun clearAll()

  @Query("SELECT COUNT(*) FROM items")
  suspend fun getItemCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<GameItemEntity>)

  @Transaction
  suspend fun replaceAll(items: List<GameItemEntity>) {
    clearAll()
    insertAll(items)
  }
}
