package traveling.position

import core.thing.Thing

typealias Relations = Map<Thing, RelativeTo>
typealias RelativeTo = Pair<Relative, Thing>

enum class Relative(val isRelative: (Thing, Thing) -> Boolean, val getPosition: (Thing) -> Vector) {
    ON(
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.z == b.position.z + dimensions.z
                    && a.position.withinX(b.position, dimensions)
                    && a.position.withinY(b.position, dimensions)
        },
        { t ->
            Vector()
        }),
    IN(
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.withinX(b.position, dimensions)
                    && a.position.withinY(b.position, dimensions)
                    && a.position.withinZ(b.position, dimensions)
        },
        { t ->
            Vector()
        }),
    AGAINST(
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.z == b.position.z + dimensions.z
                    && (
                    (a.position.onY(b.position, dimensions) && a.position.withinX(b.position, dimensions))
                            || (a.position.onX(b.position, dimensions) && a.position.withinY(b.position, dimensions)))
        },
        { t ->
            Vector()
        });
}

fun Thing.isOn(other: Thing) = Relative.ON.isRelative(this, other)
fun Thing.isIn(other: Thing) = Relative.IN.isRelative(this, other)
fun Thing.isAgainst(other: Thing) = Relative.AGAINST.isRelative(this, other)

fun List<Thing>.getRelativeThings(): Relations {
    val base = sortedBy { it.getSize() }
    return base.mapIndexedNotNull { i, a ->
        base.subList(i, base.size).firstNotNullOfOrNull { o ->
            Relative.entries.firstOrNull { it.isRelative(a, o) }?.let { a to Pair(it, o) }
        }
    }.toMap()
}