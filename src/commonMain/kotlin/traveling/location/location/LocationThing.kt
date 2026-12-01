package traveling.location.location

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
    val params: Map<String, String> = mapOf(),
    val transform: (Thing) -> Unit = {},
) {
    constructor(thingName: String) : this(thingName, null, null, null, NO_VECTOR, mapOf())

    override fun toString(): String {
        return "$name at $position of $location"
    }
}