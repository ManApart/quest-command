package quests


import core.Player
import core.thing.Thing
import use.interaction.InteractEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuestTest {
    private val fakePlayer = Player("Fake", Thing("Fake"))


    @Test
    fun lowestStageIfNoCurrentActiveStage() {
        val quest = createQuest()
        assertEquals(1, quest.getListenedForEvents().first().stage)
    }

    @Test
    fun activeQuestIsLowestStageAfterCurrentStage() {
        val currentStage = 2
        val quest = createQuest(5, currentStage)
        assertEquals(currentStage + 1, quest.getListenedForEvents().first().stage)
    }

    @Test
    fun highestStageReturnedIfStageIsLastStage() {
        val currentStage = 4
        val quest = createQuest(5, currentStage)
        assertEquals(5, quest.getListenedForEvents().first().stage)
    }

    @Test
    fun noStagesAfterCurrent() {
        val currentStage = 6
        val quest = createQuest(5, currentStage)
        assertTrue(quest.getListenedForEvents().isEmpty())
    }

    private fun createQuest(stages: Int = 5, currentStage: Int = 0): QuestInstance {
        val recipe = quest("Test") {
            (1..stages).forEach {
                stage(it) {
                    trigger(InteractEvent::class) {

                    }
                }
            }
        }.first().build()
        val instance = QuestInstance(fakePlayer, recipe.name, recipe)
        instance.stage = currentStage
        instance.calculateListenedForEvents()
        return instance
    }
}
