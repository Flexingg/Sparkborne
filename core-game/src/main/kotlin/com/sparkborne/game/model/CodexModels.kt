package com.sparkborne.game.model

import kotlinx.serialization.Serializable

@Serializable
enum class CodexCategory(val displayName: String, val icon: String) {
    GUIDES("Guides", "📖"),
    WORLD("World & Towns", "🗺"),
    SHOPKEEPERS("Shopkeepers", "🛒"),
    BEASTS("Beasts & Eggs", "🐉"),
    GEAR("Gear & Spells", "⚔"),
    ACTIVITIES("Activities", "⛏"),
}

@Serializable
data class CodexEntry(
    val id: String,
    val category: CodexCategory,
    val title: String,
    val subtitle: String,
    val summary: String,
    val mechanicsDetail: String,
    val unlockHint: String,
)

@Serializable
enum class IntroQuestStep(
    val stepNumber: Int,
    val title: String,
    val objective: String,
    val tip: String,
) {
    SYNC_SPARKY(
        stepNumber = 1,
        title = "Work Your First Task",
        objective = "Start a Town Task in Emberhearth and spend your starter effort to earn Gold, Ore & XP.",
        tip = "Your phone pedometer & Health Connect fill your effort banks as you move. You also start with starter reserves so you can jump straight in!",
    ),
    VISIT_EMBERHEARTH(
        stepNumber = 1,
        title = "Work Your First Task",
        objective = "Start a Town Task in Emberhearth and spend your starter effort to earn Gold, Ore & XP.",
        tip = "Real-world steps, workouts, and water fill your effort reservoirs. Spend them on Town Tasks anytime you sit down to play.",
    ),
    START_FIRST_ACTIVITY(
        stepNumber = 1,
        title = "Work Your First Task",
        objective = "Start a Town Task in Emberhearth and spend your starter effort to earn Gold, Ore & XP.",
        tip = "Real-world movement fills your effort reservoirs. Start Basalt Mining below and tap Spend to claim your first loot!",
    ),
    ACCEPT_INTRO_QUEST(
        stepNumber = 2,
        title = "Clear 'The Ember Nest'",
        objective = "Enter 'The Ember Nest' delve, defeat the Ash-Whelp, and claim your first Monster Egg!",
        tip = "Use your starter Steps to reach each room and Energy to battle. Winning promotes you to Level 1 and unlocks your first companion egg!",
    ),
    COMPLETED(
        stepNumber = 3,
        title = "Sparkborne Awakened",
        objective = "You're Level 1 with your first Monster Egg! Move in real life to fuel tasks, delves & hatching.",
        tip = "Open Sparkpedia anytime to check mechanics, towns, and companion evolutions.",
    ),
}

@Serializable
data class IntroQuestState(
    val currentStep: IntroQuestStep = IntroQuestStep.START_FIRST_ACTIVITY,
    val firstEggClaimed: Boolean = false,
) {
    val isComplete: Boolean
        get() = currentStep == IntroQuestStep.COMPLETED && firstEggClaimed
}
