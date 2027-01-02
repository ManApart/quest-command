package validation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import traveling.location.location.LocationManager
import kotlin.test.Test

class LocationSmokeTester {

    @Test
    fun validate() {
        runBlocking {
            LocationManager.getNetworks().map { network ->
                async(Dispatchers.Default) {
                    network.getLocationNodes().forEach { it.getLocation() }
                }
            }.awaitAll()
        }
    }
}
