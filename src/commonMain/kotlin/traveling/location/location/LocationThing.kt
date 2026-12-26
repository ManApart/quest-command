package traveling.location.location

import core.properties.Properties
import core.thing.Thing
import traveling.position.NO_VECTOR
import traveling.position.Relative
import traveling.position.Vector

class LocationThing(
    val name: String,
    val location: String? = null,
    val relativeReference: String? = null,
    val relative: Relative? = null,
    val position: Vector = NO_VECTOR,
    val properties: Properties = Properties(),
    val transform: (Thing) -> Unit = {},
) {

    override fun toString(): String {
        return "$name at $position of $location"
    }
}
