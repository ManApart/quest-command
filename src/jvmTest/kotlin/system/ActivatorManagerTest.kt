package system

import core.DependencyInjector
import core.body.*
import core.properties.Properties
import core.thing.activator.ActivatorManager
import core.thing.activator.dsl.ActivatorsCollection
import core.thing.activator.dsl.ActivatorsMock
import core.thing.thing
import kotlinx.coroutines.runBlocking
import kotlin.test.Test


import traveling.location.location.LocationManager
import traveling.location.location.LocationThing
import traveling.location.location.LocationsCollection
import traveling.location.location.LocationsMock
import traveling.location.network.DEFAULT_NETWORK
import traveling.location.network.NetworkStrings.PLAYER_START_LOCATION
import traveling.location.network.NetworkStrings.PLAYER_START_NETWORK
import traveling.location.network.NetworksCollection
import traveling.location.network.NetworksMock
import traveling.location.network.networks
import traveling.position.NO_VECTOR
import kotlin.test.BeforeTest
import kotlin.test.assertEquals

class ActivatorManagerTest {

    @BeforeTest
    fun setup() {
        val networksMock = NetworksMock(networks {
            network(DEFAULT_NETWORK.name) {
                locationNode(PLAYER_START_LOCATION)
            }
            network(PLAYER_START_NETWORK) {
                locationNode(PLAYER_START_LOCATION)
            }
        })

        DependencyInjector.setImplementation(NetworksCollection::class, networksMock)
        DependencyInjector.setImplementation(LocationsCollection::class, LocationsMock())
        LocationManager.reset()

        DependencyInjector.setImplementation(BodysCollection::class, BodysMock())
        BodyManager.reset()
    }

    @Test
    fun propsAreExtended() {
        runBlocking {
            val activator = thing("Thing") {
                props { value("test", "badValue") }
            }
            val mock = ActivatorsMock(listOf(activator))
            DependencyInjector.setImplementation(ActivatorsCollection::class, mock)
            ActivatorManager.reset()

            val thing = LocationThing("Thing", null, null, null, NO_VECTOR, Properties("test" to "good value"))
            val result = ActivatorManager.getActivatorsFromLocationThings(listOf(thing)).first().second

            assertEquals("good value", result.propString("test"))
        }
    }

}
