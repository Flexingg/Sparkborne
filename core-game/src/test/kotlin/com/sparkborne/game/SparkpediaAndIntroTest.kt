package com.sparkborne.game

import com.sparkborne.game.catalog.GameCatalog
import com.sparkborne.game.engine.CombatAction
import com.sparkborne.game.engine.CombatResolver
import com.sparkborne.game.engine.ExpeditionManager
import com.sparkborne.game.engine.SparkpediaEngine
import com.sparkborne.game.engine.TelemetryRulesEngine
import com.sparkborne.game.engine.WorldManager
import com.sparkborne.game.model.IntroQuestStep
import com.sparkborne.telemetry.dto.CheckInMeasurementDto
import com.sparkborne.telemetry.normalizer.SnapshotIdempotency
import com.sparkborne.telemetry.normalizer.TelemetryNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SparkpediaAndIntroTest {

    @Test
    fun `fresh start is strictly Level 0 with starter steps and no SparkyFitness gate`() {
        val fresh = GameCatalog.initialGameState()
        assertEquals(0, fresh.player.level)
        assertEquals(0, fresh.player.xp)
        assertEquals(GameCatalog.STARTER_STEPS, fresh.player.savedSteps)
        assertTrue(fresh.monsters.isEmpty())
        assertTrue(fresh.eggs.isEmpty())
        assertNull(fresh.activeMonsterId)
        assertTrue(fresh.completedContractIds.isEmpty())
        assertEquals(IntroQuestStep.START_FIRST_ACTIVITY, fresh.introQuest.currentStep)

        // Syncing telemetry before starting quests seeds baseline stats/buffs only
        val snap = TelemetryNormalizer.normalize(
            date = "2026-11-22",
            dailySummary = null,
            checkIn = CheckInMeasurementDto(entryDate = "2026-11-22", steps = 9000.0, weight = 85.0),
            sleepEntries = emptyList(),
            syncedAtEpochMs = 1_000L,
        )
        val delta = SnapshotIdempotency.computeDelta(null, snap)
        val synced = TelemetryRulesEngine.applyTelemetry(fresh, snap, delta, null).state

        assertEquals(0, synced.player.level)
        assertTrue(synced.monsters.isEmpty())
        assertTrue(synced.eggs.isEmpty())
        assertTrue(synced.completedContractIds.isEmpty())
        assertEquals(IntroQuestStep.START_FIRST_ACTIVITY, synced.introQuest.currentStep)
        assertTrue("guide_telemetry_map" in synced.unlockedCodexIds)
    }

    @Test
    fun `completing intro quest works out-of-the-box with starter reserves and promotes to Level 1`() {
        val startDate = LocalDate.of(2026, 11, 22)
        var state = GameCatalog.initialGameState()

        // Step 1: Start first Town Task directly (no SparkyFitness required)
        state = WorldManager.startActivity(state, "act_ember_mining").getOrThrow()
        assertEquals(IntroQuestStep.ACCEPT_INTRO_QUEST, state.introQuest.currentStep)

        // Step 2: Accept & clear "The Ember Nest" using starter 1,500 steps + 300 kcal reserve!
        state = ExpeditionManager.startExpedition(state, SparkpediaEngine.INTRO_CONTRACT_ID, startDate).getOrThrow()

        for (i in 0 until 2) {
            state = com.sparkborne.game.engine.StepBankManager.spendBankedStepsOnDelve(state).getOrThrow()
            state = ExpeditionManager.enterCurrentNode(state).getOrThrow()

            var turns = 0
            while (state.activeExpedition?.activeCombat != null && turns < 20) {
                state = CombatResolver.performAction(state, CombatAction.Strike)
                turns++
            }
        }

        assertTrue(state.introQuest.isComplete)
        assertTrue(state.player.level >= 1)
        assertEquals(1, state.eggs.size)
        assertEquals("Warm Ember Egg", state.eggs.single().name)
        assertTrue("guide_eggs_evolution" in state.unlockedCodexIds)
    }

    @Test
    fun `legacy saves on SYNC_SPARKY advance straight to intro delve when starting an activity`() {
        val legacy = GameCatalog.initialGameState().copy(
            introQuest = com.sparkborne.game.model.IntroQuestState(currentStep = IntroQuestStep.SYNC_SPARKY),
        )
        val started = WorldManager.startActivity(legacy, "act_ember_mining").getOrThrow()
        assertEquals(IntroQuestStep.ACCEPT_INTRO_QUEST, started.introQuest.currentStep)
    }
}
