package com.example.data

/**
 * Holo-Siege Trait System - 30+ creative, game-changing traits.
 * Each trait has a unique effect that can stack when won multiple times.
 *
 * Stacking rules:
 * - Additive: values sum (damage +5% × 3 = +15%)
 * - Multiplicative: values compound (damage ×1.1 × 3 = ×1.331)
 * - Flat: values stack linearly (gold +3 × 3 = +9)
 * - Unique: only first instance applies (subsequent wins are wasted but still count)
 * - Exponential: each duplicate increases effect non-linearly
 */

data class TraitDefinition(
    val id: String,
    val name: String,
    val description: String,
    val rarity: TraitRarity,        // Common, Uncommon, Rare, Epic, Legendary
    val category: TraitCategory,    // Combat, Economy, Shop, Run, Ailment, Boss, Synergy
    val effectType: TraitEffectType,
    val baseValue: Double,          // Primary effect magnitude
    val stackRule: StackRule,       // How duplicates stack
    val maxStacks: Int = 5,         // Maximum times this trait can stack
    val flavorText: String? = null, // Optional flavor text for UI
)

enum class TraitRarity {
    COMMON, UNCOMMON, RARE, EPIC, LEGENDARY
}

enum class TraitCategory {
    COMBAT, ECONOMY, SHOP, RUN, AILMENT, BOSS, SYNERGY, DEFENSE
}

enum class TraitEffectType {
    // Combat effects
    DAMAGE_BOOST,       // +X% item damage
    COOLDOWN_REDUCTION, // -X% item cooldown
    MULTICAST_CHANCE,   // X% chance for +1 attack
    CRIT_BOOST,         // +X% crit chance
    CRIT_DAMAGE,        // +X% crit multiplier
    LIFESTEAL,          // +X% lifesteal
    SHIELD_GENERATION,  // +X block per activation
    REFLECT_DAMAGE,     // X% damage reflected to enemy
    OVERHEAL_CAP,       // Increase overcap from 150% to X%
    
    // Ailment effects
    POISON_AMPLIFIER,   // Poison deals X% more damage
    BURN_CHAIN,         // Burn spreads to adjacent items
    BLEED_STACK,        // Bleed stacks last X seconds longer
    SHOCK_CHAIN,        // Shock chains to random enemy item
    
    // Economy effects
    GOLD_BOOST,         // +X% gold from battles
    SELL_BONUS,         // Sell items for X% more
    REROLL_DISCOUNT,    // -X% reroll cost
    XP_BOOST,           // +X% XP from battles
    INCOME_BOOST,       // +X daily income
    
    // Shop effects
    SHOP_SLOTS,         // +X shop offers per refresh
    REROLL_FREEZE,      // Freeze doesn't cost reroll
    CONSUMABLE_DROP,    // X% chance consumables appear in shop
    LEGENDARY_RATE,     // +X% legendary drop rate
    
    // Run effects
    STARTING_GOLD,      // +X starting gold
    STARTING_HEARTS,    // +X starting lives
    MAX_HP_BOOST,       // +X% tower max HP
    DAY_DISCOUNT,       // -X% item price scaling per day
    
    // Boss effects
    BOSS_DAMAGE,        // +X% damage to Yagoo Boss
    BOSS_RESIST,        // -X% damage taken from boss
    
    // Synergy effects
    MASCOT_SYNERGY,     // Mascot items deal X% more damage
    WEAPON_SYNERGY,     // Weapon items have X% cooldown reduction
    MAGIC_SYNERGY,      // Magic items have X% multicast chance
    GEAR_SYNERGY,       // Gear items grant X block on activation
    FOOD_SYNERGY,       // Food items heal X additional HP
}

enum class StackRule {
    ADDITIVE,      // Values add: base × stacks
    MULTIPLICATIVE, // Values compound: base^stacks
    FLAT,          // Flat values add: base + stacks
    UNIQUE,        // Only first applies
    EXPONENTIAL,   // base × 1.5^(stacks-1)
}

/**
 * The complete trait catalogue - 36 unique traits.
 */
object TraitCatalog {
    
    val ALL_TRAITS: List<TraitDefinition> = listOf(
        
        // ============ COMBAT TRAITS ============
        
        TraitDefinition(
            id = "trait_crimson_strike",
            name = "Crimson Strike",
            description = "All items deal +15% damage. Stacks additively.",
            rarity = TraitRarity.COMMON,
            category = TraitCategory.COMBAT,
            effectType = TraitEffectType.DAMAGE_BOOST,
            baseValue = 15.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Blood for the blood god.",
        ),
        
        TraitDefinition(
            id = "trait_rapid_fire",
            name = "Rapid Fire",
            description = "All item cooldowns reduced by 12%. Stacks multiplicatively.",
            rarity = TraitRarity.COMMON,
            category = TraitCategory.COMBAT,
            effectType = TraitEffectType.COOLDOWN_REDUCTION,
            baseValue = 0.12,
            stackRule = StackRule.MULTIPLICATIVE,
            flavorText = "Faster than the eye can see.",
        ),
        
        TraitDefinition(
            id = "trait_crit_master",
            name = "Crit Master",
            description = "+8% critical hit chance. Stacks additively.",
            rarity = TraitRarity.UNCOMMON,
            category = TraitCategory.COMBAT,
            effectType = TraitEffectType.CRIT_BOOST,
            baseValue = 8.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Every hit is a critical hit.",
        ),
        
        TraitDefinition(
            id = "trait_crit_catalyst",
            name = "Crit Catalyst",
            description = "Critical hits deal +25% bonus damage. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.COMBAT,
            effectType = TraitEffectType.CRIT_DAMAGE,
            baseValue = 25.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "When you crit, you really crit.",
        ),
        
        TraitDefinition(
            id = "trait_multicast_madness",
            name = "Multicast Madness",
            description = "10% chance for each activation to launch +1 extra attack. Stacks additively.",
            rarity = TraitRarity.UNCOMMON,
            category = TraitCategory.COMBAT,
            effectType = TraitEffectType.MULTICAST_CHANCE,
            baseValue = 10.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Why attack once when you can attack twice?",
        ),
        
        TraitDefinition(
            id = "trait_vampiric_touch",
            name = "Vampiric Touch",
            description = "+5% lifesteal on all damage. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.COMBAT,
            effectType = TraitEffectType.LIFESTEAL,
            baseValue = 5.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Your enemies heal you.",
        ),
        
        TraitDefinition(
            id = "trait_iron_ward",
            name = "Iron Ward",
            description = "+3 block generated per item activation. Stacks additively.",
            rarity = TraitRarity.COMMON,
            category = TraitCategory.DEFENSE,
            effectType = TraitEffectType.SHIELD_GENERATION,
            baseValue = 3.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "A wall of steel between you and defeat.",
        ),
        
        TraitDefinition(
            id = "trait_reflector",
            name = "Reflector",
            description = "8% of damage taken is reflected to the enemy. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.DEFENSE,
            effectType = TraitEffectType.REFLECT_DAMAGE,
            baseValue = 8.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Their own blows defeat them.",
        ),
        
        TraitDefinition(
            id = "trait_overheal",
            name = "Overheal",
            description = "HP overcap increased from 150% to 175%. Stacks additively (+25% each).",
            rarity = TraitRarity.EPIC,
            category = TraitCategory.COMBAT,
            effectType = TraitEffectType.OVERHEAL_CAP,
            baseValue = 175.0,
            stackRule = StackRule.ADDITIVE,
            maxStacks = 3,
            flavorText = "There is no such thing as too much health.",
        ),
        
        // ============ AILMENT TRAITS ============
        
        TraitDefinition(
            id = "trait_toxic",
            name = "Toxic",
            description = "Poison deals +40% damage. Stacks multiplicatively.",
            rarity = TraitRarity.UNCOMMON,
            category = TraitCategory.AILMENT,
            effectType = TraitEffectType.POISON_AMPLIFIER,
            baseValue = 0.40,
            stackRule = StackRule.MULTIPLICATIVE,
            flavorText = "A single drop is enough.",
        ),
        
        TraitDefinition(
            id = "trait_inferno",
            name = "Inferno",
            description = "Burn spreads to 1 adjacent item per stack. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.AILMENT,
            effectType = TraitEffectType.BURN_CHAIN,
            baseValue = 1.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "The fire spreads.",
        ),
        
        TraitDefinition(
            id = "trait_hemorrhage",
            name = "Hemorrhage",
            description = "Bleed stacks last +2 seconds longer. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.AILMENT,
            effectType = TraitEffectType.BLEED_STACK,
            baseValue = 2.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "The wound never closes.",
        ),
        
        TraitDefinition(
            id = "trait_static_chain",
            name = "Static Chain",
            description = "Shock has 25% chance to chain to a random enemy item. Stacks additively.",
            rarity = TraitRarity.EPIC,
            category = TraitCategory.AILMENT,
            effectType = TraitEffectType.SHOCK_CHAIN,
            baseValue = 25.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "One spark, total chaos.",
        ),
        
        // ============ ECONOMY TRAITS ============
        
        TraitDefinition(
            id = "trait_midas_touch",
            name = "Midas Touch",
            description = "+20% gold from all battle sources. Stacks multiplicatively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.ECONOMY,
            effectType = TraitEffectType.GOLD_BOOST,
            baseValue = 0.20,
            stackRule = StackRule.MULTIPLICATIVE,
            flavorText = "Everything turns to gold.",
        ),
        
        TraitDefinition(
            id = "trait_shrewd_trader",
            name = "Shrewd Trader",
            description = "Sell items for +15% more gold. Stacks additively.",
            rarity = TraitRarity.UNCOMMON,
            category = TraitCategory.ECONOMY,
            effectType = TraitEffectType.SELL_BONUS,
            baseValue = 0.15,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Buy low, sell higher.",
        ),
        
        TraitDefinition(
            id = "trait_thrifty",
            name = "Thrifty",
            description = "Reroll costs -15% less. Stacks additively (max 50% off).",
            rarity = TraitRarity.UNCOMMON,
            category = TraitCategory.ECONOMY,
            effectType = TraitEffectType.REROLL_DISCOUNT,
            baseValue = 0.15,
            stackRule = StackRule.ADDITIVE,
            maxStacks = 3,
            flavorText = "Every copper counts.",
        ),
        
        TraitDefinition(
            id = "trait_sage",
            name = "Sage",
            description = "+25% XP from all battles. Stacks multiplicatively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.ECONOMY,
            effectType = TraitEffectType.XP_BOOST,
            baseValue = 0.25,
            stackRule = StackRule.MULTIPLICATIVE,
            flavorText = "Knowledge is power.",
        ),
        
        TraitDefinition(
            id = "trait_tycoon",
            name = "Tycoon",
            description = "+8 daily income. Stacks additively.",
            rarity = TraitRarity.COMMON,
            category = TraitCategory.ECONOMY,
            effectType = TraitEffectType.INCOME_BOOST,
            baseValue = 8.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Money makes the world go round.",
        ),
        
        // ============ SHOP TRAITS ============
        
        TraitDefinition(
            id = "trait_bountiful_shop",
            name = "Bountiful Shop",
            description = "+2 shop offers per refresh. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.SHOP,
            effectType = TraitEffectType.SHOP_SLOTS,
            baseValue = 2.0,
            stackRule = StackRule.ADDITIVE,
            maxStacks = 3,
            flavorText = "More choices, more chances.",
        ),
        
        TraitDefinition(
            id = "trait_freeze_master",
            name = "Freeze Master",
            description = "Freezing the shop does not consume a reroll. Stacks uniquely.",
            rarity = TraitRarity.EPIC,
            category = TraitCategory.SHOP,
            effectType = TraitEffectType.REROLL_FREEZE,
            baseValue = 1.0,
            stackRule = StackRule.UNIQUE,
            flavorText = "Time stands still for your shop.",
        ),
        
        TraitDefinition(
            id = "trait_apothecary",
            name = "Apothecary",
            description = "30% chance consumables appear in shop offers. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.SHOP,
            effectType = TraitEffectType.CONSUMABLE_DROP,
            baseValue = 0.30,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Healing and harm in equal measure.",
        ),
        
        TraitDefinition(
            id = "trait_legend_hunter",
            name = "Legend Hunter",
            description = "+5% legendary drop rate. Stacks additively.",
            rarity = TraitRarity.EPIC,
            category = TraitCategory.SHOP,
            effectType = TraitEffectType.LEGENDARY_RATE,
            baseValue = 5.0,
            stackRule = StackRule.ADDITIVE,
            maxStacks = 4,
            flavorText = "Only the rarest will do.",
        ),
        
        // ============ RUN TRAITS ============
        
        TraitDefinition(
            id = "trait_rich_start",
            name = "Rich Start",
            description = "+40 starting gold. Stacks additively.",
            rarity = TraitRarity.COMMON,
            category = TraitCategory.RUN,
            effectType = TraitEffectType.STARTING_GOLD,
            baseValue = 40.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "You didn't start from nothing.",
        ),
        
        TraitDefinition(
            id = "trait_extra_life",
            name = "Extra Life",
            description = "+1 starting life. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.RUN,
            effectType = TraitEffectType.STARTING_HEARTS,
            baseValue = 1.0,
            stackRule = StackRule.ADDITIVE,
            maxStacks = 3,
            flavorText = "One more chance.",
        ),
        
        TraitDefinition(
            id = "trait_titan",
            name = "Titan",
            description = "+25% tower max HP. Stacks multiplicatively.",
            rarity = TraitRarity.EPIC,
            category = TraitCategory.RUN,
            effectType = TraitEffectType.MAX_HP_BOOST,
            baseValue = 0.25,
            stackRule = StackRule.MULTIPLICATIVE,
            flavorText = "A tower that cannot fall.",
        ),
        
        TraitDefinition(
            id = "trait_early_bird",
            name = "Early Bird",
            description = "Item price scaling reduced by 1% per day. Stacks additively.",
            rarity = TraitRarity.UNCOMMON,
            category = TraitCategory.RUN,
            effectType = TraitEffectType.DAY_DISCOUNT,
            baseValue = 0.01,
            stackRule = StackRule.ADDITIVE,
            maxStacks = 5,
            flavorText = "The early bird gets the worm... and cheaper items.",
        ),
        
        // ============ BOSS TRAITS ============
        
        TraitDefinition(
            id = "trait_boss_slayer",
            name = "Boss Slayer",
            description = "+40% damage to Yagoo Boss. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.BOSS,
            effectType = TraitEffectType.BOSS_DAMAGE,
            baseValue = 40.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Even gods can bleed.",
        ),
        
        TraitDefinition(
            id = "trait_boss_resistant",
            name = "Boss Resistant",
            description = "-30% damage taken from Yagoo Boss. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.BOSS,
            effectType = TraitEffectType.BOSS_RESIST,
            baseValue = 0.30,
            stackRule = StackRule.ADDITIVE,
            flavorText = "His power is nothing to you.",
        ),
        
        // ============ SYNERGY TRAITS ============
        
        TraitDefinition(
            id = "trait_mascot_army",
            name = "Mascot Army",
            description = "Mascot items deal +30% damage. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.SYNERGY,
            effectType = TraitEffectType.MASCOT_SYNERGY,
            baseValue = 30.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "The mascots march to war.",
        ),
        
        TraitDefinition(
            id = "trait_weapon_mastery",
            name = "Weapon Mastery",
            description = "Weapon items have -20% cooldown. Stacks multiplicatively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.SYNERGY,
            effectType = TraitEffectType.WEAPON_SYNERGY,
            baseValue = 0.20,
            stackRule = StackRule.MULTIPLICATIVE,
            flavorText = "Every weapon is an extension of your will.",
        ),
        
        TraitDefinition(
            id = "trait_arcane_focus",
            name = "Arcane Focus",
            description = "Magic items have +15% multicast chance. Stacks additively.",
            rarity = TraitRarity.RARE,
            category = TraitCategory.SYNERGY,
            effectType = TraitEffectType.MAGIC_SYNERGY,
            baseValue = 15.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "The arcane flows through you.",
        ),
        
        TraitDefinition(
            id = "trait_steel_warden",
            name = "Steel Warden",
            description = "Gear items grant +4 block on activation. Stacks additively.",
            rarity = TraitRarity.UNCOMMON,
            category = TraitCategory.SYNERGY,
            effectType = TraitEffectType.GEAR_SYNERGY,
            baseValue = 4.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "Unbreakable defense.",
        ),
        
        TraitDefinition(
            id = "trait_feast",
            name = "Feast",
            description = "Food items heal +8 additional HP. Stacks additively.",
            rarity = TraitRarity.UNCOMMON,
            category = TraitCategory.SYNERGY,
            effectType = TraitEffectType.FOOD_SYNERGY,
            baseValue = 8.0,
            stackRule = StackRule.ADDITIVE,
            flavorText = "A feast fit for champions.",
        ),
        
        // ============ LEGENDARY TRAITS ============
        
        TraitDefinition(
            id = "trait_hololive_blessing",
            name = "Hololive Blessing",
            description = "Legendary: All stats +10%. Stacks uniquely.",
            rarity = TraitRarity.LEGENDARY,
            category = TraitCategory.SYNERGY,
            effectType = TraitEffectType.DAMAGE_BOOST, // Represents general boost
            baseValue = 10.0,
            stackRule = StackRule.UNIQUE,
            flavorText = "The idols watch over you.",
        ),
        
        TraitDefinition(
            id = "trait_yagoo_nemesis",
            name = "Yagoo Nemesis",
            description = "Legendary: Deal 2x damage to Yagoo Boss, take 50% less. Stacks uniquely.",
            rarity = TraitRarity.LEGENDARY,
            category = TraitCategory.BOSS,
            effectType = TraitEffectType.BOSS_DAMAGE,
            baseValue = 100.0,
            stackRule = StackRule.UNIQUE,
            flavorText = "You are the one who will end her.",
        ),
        
        TraitDefinition(
            id = "trait_infinite_mana",
            name = "Infinite Mana",
            description = "Legendary: All items have -50% cooldown and +2 multicast. Stacks uniquely.",
            rarity = TraitRarity.LEGENDARY,
            category = TraitCategory.COMBAT,
            effectType = TraitEffectType.COOLDOWN_REDUCTION,
            baseValue = 0.50,
            stackRule = StackRule.UNIQUE,
            flavorText = "Your power has no limit.",
        ),
        
        TraitDefinition(
            id = "trait_golden_age",
            name = "Golden Age",
            description = "Legendary: +100% gold, +50% XP, +2 daily income. Stacks uniquely.",
            rarity = TraitRarity.LEGENDARY,
            category = TraitCategory.ECONOMY,
            effectType = TraitEffectType.GOLD_BOOST,
            baseValue = 1.0,
            stackRule = StackRule.UNIQUE,
            flavorText = "The golden age begins now.",
        ),
        
        TraitDefinition(
            id = "trait_immortal",
            name = "Immortal",
            description = "Legendary: Tower cannot be reduced below 1 HP. Stacks uniquely.",
            rarity = TraitRarity.LEGENDARY,
            category = TraitCategory.DEFENSE,
            effectType = TraitEffectType.MAX_HP_BOOST, // Represents general survival
            baseValue = 1.0,
            stackRule = StackRule.UNIQUE,
            flavorText = "Death is not an option.",
        ),
    )
    
    fun getTrait(id: String): TraitDefinition? = ALL_TRAITS.find { it.id == id }
    
    fun getTraitsByRarity(rarity: TraitRarity): List<TraitDefinition> =
        ALL_TRAITS.filter { it.rarity == rarity }
    
    fun getTraitsByCategory(category: TraitCategory): List<TraitDefinition> =
        ALL_TRAITS.filter { it.category == category }
    
    /**
     * Calculate the stacked effect value for a trait won N times.
     */
    fun calculateStackedValue(trait: TraitDefinition, stackCount: Int): Double {
        if (stackCount <= 0) return 0.0
        if (stackCount > trait.maxStacks) return calculateStackedValue(trait, trait.maxStacks)
        
        return when (trait.stackRule) {
            StackRule.ADDITIVE -> trait.baseValue * stackCount
            StackRule.MULTIPLICATIVE -> {
                var result = 1.0
                for (i in 0 until stackCount) {
                    result *= (1.0 + trait.baseValue)
                }
                result - 1.0
            }
            StackRule.FLAT -> trait.baseValue + (stackCount - 1)
            StackRule.UNIQUE -> trait.baseValue
            StackRule.EXPONENTIAL -> trait.baseValue * Math.pow(1.5, (stackCount - 1).toDouble())
        }
    }
    
    /**
     * Get human-readable stacked effect description.
     */
    fun getStackedDescription(trait: TraitDefinition, stackCount: Int): String {
        val value = calculateStackedValue(trait, stackCount)
        return when (trait.effectType) {
            TraitEffectType.DAMAGE_BOOST -> "+${value.toInt()}% damage"
            TraitEffectType.COOLDOWN_REDUCTION -> "-${(value * 100).toInt()}% cooldown"
            TraitEffectType.CRIT_BOOST -> "+${value.toInt()}% crit chance"
            TraitEffectType.CRIT_DAMAGE -> "+${value.toInt()}% crit damage"
            TraitEffectType.LIFESTEAL -> "+${value.toInt()}% lifesteal"
            TraitEffectType.SHIELD_GENERATION -> "+${value.toInt()} block per activation"
            TraitEffectType.POISON_AMPLIFIER -> "+${(value * 100).toInt()}% poison damage"
            TraitEffectType.GOLD_BOOST -> "+${(value * 100).toInt()}% gold"
            TraitEffectType.SELL_BONUS -> "+${(value * 100).toInt()}% sell value"
            TraitEffectType.REROLL_DISCOUNT -> "-${(value * 100).toInt()}% reroll cost"
            TraitEffectType.XP_BOOST -> "+${(value * 100).toInt()}% XP"
            TraitEffectType.INCOME_BOOST -> "+${value.toInt()} daily income"
            TraitEffectType.SHOP_SLOTS -> "+${value.toInt()} shop offers"
            TraitEffectType.STARTING_GOLD -> "+${value.toInt()} starting gold"
            TraitEffectType.STARTING_HEARTS -> "+${value.toInt()} starting lives"
            TraitEffectType.MAX_HP_BOOST -> "+${(value * 100).toInt()}% max HP"
            TraitEffectType.DAY_DISCOUNT -> "-${(value * 100).toInt()}% price scaling/day"
            TraitEffectType.BOSS_DAMAGE -> "+${value.toInt()}% boss damage"
            TraitEffectType.BOSS_RESIST -> "-${(value * 100).toInt()}% boss damage taken"
            TraitEffectType.MASCOT_SYNERGY -> "+${value.toInt()}% mascot damage"
            TraitEffectType.WEAPON_SYNERGY -> "-${(value * 100).toInt()}% weapon cooldown"
            TraitEffectType.MAGIC_SYNERGY -> "+${value.toInt()}% magic multicast"
            TraitEffectType.GEAR_SYNERGY -> "+${value.toInt()} gear block per activation"
            TraitEffectType.FOOD_SYNERGY -> "+${value.toInt()} food heal"
            TraitEffectType.POISON_AMPLIFIER -> "+${(value * 100).toInt()}% poison"
            TraitEffectType.BURN_CHAIN -> "Burn spreads to ${value.toInt()} adjacent items"
            TraitEffectType.BLEED_STACK -> "Bleed lasts +${value.toInt()} seconds"
            TraitEffectType.SHOCK_CHAIN -> "${value.toInt()}% shock chain chance"
            TraitEffectType.CONSUMABLE_DROP -> "${(value * 100).toInt()}% consumable drop rate"
            TraitEffectType.LEGENDARY_RATE -> "+${value.toInt()}% legendary rate"
            TraitEffectType.OVERHEAL_CAP -> "Overcap: ${value.toInt()}%"
            TraitEffectType.MULTICAST_CHANCE -> "${value.toInt()}% multicast chance"
            TraitEffectType.REFLECT_DAMAGE -> "${value.toInt()}% damage reflected"
            else -> "${value.toInt()}"
        }
    }
}

/**
 * Runtime trait state for an active run.
 */
data class ActiveTrait(
    val definition: TraitDefinition,
    val stackCount: Int,
)

/**
 * Computed trait modifiers applied to combat and shop.
 */
data class TraitModifiers(
    val damageMult: Double = 1.0,
    val cooldownMult: Double = 1.0,
    val critChanceFlat: Double = 0.0,
    val critDamageMult: Double = 1.0,
    val multicastChance: Double = 0.0,
    val multicastFlat: Int = 0,
    val lifestealFlat: Double = 0.0,
    val shieldFlat: Double = 0.0,
    val reflectFlat: Double = 0.0,
    val overheatCap: Double = 1.5,
    val poisonMult: Double = 1.0,
    val burnChain: Int = 0,
    val bleedExtraSeconds: Int = 0,
    val shockChainChance: Double = 0.0,
    val goldMult: Double = 1.0,
    val sellMult: Double = 1.0,
    val rerollDiscount: Double = 0.0,
    val xpMult: Double = 1.0,
    val incomeFlat: Int = 0,
    val shopSlotsExtra: Int = 0,
    val freezeFreeReroll: Boolean = false,
    val consumableDropRate: Double = 0.0,
    val legendaryRateFlat: Double = 0.0,
    val startingGoldFlat: Int = 0,
    val startingHeartsFlat: Int = 0,
    val maxHpMult: Double = 1.0,
    val dayDiscount: Double = 0.0,
    val bossDamageMult: Double = 1.0,
    val bossResist: Double = 0.0,
    val enemyDamageMult: Double = 1.0,
    val mascotDamageMult: Double = 1.0,
    val weaponCooldownMult: Double = 1.0,
    val magicMulticastFlat: Int = 0,
    val gearBlockFlat: Int = 0,
    val foodHealFlat: Int = 0,
    val immortal: Boolean = false,
)

object TraitModifierCalculator {
    
    fun calculate(traits: List<ActiveTrait>): TraitModifiers {
        var damageMult = 1.0
        var cooldownMult = 1.0
        var critChanceFlat = 0.0
        var critDamageMult = 1.0
        var multicastChance = 0.0
        var multicastFlat = 0
        var lifestealFlat = 0.0
        var shieldFlat = 0.0
        var reflectFlat = 0.0
        var overheatCap = 1.5
        var poisonMult = 1.0
        var burnChain = 0
        var bleedExtraSeconds = 0
        var shockChainChance = 0.0
        var goldMult = 1.0
        var sellMult = 1.0
        var rerollDiscount = 0.0
        var xpMult = 1.0
        var incomeFlat = 0
        var shopSlotsExtra = 0
        var freezeFreeReroll = false
        var consumableDropRate = 0.0
        var legendaryRateFlat = 0.0
        var startingGoldFlat = 0
        var startingHeartsFlat = 0
        var maxHpMult = 1.0
        var dayDiscount = 0.0
        var bossDamageMult = 1.0
        var bossResist = 0.0
        val enemyDamageMult = 1.0
        var mascotDamageMult = 1.0
        var weaponCooldownMult = 1.0
        var magicMulticastFlat = 0
        var gearBlockFlat = 0
        var foodHealFlat = 0
        var immortal = false

        for (active in traits) {
            val def = active.definition
            val stacks = active.stackCount
            val stackedVal = TraitCatalog.calculateStackedValue(def, stacks)

            when (def.effectType) {
                TraitEffectType.DAMAGE_BOOST -> {
                    if (def.id == "trait_hololive_blessing") {
                        val mult = 1.0 + stackedVal / 100.0
                        damageMult *= mult
                        maxHpMult *= mult
                        poisonMult *= mult
                        critChanceFlat += stackedVal
                        goldMult *= mult
                        xpMult *= mult
                        sellMult *= mult
                    } else {
                        damageMult *= (1.0 + stackedVal / 100.0)
                    }
                }
                TraitEffectType.COOLDOWN_REDUCTION -> {
                    cooldownMult *= (1.0 - stackedVal)
                    if (def.id == "trait_infinite_mana") {
                        multicastFlat += 2
                    }
                }
                TraitEffectType.MULTICAST_CHANCE -> multicastChance += stackedVal
                TraitEffectType.CRIT_BOOST -> critChanceFlat += stackedVal
                TraitEffectType.CRIT_DAMAGE -> critDamageMult *= (1.0 + stackedVal / 100.0)
                TraitEffectType.LIFESTEAL -> lifestealFlat += stackedVal
                TraitEffectType.SHIELD_GENERATION -> shieldFlat += stackedVal
                TraitEffectType.REFLECT_DAMAGE -> reflectFlat += stackedVal
                TraitEffectType.OVERHEAL_CAP -> overheatCap = stackedVal / 100.0
                TraitEffectType.POISON_AMPLIFIER -> poisonMult *= (1.0 + stackedVal)
                TraitEffectType.BURN_CHAIN -> burnChain += stackedVal.toInt()
                TraitEffectType.BLEED_STACK -> bleedExtraSeconds += stackedVal.toInt()
                TraitEffectType.SHOCK_CHAIN -> shockChainChance += stackedVal / 100.0
                TraitEffectType.GOLD_BOOST -> {
                    goldMult *= (1.0 + stackedVal)
                    if (def.id == "trait_golden_age") {
                        xpMult *= 1.50
                        incomeFlat += 2
                    }
                }
                TraitEffectType.SELL_BONUS -> sellMult *= (1.0 + stackedVal)
                TraitEffectType.REROLL_DISCOUNT -> rerollDiscount = (rerollDiscount + stackedVal).coerceAtMost(0.50)
                TraitEffectType.XP_BOOST -> xpMult *= (1.0 + stackedVal)
                TraitEffectType.INCOME_BOOST -> incomeFlat += stackedVal.toInt()
                TraitEffectType.SHOP_SLOTS -> shopSlotsExtra += stackedVal.toInt()
                TraitEffectType.REROLL_FREEZE -> freezeFreeReroll = true
                TraitEffectType.CONSUMABLE_DROP -> consumableDropRate += stackedVal
                TraitEffectType.LEGENDARY_RATE -> legendaryRateFlat += stackedVal / 100.0
                TraitEffectType.STARTING_GOLD -> startingGoldFlat += stackedVal.toInt()
                TraitEffectType.STARTING_HEARTS -> startingHeartsFlat += stackedVal.toInt()
                TraitEffectType.MAX_HP_BOOST -> {
                    if (def.id == "trait_immortal") {
                        immortal = true
                    } else {
                        maxHpMult *= (1.0 + stackedVal)
                    }
                }
                TraitEffectType.DAY_DISCOUNT -> dayDiscount += stackedVal
                TraitEffectType.BOSS_DAMAGE -> {
                    bossDamageMult *= (1.0 + stackedVal / 100.0)
                    if (def.id == "trait_yagoo_nemesis") {
                        bossResist = (bossResist + 0.50).coerceAtMost(0.90)
                    }
                }
                TraitEffectType.BOSS_RESIST -> bossResist = (bossResist + stackedVal).coerceAtMost(0.90)
                TraitEffectType.MASCOT_SYNERGY -> mascotDamageMult *= (1.0 + stackedVal / 100.0)
                TraitEffectType.WEAPON_SYNERGY -> weaponCooldownMult *= (1.0 - stackedVal)
                TraitEffectType.MAGIC_SYNERGY -> magicMulticastFlat += stackedVal.toInt()
                TraitEffectType.GEAR_SYNERGY -> gearBlockFlat += stackedVal.toInt()
                TraitEffectType.FOOD_SYNERGY -> foodHealFlat += stackedVal.toInt()
            }
        }

        return TraitModifiers(
            damageMult = damageMult,
            cooldownMult = cooldownMult.coerceAtLeast(0.20),
            critChanceFlat = critChanceFlat,
            critDamageMult = critDamageMult,
            multicastChance = multicastChance,
            multicastFlat = multicastFlat,
            lifestealFlat = lifestealFlat,
            shieldFlat = shieldFlat,
            reflectFlat = reflectFlat,
            overheatCap = overheatCap,
            poisonMult = poisonMult,
            burnChain = burnChain,
            bleedExtraSeconds = bleedExtraSeconds,
            shockChainChance = shockChainChance,
            goldMult = goldMult,
            sellMult = sellMult,
            rerollDiscount = rerollDiscount,
            xpMult = xpMult,
            incomeFlat = incomeFlat,
            shopSlotsExtra = shopSlotsExtra,
            freezeFreeReroll = freezeFreeReroll,
            consumableDropRate = consumableDropRate,
            legendaryRateFlat = legendaryRateFlat,
            startingGoldFlat = startingGoldFlat,
            startingHeartsFlat = startingHeartsFlat,
            maxHpMult = maxHpMult,
            dayDiscount = dayDiscount,
            bossDamageMult = bossDamageMult,
            bossResist = bossResist,
            enemyDamageMult = enemyDamageMult,
            mascotDamageMult = mascotDamageMult,
            weaponCooldownMult = weaponCooldownMult.coerceAtLeast(0.20),
            magicMulticastFlat = magicMulticastFlat,
            gearBlockFlat = gearBlockFlat,
            foodHealFlat = foodHealFlat,
            immortal = immortal,
        )
    }
}
