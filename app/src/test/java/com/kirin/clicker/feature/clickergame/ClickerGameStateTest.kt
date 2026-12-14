package com.kirin.clicker.feature.clickergame

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClickerGameStateTest {
    @Test
    fun tapAddsCurrentPower() {
        val updated = ClickerGameState(coins = 10L, tapPower = 3).tap()

        assertEquals(13L, updated?.coins)
        assertEquals(3, updated?.tapPower)
    }

    @Test
    fun tapDoesNotOverflowLongBalance() {
        val state = ClickerGameState(coins = Long.MAX_VALUE, tapPower = 1)

        assertFalse(state.canTap)
        assertNull(state.tap())
    }

    @Test
    fun upgradeDeductsCoinsAndIncreasesPowerAtomically() {
        val updated = ClickerGameState(coins = 150L, tapPower = 2).upgrade()

        assertEquals(50L, updated?.coins)
        assertEquals(3, updated?.tapPower)
    }

    @Test
    fun upgradeIsRejectedWhenCoinsAreInsufficient() {
        val state = ClickerGameState(coins = 99L, tapPower = 2)

        assertFalse(state.canUpgrade)
        assertNull(state.upgrade())
        assertEquals(99L, state.coins)
        assertEquals(2, state.tapPower)
    }

    @Test
    fun storedValuesAreSanitized() {
        val restored = ClickerGameState.fromStored(coins = -500L, tapPower = 0)

        assertEquals(0L, restored.coins)
        assertEquals(1, restored.tapPower)
    }

    @Test
    fun levelAndProgressFollowCoinBalance() {
        val state = ClickerGameState(coins = 250L, tapPower = 1)

        assertEquals(3L, state.level)
        assertEquals(0.5f, state.levelProgress, 0.001f)
    }

    @Test
    fun maximumPowerCannotBeUpgradedAgain() {
        val state = ClickerGameState(coins = Long.MAX_VALUE, tapPower = Int.MAX_VALUE)

        assertFalse(state.canUpgrade)
        assertNull(state.upgrade())
    }

    @Test
    fun maximumPowerUpgradeCostDoesNotOverflowLong() {
        val state = ClickerGameState(coins = Long.MAX_VALUE, tapPower = Int.MAX_VALUE)

        assertEquals(Int.MAX_VALUE.toLong() * 50L, state.upgradeCost)
        assertTrue(state.upgradeCost > 0L)
    }
}