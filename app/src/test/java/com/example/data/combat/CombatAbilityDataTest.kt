package com.example.data.combat

import com.example.data.db.GameItemEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CombatAbilityDataTest {

    private fun entity(
        description: String = "",
        trigger: String = "on_activate",
        data: String = "",
        starTier: Int = 0,
    ) = GameItemEntity(
        id = 1,
        name = "Test Relic",
        drawableKey = "test_relic",
        tags = "JP GEN0",
        packId = "gen0",
        itemType = "Magic",
        cost = 10,
        ability = description,
        rarityTierName = "COMMON",
        abilityTrigger = trigger,
        abilityDataJson = data,
        starTier = starTier,
    )

    @Test
    fun `structured ability data preserves trigger duration and nested conditions`() {
        val item = entity(
            trigger = "on_activate",
            data = """{"effect":"heal_per_enemy_poison","trigger":"battle_start","duration":"permanent","extra":{"heal_per_stack":2,"conditions":[{"position":"left","item_type":"Magic"}]}}""",
        )

        val ability = CombatAbilityData.fromEntity(item)

        assertNotNull(ability)
        assertEquals("heal_per_enemy_poison", ability!!.effectType)
        assertEquals("battle_start", ability.trigger)
        assertEquals("permanent", ability.duration)
        val conditions = ability.extra["conditions"] as List<*>
        val first = conditions.first() as Map<*, *>
        assertEquals("left", first["position"])
        assertEquals("Magic", first["item_type"])
    }

    @Test
    fun `structured top-level parameters are preserved for runtime resolution`() {
        val item = entity(
            trigger = "on_crit",
            data = """{"trigger":"on_crit","effect":"stat_buff","stat":"damage","amount":3,"target":"self","duration":"permanent"}""",
        )

        val ability = CombatAbilityData.fromEntity(item)

        assertNotNull(ability)
        assertEquals("stat_buff", ability!!.effectType)
        assertEquals("damage", ability.extra["stat"])
        assertEquals(3, ability.extra["amount"])
        assertEquals("permanent", ability.duration)
    }

    @Test
    fun `structured numeric parameters scale with star tier while cooldowns stay fixed`() {
        val item = entity(
            trigger = "on_crit",
            starTier = 2,
            data = """{"trigger":"on_crit","effect":"stat_buff","stat":"damage","amount":3,"duration":"permanent","cd_reduce":0.2,"extra":{"conditions":[{"count_item_type":"Mascot","operator":">=","value":2}]}}""",
        )

        val ability = CombatAbilityData.fromEntity(item)

        assertEquals(12, ability!!.extra["amount"])
        assertEquals(0.2, ability.extra["cd_reduce"].toString().toDouble(), 0.001)
        val conditions = ability.extra["conditions"] as List<*>
        assertEquals(2, (conditions.first() as Map<*, *>)["value"])
    }

    @Test
    fun `scaled item description takes precedence over stale standard payload text`() {
        val item = entity(
            description = "On trigger: Heal +4 per Poison stack on the enemy tower.",
            data = """{"trigger":"on_activate","effect":"standard","text":"On trigger: Heal +1 per Poison stack on the enemy tower."}""",
        )

        val ability = CombatAbilityData.fromEntity(item)

        assertEquals("heal_per_enemy_poison", ability!!.effectType)
        assertEquals(4.0, ability.extra["heal_per_stack"].toString().toDouble(), 0.001)
    }

    @Test
    fun `structured standard payload resolves description instead of becoming a no-op`() {
        val item = entity(
            trigger = "on_battle_start",
            description = "Battle Start: Grant +1 Block if the item immediately to the left has Item Type Magic.",
            data = """{"trigger":"on_battle_start","effect":"standard","text":"Battle Start: Grant +1 Block if the item immediately to the left has Item Type Magic."}""",
        )

        val ability = CombatAbilityData.fromEntity(item)

        assertNotNull(ability)
        assertEquals("on_trigger_gain_block", ability!!.effectType)
        assertEquals("on_battle_start", ability.trigger)
        assertEquals(1, ability.extra["block_bonus"])
        val conditions = ability.extra["conditions"] as List<*>
        assertEquals("left", (conditions.first() as Map<*, *>)["position"])
    }

    @Test
    fun `legacy magic poison ability keeps its left item condition and amount`() {
        val ability = CombatAbilityData.fromLegacyDescription(
            "On trigger: If the item immediately to the left has Item Type Magic, inflict +3 Poison to the enemy tower."
        )

        assertEquals("left_magic_enemy_poison", ability.effectType)
        assertEquals(3, ability.extra["enemy_poison"])
        val conditions = ability.extra["conditions"] as List<*>
        assertEquals("Magic", (conditions.first() as Map<*, *>)["item_type"])
    }

    @Test
    fun `legacy poison healing ability keeps per stack and maximum values`() {
        val ability = CombatAbilityData.fromLegacyDescription(
            "On trigger: Heal +2 per Poison stack on the enemy tower (max +6)."
        )

        assertEquals("heal_per_enemy_poison", ability.effectType)
        assertEquals(2.0, ability.extra["heal_per_stack"].toString().toDouble(), 0.001)
        assertEquals(6.0, ability.extra["maximum_heal"].toString().toDouble(), 0.001)
    }

    @Test
    fun `blank and unknown descriptions do not grant default block`() {
        assertEquals("none", CombatAbilityData.fromLegacyDescription("").effectType)
        assertEquals("none", CombatAbilityData.fromLegacyDescription("Unrecognized catalogue text").effectType)
    }

    @Test
    fun `Miko non-critical wording resolves to chance based self Burn`() {
        val ability = CombatAbilityData.fromLegacyDescription(
            "Have 5% to burn 1 to self if atk is not crit."
        )

        assertEquals("chance_self_burn_on_non_crit", ability.effectType)
        assertEquals(5.0, ability.extra["chance_percent"])
        assertEquals(1, ability.extra["burn"])
    }

    @Test
    fun `Baelz Chaos Dice resolves multicast when adjacent to Gear`() {
        val ability = CombatAbilityData.fromLegacyDescription(
            "On trigger: Gain +1 Multicast if adjacent item is Gear."
        )

        assertEquals("gain_stat_if_position_type", ability.effectType)
        assertEquals("multicast", ability.extra["stat_name"])
        assertEquals(1, ability.extra["amount"])
        assertEquals("Gear", ability.extra["required_item_type"])
        val conditions = ability.extra["conditions"] as List<*>
        assertEquals("adjacent", (conditions.first() as Map<*, *>)["position"])
        assertEquals("Gear", (conditions.first() as Map<*, *>)["item_type"])
    }

    @Test
    fun `charge increase can target adjacent items of a specified type`() {
        val ability = CombatAbilityData.fromLegacyDescription(
            "On trigger: Give +1 Charge to adjacent Mascot items."
        )

        assertEquals("change_charge", ability.effectType)
        assertEquals("adjacent", ability.extra["position"])
        assertEquals("Mascot", ability.extra["required_item_type"])
        assertTrue((ability.extra["amount"] as Int) > 0)
    }
}
