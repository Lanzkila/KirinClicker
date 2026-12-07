package com.kirin.clicker.feature.clickergame

/**
 * Immutable game state. Every action returns a new valid state or null when the
 * action cannot be applied, keeping currency updates atomic and overflow-safe.
 */
data class ClickerGameState(
    val coins: Long = 0L,
    val tapPower: Int = 1
) {
    init {
        require(coins >= 0L) { "Coin balance cannot be negative." }
        require(tapPower >= 1) { "Tap power must be positive." }
    }

    val level: Long
        get() = (coins / COINS_PER_LEVEL) + 1L

    val levelProgress: Float
        get() = (coins % COINS_PER_LEVEL).toFloat() / COINS_PER_LEVEL.toFloat()

    val upgradeCost: Long
        get() = tapPower.toLong() * UPGRADE_COST_PER_POWER

    val canTap: Boolean
        get() = coins <= Long.MAX_VALUE - tapPower.toLong()

    val canUpgrade: Boolean
        get() = tapPower < Int.MAX_VALUE && coins >= upgradeCost

    fun tap(): ClickerGameState? {
        if (!canTap) return null
        return copy(coins = coins + tapPower.toLong())
    }

    fun upgrade(): ClickerGameState? {
        if (!canUpgrade) return null
        return copy(
            coins = coins - upgradeCost,
            tapPower = tapPower + 1
        )
    }

    companion object {
        const val COINS_PER_LEVEL = 100L
        const val UPGRADE_COST_PER_POWER = 50L

        fun fromStored(coins: Long, tapPower: Int): ClickerGameState =
            ClickerGameState(
                coins = coins.coerceAtLeast(0L),
                tapPower = tapPower.coerceAtLeast(1)
            )
    }
}