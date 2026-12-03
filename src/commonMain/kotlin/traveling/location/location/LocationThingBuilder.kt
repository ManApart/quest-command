package traveling.location.location

import core.ai.knowledge.Subject
import core.thing.Thing
import core.utility.ParamBuilder
import core.utility.ParamBuilderI
import traveling.position.*

class LocationThingBuilder(
    private val name: String
) : VectorParent by VectorParentI(), ParamBuilder by ParamBuilderI() {
    private var location: String? = null
    var relativeReference: String? = null
    var relative: Relative? = null
    var relativePosition: Vector? = null
    private var transformations = mutableListOf<(Thing) -> Unit>()

    fun build(): LocationThing {
        val params = paramsBuilder.build()
        return LocationThing(name, location, relativeReference, relative, relativePosition ?: vector, params) { thing -> transformations.forEach { it(thing) } }
    }

    fun location(location: String) {
        this.location = location
    }

    fun on(reference: String, x: Int = 0, y: Int = 0) = on(reference, Vector(x, y, 0))
    fun on(reference: String, offset: Vector = NO_VECTOR) = relativeTo(Relative.ON, reference, offset)

    fun within(reference: String, x: Int = 0, y: Int = 0, z: Int = 0) = within(reference, Vector(x, y, z))
    fun within(reference: String, offset: Vector = NO_VECTOR) = relativeTo(Relative.IN, reference, offset)

    fun againstNorth(reference: String, westOffset: Int) = againstNorth(reference, Vector(x = westOffset))
    fun againstNorth(reference: String, offset: Vector = NO_VECTOR) {
        relativeTo(Relative.NORTH_SIDE, reference, offset)
    }

    fun againstSouth(reference: String, westOffset: Int) = againstSouth(reference, Vector(x = westOffset))
    fun againstSouth(reference: String, offset: Vector = NO_VECTOR) {
        relativeTo(Relative.SOUTH_SIDE, reference, offset)
    }

    fun againstEast(reference: String, northOffset: Int) = againstEast(reference, Vector(y = northOffset))
    fun againstEast(reference: String, offset: Vector = NO_VECTOR) {
        relativeTo(Relative.EAST_SIDE, reference, offset)
    }

    fun againstWest(reference: String, northOffset: Int) = againstWest(reference, Vector(y = northOffset))
    fun againstWest(reference: String, offset: Vector = NO_VECTOR) {
        relativeTo(Relative.WEST_SIDE, reference, offset)
    }

    fun relativeTo(r: Relative, reference: String, offset: Vector) {
        relative = r
        relativePosition = offset
        relativeReference = reference
    }

    fun transform(transformation: (Thing) -> Unit) {
        transformations.add(transformation)
    }

    fun learnBedLocation(bedName: String, location: String, network: String) {
        transformations.add { it.mind.learn(Subject(bedName, location, network), "MyBed") }
    }

    fun learnWorkLocation(location: String, network: String) {
        transformations.add { it.mind.learn(Subject(null, location, network), "MyWorkplace") }
    }

    fun param(values: Map<String, Any>) = this.paramsBuilder.entry(values.toList())

}

fun locThing(name: String, initializer: LocationThingBuilder.() -> Unit): LocationThingBuilder {
    return LocationThingBuilder(name).apply(initializer)
}

fun List<LocationThingBuilder>.build(): List<LocationThing> {
    return map { it.build() }
}

fun LocationThing.unBuild(): LocationThingBuilder {
    return locThing(name) {
        location?.let { location(it) }
        if (relative != null && relativeReference != null) {
            relativeTo(relative!!, relativeReference!!, vector)
        } else {
            vector(vector)
        }
        param(params)
        transform(transform)
    }
}

fun Thing.adjust(base: LocationThing, things: Map<String, Thing>) {
    if (!base.location.isNullOrBlank()) {
        properties.values.put("locationDescription", base.location)
    }
    position = base.position

    if (base.relativeReference != null && base.relative != null) {
        val target = things[base.relativeReference] ?: throw IllegalStateException("${base.name} references (${base.relative.name}) missing thing ${base.relativeReference}")
//        if (getSize() >= target.getSize()) throw IllegalStateException("$name must be smaller than ${target.name} that it references")

        position += base.relative.getPosition(target)
    }
}