package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.HoloTowerDatabase
import com.example.data.db.ItemDrawableRegistry
import com.example.data.db.ItemRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ItemDatabaseRobolectricTest {

  private lateinit var context: Context
  private lateinit var db: HoloTowerDatabase
  private lateinit var repository: ItemRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, HoloTowerDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repository = ItemRepository(db.itemDao(), context)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `seeds all three star tiers with unique ids and placeholder drawables`() = runBlocking {
    repository.ensureSeeded()
    val items = repository.allItems.first()

    assertEquals(228, items.size)
    assertEquals(76, items.count { it.starTier == 0 })
    assertEquals(76, items.count { it.starTier == 1 })
    assertEquals(76, items.count { it.starTier == 2 })
    assertEquals(228, items.map { it.id }.toSet().size)
    assertEquals(30, items.first { it.name == "Roboco mascot" }.damage)
    assertEquals(60, items.first { it.name == "Roboco mascot ★" }.damage)
    assertEquals(120, items.first { it.name == "Roboco mascot ★★" }.damage)

    val uniqueDrawableKeys = items.map { it.drawableKey }.toSet()
    assertEquals(76, uniqueDrawableKeys.size)

    items.forEach { item ->
      assertTrue("Expected img_*_placeholder key for ${item.name}", item.drawableKey.endsWith("_placeholder"))
      val resId = ItemDrawableRegistry.resIdFor(item.drawableKey)
      assertTrue("Expected valid drawable resource for ${item.drawableKey}", resId != 0)
    }
  }
}
