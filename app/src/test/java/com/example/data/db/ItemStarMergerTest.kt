package com.example.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ItemStarMergerTest {

  @Test
  fun `four base copies automatically become one two star copy`() {
    val base = item(id = 1, tier = 0, name = "A")
    val oneStar = item(id = 2, tier = 1, name = "A ★")
    val twoStar = item(id = 3, tier = 2, name = "A ★★")
    val catalogue = listOf(base, oneStar, twoStar)
    var tower = List<OwnedItem?>(9) { null }
    var bench = List<OwnedItem?>(6) { null }

    repeat(4) { index ->
      val result = ItemStarMerger.addAndMerge(
        towerSlots = tower,
        benchSlots = bench,
        incoming = OwnedItem(base, purchasePrice = 10),
        catalogue = catalogue,
      )
      assertNotNull(result)
      tower = result!!.towerSlots
      bench = result.benchSlots
      if (index < 3) {
        assertEquals(index + 1, (tower + bench).count { it != null } + result.merges)
      }
    }

    val owned = (tower + bench).filterNotNull()
    assertEquals(1, owned.size)
    assertEquals(2, owned.single().entity.starTier)
    assertEquals("A ★★", owned.single().entity.name)
    assertEquals(40, owned.single().purchasePrice)
  }

  @Test
  fun `different item families do not merge`() {
    val a = item(id = 1, tier = 0, name = "A")
    val b = item(id = 2, tier = 0, name = "B", drawableKey = "img_b_placeholder")
    val aOne = item(id = 3, tier = 1, name = "A ★")
    val result = ItemStarMerger.addAndMerge(
      towerSlots = listOf(OwnedItem(a, 10)) + List(8) { null },
      benchSlots = List(6) { null },
      incoming = OwnedItem(b, 10),
      catalogue = listOf(a, b, aOne),
    )

    assertNotNull(result)
    assertEquals(2, (result!!.towerSlots + result.benchSlots).count { it != null })
    assertEquals(0, result.merges)
  }

  @Test
  fun `two star copies never merge further`() {
    val twoStar = item(id = 3, tier = 2, name = "A ★★")
    val result = ItemStarMerger.addAndMerge(
      towerSlots = listOf(OwnedItem(twoStar, 10)) + List(8) { null },
      benchSlots = List(6) { null },
      incoming = OwnedItem(twoStar, 10),
      catalogue = listOf(twoStar),
    )

    assertNotNull(result)
    assertEquals(2, (result!!.towerSlots + result.benchSlots).count { it != null })
    assertEquals(0, result.merges)
  }

  @Test
  fun `full inventory can still accept a duplicate that immediately merges`() {
    val base = item(id = 1, tier = 0, name = "A")
    val oneStar = item(id = 2, tier = 1, name = "A ★")
    val filler = item(id = 4, tier = 0, name = "Filler", drawableKey = "img_filler_placeholder")
    val tower = listOf(OwnedItem(base, 10)) + List(8) { OwnedItem(filler, 10) }
    val bench = List(6) { OwnedItem(filler, 10) }

    val result = ItemStarMerger.addAndMerge(
      towerSlots = tower,
      benchSlots = bench,
      incoming = OwnedItem(base, 10),
      catalogue = listOf(base, oneStar, filler),
    )

    assertNotNull(result)
    assertEquals(15, (result!!.towerSlots + result.benchSlots).count { it != null })
    assertEquals(1, result.merges)
    assertEquals(1, result.towerSlots.first()!!.entity.starTier)
  }

  private fun item(
    id: Int,
    tier: Int,
    name: String,
    drawableKey: String = "img_a_placeholder",
  ) = GameItemEntity(
    id = id,
    name = name,
    drawableKey = drawableKey,
    tags = "TEST",
    packId = "test",
    itemType = "Mascot",
    cost = 10,
    ability = "",
    rarityTierName = "ONE_GOLD",
    starTier = tier,
  )
}
