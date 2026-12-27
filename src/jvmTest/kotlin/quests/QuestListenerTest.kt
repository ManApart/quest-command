package quests

import core.DependencyInjector
import core.GameManager
import core.GameState
import core.body.*
import core.events.EventManager
import core.thing.Thing
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.BeforeAll
import kotlin.test.Test

import traveling.location.location.LocationManager
import traveling.location.location.LocationsCollection
import traveling.location.location.LocationsMock
import traveling.location.network.NetworksCollection
import traveling.location.network.NetworksMock
import use.interaction.InteractEvent
import kotlin.test.assertEquals

class QuestListenerTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setup() {
            runBlocking {
                DependencyInjector.setImplementation(BodysCollection::class, BodysMock())
                BodyManager.reset()

                DependencyInjector.setImplementation(NetworksCollection::class, NetworksMock())
                DependencyInjector.setImplementation(LocationsCollection::class, LocationsMock())
                LocationManager.reset()
            }
        }
    }

    @Test
    fun oneQuestListenerIsRemovedOnExecute() {
        val quests = quests {
            quest("Test Quest") {
                stage(10) {
                    trigger(InteractEvent::class) {
                        condition { e, _ -> e.interactionTarget.name == "Pie" }
                    }
                }
            }
            quest("Test Quest2") {
                stage(10) {
                    trigger(InteractEvent::class) {
                        condition { e, _ -> e.interactionTarget.name == "Apple" }
                    }
                }
            }
        }

        resetQuests(quests)

        //Only the apple event is executed
        val testEvent = InteractEvent(GameState.player.thing, Thing("Apple"))
        val listener = QuestListener()
        runBlocking { listener.complete(testEvent) }

        val results = listener.getListeners()
        assertEquals(1, results.size)
        assertEquals(1, results[InteractEvent::class]?.size)
    }

    @Test
    fun bothQuestListenersAreRemovedOnExecute() {
        val quests = quests {
            quest("Test Quest") {
                stage(10) {
                    trigger(InteractEvent::class) { }
                }
            }
            quest("Test Quest2") {
                stage(10) {
                    trigger(InteractEvent::class) { }
                }
            }
        }
        resetQuests(quests)

        //Both events are executed
        val testEvent = InteractEvent(GameState.player.thing, Thing("Apple"))
        val listener = QuestListener()

        runBlocking { listener.complete(testEvent) }

        val results = listener.getListeners()
        assertEquals(0, results.size)
        assertEquals(null, results[InteractEvent::class])
    }

    @Test
    fun eventListIsRemovedIfEmpty() {
        val quests = quests {
            quest("Test Quest") {
                stage(10) {
                    trigger(InteractEvent::class) { }
                }
            }
        }
        resetQuests(quests)

        val testEvent = InteractEvent(GameState.player.thing, Thing("Apple"))
        val listener = QuestListener()
        runBlocking { listener.complete(testEvent) }
        val results = listener.getListeners()
        assertEquals(0, results.size)
    }

    private fun resetQuests(quests: List<QuestBuilder>) {
        DependencyInjector.setImplementation(QuestsCollection::class, QuestsMock(quests))
        QuestManager.reset()
        GameState.players.clear()
        runBlocking {
            GameState.putPlayer(GameManager.newPlayer())
        }
    }
}
