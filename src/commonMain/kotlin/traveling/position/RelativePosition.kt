package traveling.position

import core.thing.Thing

typealias Relations = Map<Thing, RelativeTo>
typealias RelativeTo = Pair<Relative, Thing>

enum class Relative(val desc: String, val isRelative: (Thing, Thing) -> Boolean, val getPosition: (Thing) -> Vector) {
    ON(
        "on",
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.z == b.position.z + dimensions.z
                    && a.position.withinX(b.position, dimensions)
                    && a.position.withinY(b.position, dimensions)
        },
        { t ->
            val dimensions = t.getDimensions()
            with(t.position) {
                Vector(x, y, z + dimensions.z)
            }
        }),
    IN(
        "in",
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.withinX(b.position, dimensions)
                    && a.position.withinY(b.position, dimensions)
                    && a.position.withinZ(b.position, dimensions)
        },
        { t ->
            val dimensions = t.getDimensions()
            with(t.position) {
                Vector(x, y, z + dimensions.z / 2)
            }
        }),
    NORTH_SIDE(
        "at the north side of",
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.z == b.position.z
                    && a.position.y == b.position.y + dimensions.y / 2
                    && a.position.withinX(b.position, dimensions)
        },
        { t ->
            val dimensions = t.getDimensions()
            with(t.position) {
                Vector(x, y + dimensions.y / 2, z)
            }
        }),
    SOUTH_SIDE(
        "at the south side of",
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.z == b.position.z
                    && a.position.y == b.position.y - dimensions.y / 2
                    && a.position.withinX(b.position, dimensions)
        },
        { t ->
            val dimensions = t.getDimensions()
            with(t.position) {
                Vector(x, y - dimensions.y / 2, z)
            }
        }),
    EAST_SIDE(
        "at the east side of",
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.z == b.position.z
                    && a.position.x == b.position.x + dimensions.x / 2
                    && a.position.withinY(b.position, dimensions)
        },
        { t ->
            val dimensions = t.getDimensions()
            with(t.position) {
                Vector(x + dimensions.x / 2, y, z)
            }
        }),
    WEST_SIDE(
        "at the west side of",
        { a, b ->
            val dimensions = b.getDimensions()
            a.position.z == b.position.z
                    && a.position.x == b.position.x - dimensions.x / 2
                    && a.position.withinY(b.position, dimensions)
        },
        { t ->
            val dimensions = t.getDimensions()
            with(t.position) {
                Vector(x - dimensions.x / 2, y, z)
            }
        }),
    ;

    val delims = listOf(name.lowercase(), name.lowercase().replace("_", " ")).map { " $it " }

    fun splitLine(line: String) = line.split(*delims.toTypedArray())
}

fun Thing.isOn(other: Thing) = Relative.ON.isRelative(this, other)
fun Thing.isIn(other: Thing) = Relative.IN.isRelative(this, other)
fun Thing.isAgainstNorth(other: Thing) = Relative.NORTH_SIDE.isRelative(this, other)
fun Thing.isAgainstSouth(other: Thing) = Relative.SOUTH_SIDE.isRelative(this, other)
fun Thing.isAgainstEast(other: Thing) = Relative.EAST_SIDE.isRelative(this, other)
fun Thing.isAgainstWest(other: Thing) = Relative.WEST_SIDE.isRelative(this, other)

fun List<Thing>.getRelativeThings(): Relations {
    val base = sortedBy { it.getSize() }
    return base.mapIndexedNotNull { i, a ->
        base.subList(i + 1, base.size).filter { it.getSize() > 0 }.firstNotNullOfOrNull { o ->
            Relative.entries.firstOrNull { it.isRelative(a, o) }?.let { a to Pair(it, o) }
        }
    }.toMap()
}

fun String.splitByRelative(): List<String> {
    val delims = Relative.entries.flatMap { it.delims.toList() }
    return split(*delims.toTypedArray())
}

fun String.getOperator(): Relative? {
    return Relative.entries.firstOrNull { r -> r.delims.any { contains(it) } }
}