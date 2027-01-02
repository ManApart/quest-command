package traveling.location.location

import core.thing.ThingBuilder
import traveling.position.NO_VECTOR
import traveling.position.Relative
import traveling.position.Vector

fun ThingBuilder.locationDesc(location: String) {
    props { value("locationDescription", location) }
}

fun ThingBuilder.on(reference: String, x: Int = 0, y: Int = 0) = on(reference, Vector(x, y, 0))
fun ThingBuilder.on(reference: String, offset: Vector = NO_VECTOR) = relativeTo(Relative.ON, reference, offset)

fun ThingBuilder.within(reference: String, x: Int = 0, y: Int = 0, z: Int = 0) = within(reference, Vector(x, y, z))
fun ThingBuilder.within(reference: String, offset: Vector = NO_VECTOR) = relativeTo(Relative.IN, reference, offset)

fun ThingBuilder.againstNorth(reference: String, westOffset: Int) = againstNorth(reference, Vector(x = westOffset))
fun ThingBuilder.againstNorth(reference: String, offset: Vector = NO_VECTOR) {
    relativeTo(Relative.NORTH_SIDE, reference, offset)
}

fun ThingBuilder.againstSouth(reference: String, westOffset: Int) = againstSouth(reference, Vector(x = westOffset))
fun ThingBuilder.againstSouth(reference: String, offset: Vector = NO_VECTOR) {
    relativeTo(Relative.SOUTH_SIDE, reference, offset)
}

fun ThingBuilder.againstEast(reference: String, northOffset: Int) = againstEast(reference, Vector(y = northOffset))
fun ThingBuilder.againstEast(reference: String, offset: Vector = NO_VECTOR) {
    relativeTo(Relative.EAST_SIDE, reference, offset)
}

fun ThingBuilder.againstWest(reference: String, northOffset: Int) = againstWest(reference, Vector(y = northOffset))
fun ThingBuilder.againstWest(reference: String, offset: Vector = NO_VECTOR) {
    relativeTo(Relative.WEST_SIDE, reference, offset)
}

fun ThingBuilder.relativeTo(r: Relative, reference: String, offset: Vector = NO_VECTOR) {
    addPostBuildTransform { t, l ->
        val target = l.getThings().getOrNull(reference) ?: throw IllegalStateException("$name references (${r.name}) missing thing $reference")
        if (target.getSize() < t.getSize()) throw IllegalStateException("$name must be smaller than ${target.name} that it references")
        t.position += offset + r.getPosition(target)
    }
}
