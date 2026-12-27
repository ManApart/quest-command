package quests


import core.Player
import core.thing.Thing
import kotlin.test.Test
import use.interaction.InteractEvent
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuestTest {
    private val fakePlayer = Player("Fake", Thing("Fake"))


    @Test
    fun lowestStageIfNoCurrentActiveStage() {
        val quest = createQuest()
        assertEquals(10, quest.getListenedForEvents().first().stage)
    }

    @Test
    fun activeQuestIsLowestStageAfterCurrentStage() {
        val currentStage = 2
        val quest = createQuest()
        quest.stage = currentStage
        assertEquals(currentStage + 1, quest.getListenedForEvents().first().stage)
    }

    @Test
    fun highestStageReturnedIfStageIsLastStage() {
        val currentStage = 4
        val quest = createQuest()
        quest.stage = currentStage
        assertEquals(5, quest.getListenedForEvents().first().stage)
    }

    @Test
    fun noStagesAfterCurrent() {
        val currentStage = 6
        val quest = createQuest()
        quest.stage = currentStage

        assertTrue(quest.getListenedForEvents().isEmpty())
    }

    private fun createQuest(stages: Int = 5): QuestInstance {
        val recipe = quest("Test") {
            (0 until stages).forEach {
                stage(it) { }
            }
        }.first().build()
        val instance = QuestInstance(fakePlayer, recipe.name, recipe)
        instance.calculateListenedForEvents()
        return instance
    }
}
