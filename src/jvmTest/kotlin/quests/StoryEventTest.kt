package quests

import use.interaction.InteractEvent
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StoryEventTest {

    @Test
    fun canBeListenedForExactStage() {
        val event = createEvent(5)
        assertTrue(event.canBeListenedFor(5, setOf()))
    }

    @Test
    fun canNotBeListenedForExactStage() {
        val event = createEvent(5)
        assertFalse(event.canBeListenedFor(4, setOf()))
    }

    @Test
    fun canNotBeListenedForExactStageAbove() {
        val event = createEvent(5)
        assertFalse(event.canBeListenedFor(6, setOf()))
    }

    @Test
    fun canNotBeListenedForCompleted() {
        val event = createEvent(5)
        assertFalse(event.canBeListenedFor(5, setOf(event.stage)))
    }

    @Test
    fun canBeListenedForCompletedRepeatable() {
        val event = createEvent(5, repeatable = true)
        assertTrue(event.canBeListenedFor(5, setOf(event.stage)))
    }

    @Test
    fun canBeListenedForAvailableAfter() {
        val event = createEvent(10, availableAfter = 5) //before defaults to 10 in this case
        assertTrue(event.canBeListenedFor(7, setOf()))
    }

    @Test
    fun canBeListenedForAvailableBefore() {
        val event = createEvent(5, availableBefore = 20) //after defaults to 10 in this case
        assertTrue(event.canBeListenedFor(15, setOf()))
    }

    private fun createEvent(previousStage: Int, availableBefore: Int = -1, availableAfter: Int = -1, repeatable: Boolean = false): StoryEvent {
        val event = StoryEvent("quest", 100, "journal", ConditionalEvents(InteractEvent::class), repeatable, availableAfter, availableBefore)
        event.setDefaultAvailability(previousStage)
        return event
    }
}