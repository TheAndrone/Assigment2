package de.seuhd.worldcup

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BettingServiceTest {

    private fun match(id: Int, home: String, away: String, hs: Int?, aws: Int?) =
        Match(
            matchId = id,
            round = "Matchday 1",
            date = "2026-06-01",
            homeTeam = home,
            awayTeam = away,
            homeScore = hs,
            awayScore = aws,
            ground = "Test Stadium"
        )

    @BeforeTest
    fun resetBets() {
        BettingService.clear()
    }

    // ── evaluateBonus ──────────────────────────────────────────────────────────

    @Test
    fun `evaluateBonus awards 3 points for an exact score prediction`() {
        val matches = listOf(match(1, "Germany", "Brazil", 2, 1))
        BettingService.placeBet(Bet(1, Prediction.HOME_WIN, 2, 1))

        val bonus = BettingService.evaluateBonus(matches)

        assertEquals(3, bonus)
    }

    @Test
    fun `evaluateBonus awards 1 point for correct outcome without exact score`() {
        val matches = listOf(match(1, "Germany", "Brazil", 2, 1))
        BettingService.placeBet(Bet(1, Prediction.HOME_WIN, 7, 1))

        val bonus = BettingService.evaluateBonus(matches)

        assertEquals(1, bonus)    
    }

    @Test
    fun `evaluateBonus awards 0 points for a wrong prediction`() {
        val matches = listOf(match(1, "Germany", "Brazil", 2, 1))
        BettingService.placeBet(Bet(1, Prediction.AWAY_WIN, 1, 2))

        val bonus = BettingService.evaluateBonus(matches)

        assertEquals(0, bonus) 
    }

    @Test
    fun `evaluateBonus ignores unplayed matches`() {
        val matches = listOf(match(1, "Germany", "Brazil", 2, 1), match(2, "France", "Argentina", null, null))
        BettingService.placeBet(Bet(1, Prediction.HOME_WIN, 2, 1))
        BettingService.placeBet(Bet(2, Prediction.HOME_WIN, 2, 1))

        val bonus = BettingService.evaluateBonus(matches)

        assertEquals(3, bonus) 
    }

    // ── removeBet ─────────────────────────────────────────────────────────────

    @Test
    fun `removeBet removes an existing bet so it no longer affects evaluation`() {
        val matches = listOf(match(1, "Germany", "Brazil", 2, 1))
        BettingService.placeBet(Bet(1, Prediction.HOME_WIN, 2, 1))
        BettingService.removeBet(1)

        val bonus = BettingService.evaluateBonus(matches)

        assertEquals(0, bonus) 
    }

    @Test
    fun `removeBet does nothing when no bet exists for that matchId`() {
        val matches = listOf(match(1, "Germany", "Brazil", 2, 1), match(2, "France", "Argentina", 1, 1))
        BettingService.placeBet(Bet(1, Prediction.HOME_WIN, 2, 1))
        BettingService.removeBet(2)

        val bonus = BettingService.evaluateBonus(matches)

        assertEquals(3, bonus) 
    }

    // ── changeBet ─────────────────────────────────────────────────────────────

    @Test
    fun `changeBet updates the prediction for an existing bet`() {
        val matches = listOf(match(1, "Germany", "Brazil", 2, 1), match(2, "France", "Argentina", 1, 1))
        BettingService.placeBet(Bet(1, Prediction.HOME_WIN, 2, 1))
        BettingService.placeBet(Bet(2, Prediction.HOME_WIN, 2, 1))
        BettingService.changeBet(Bet(2, Prediction.DRAW, 1, 1))

        val bonus = BettingService.evaluateBonus(matches)

        assertEquals(6, bonus) 
    }

    @Test
    fun `changeBet throws when no bet exists for that matchId`() {
        val matches = listOf(match(1, "Germany", "Brazil", 2, 1), match(2, "France", "Argentina", 1, 1))
        BettingService.placeBet(Bet(1, Prediction.HOME_WIN, 2, 1))
        assertFailsWith<IllegalArgumentException> {
            BettingService.changeBet(Bet(2, Prediction.DRAW, 1, 1))
        }
    }
}