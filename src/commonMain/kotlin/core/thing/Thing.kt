package core.thing

import core.GameState
import core.ai.behavior.Behavior
import core.ai.knowledge.Mind
import core.body.Body
import core.body.EquipTarget
import core.events.Event
import core.properties.ENCUMBRANCE
import core.properties.IS_CLIMBING
import core.properties.Properties
import core.properties.ValueStrings.CAPACITY
import core.properties.ValueStrings.COUNT
import core.properties.ValueStrings.SCALE
import core.properties.ValueStrings.SIZE
import core.properties.ValueStrings.WEIGHT
import core.utility.Named
import core.utility.clamp
import core.utility.max
import explore.listen.getSound
import inventory.Inventory
import status.Soul
import status.stat.AttributeStrings.PERCEPTION
import status.stat.AttributeStrings.STRENGTH
import status.stat.SkillStrings.SNEAK
import system.debug.DebugType
import traveling.location.location.Location
import traveling.location.network.LocationNode
import traveling.location.network.NOWHERE_NODE
import traveling.position.NO_VECTOR
import traveling.position.Relations
import traveling.position.Vector
import traveling.scope.MAX_LIGHT
import traveling.scope.getLightLevel
import traveling.scope.getLightSources
import kotlin.math.max
import kotlin.math.min

//TODO `==` includes things like inventory, which can break using this as a key in a map
data class Thing(
    override val name: String,
    val description: String = name,
    var location: LocationNode = NOWHERE_NODE,
    val parent: Thing? = null,
    val mind: Mind = Mind(),
    val body: Body = Body("None"),
    val equipTargets: List<EquipTarget> = listOf(),
    val inventory: Inventory = Inventory(),
    val properties: Properties = Properties(),
    val soul: Soul = Soul(),
    val behaviors: List<Behavior<*, Thing>> = listOf(),
    val params: Map<String, String> = mapOf()
) : Named {
    var position = Vector()
    var climbThing: Thing? = null

    init {
        mind.updateCreature(this)
        soul.parent = this
    }

    override fun toString() = getDisplayName()

    fun getDisplayName(relations: Relations = emptyMap()): String {
        val description = properties.values.getString("locationDescription").takeIf { it.isNotBlank() }?.let { " $it" } ?: ""
        val relation = relations[this]?.let { (r, t) -> " ${r.desc} ${t.name}" } ?: ""
        val location = if (position == NO_VECTOR) "" else " $position"
        val count = if (properties.getCount() != 1) "" + properties.getCount() + "x " else ""

        return count + name + description + relation + location
    }

    fun isPlayer() = GameState.getPlayer(this) != null

    fun getTopParent(): Thing {
        return parent?.getTopParent() ?: this
    }

    suspend fun canConsume(event: Event): Boolean {
        return !isPlayer() && behaviors.any { it.matches(event, this) }
    }

    suspend fun consume(event: Event) {
        if (!isPlayer()) {
            behaviors.filter { it.matches(event, this) }
                .forEach { it.execute(event, this) }
        }
    }

    fun hasTag(tag: String) = properties.tags.has(tag)
    fun getCapacity() = properties.values.getInt(CAPACITY, 0)
    fun getMaxWeight() = soul.getCurrent(STRENGTH) * 10

    /**
     * Return how encumbered the creature is, as a percent from 0-1
     */
    fun getEncumbrance(): Float {
        val maxWeight = getMaxWeight().toFloat()
        val physicalEncumbrance = inventory.getWeight() / maxWeight
        val soulEncumbrance = soul.parent.properties.values.getInt(ENCUMBRANCE, 0) / 100f
        return max(0f, min(1f, soulEncumbrance + physicalEncumbrance))
    }

    fun getEncumbrancePhysicalOnly(): Float {
        val maxWeight = getMaxWeight().toFloat()
        val physicalEncumbrance = inventory.getWeight() / maxWeight
        return max(0f, min(1f, physicalEncumbrance))
    }

    /**
     * Return the inverse (1-percent) how encumbered the creature is, as a percent from 0-1.
     * Useful if multiplying this by some other stat. At 0% encumbered the stat is at 100%. At 100% encumbered the stat is 0%.
     */
    fun getEncumbranceInverted(): Float {
        return 1 - getEncumbrance()
    }

    fun add(item: Thing) = inventory.add(this, item)

    fun getPlaceFor(item: Thing): Thing? {
        return if (inventory.hasRoomFor(this, item)) this else {
            inventory.getAllItems().filter { it.properties.isOpenContainer() }.firstNotNullOfOrNull { it.getPlaceFor(item) }
        }
    }

    fun attemptToAdd(item: Thing) = inventory.attemptToAdd(this, item)
    fun remove(item: Thing, count: Int = 1) = inventory.remove(item, count, body)

    fun getDamage(): Int {
        val chop = properties.values.getInt("chopDamage", 0)
        val stab = properties.values.getInt("stabDamage", 0)
        val slash = properties.values.getInt("slashDamage", 0)
        return max(chop, stab, slash)
    }

    fun isStackable(other: Thing): Boolean {
        return name == other.name && properties.matches(other.properties, COUNT)
    }

    fun getWeight(): Int {
        val weight = properties.values.getInt(WEIGHT, 1)
        return (weight * properties.getCount()) + inventory.getWeight()
    }

    fun copy(count: Int): Thing {
        val props = Properties(properties)
        props.values.put(COUNT, count)
        val body = body.copy()
        val inventory = Inventory()
        val soul = soul.copy()

        return Thing(name, description, location, parent, mind, body, equipTargets, inventory, props, soul, behaviors, params)
    }

    fun isWithinRangeOf(creature: Thing?): Boolean {
        if (creature == null
            || creature.inventory.exists(this)
            || getTopParent().location == NOWHERE_NODE
        ) {
            return true
        }

        val range = creature.getRange()
        val centerOfCreature = creature.position + Vector(z = creature.getDimensions().z / 2)
        val distance = centerOfCreature.getDistance(position)
        return getTopParent().location == creature.getTopParent().location && range >= distance
    }

    fun canReach(targetPos: Vector): Boolean {
        val range = getRange()
        val centerOfCreature = this.position + Vector(z = getDimensions().z / 2)
        val distance = centerOfCreature.getDistance(targetPos)
        return range >= distance
    }

    fun setClimbing(climbThing: Thing) {
        properties.values.put(IS_CLIMBING, true)
        this.climbThing = climbThing
    }

    fun setNotClimbing() {
        properties.values.put(IS_CLIMBING, false)
        climbThing = null
    }

    suspend fun isSafe(): Boolean {
        return location.getLocation().isSafeFor(this) && !properties.values.getBoolean(IS_CLIMBING)
    }

    fun canInteract(): Boolean {
        return !properties.values.getBoolean(IS_CLIMBING)
    }

    suspend fun currentLocation(): Location {
        return location.getLocation()
    }

    fun getSize(): Int {
        return properties.values.getInt(SIZE, getDimensions().getDistance())
    }

    /**
    We assume dimensions are centered x and y on position, with z being the bottom of the dimensions
     */
    fun getDimensions(): Vector {
        return body.getDimensions(properties.values.getDouble(SCALE, 1.0))
    }

    fun getHeight(): Int {
        return body.getHeight(properties.values.getDouble(SCALE, 1.0))
    }

    fun getTop(): Int {
        return position.z + getHeight()
    }

    fun getRange(): Int {
        return body.getRange(properties.values.getDouble(SCALE, 1.0))
    }

    fun getClarity(): Int {
        return (soul.getCurrent(PERCEPTION) + 5).clamp(0, 100)
    }

    suspend fun getStealthLevel(observer: Thing, lightSourcesIn: List<Thing>? = null): Int {
        val lightSources = lightSourcesIn ?: location.getLocation().getLightSources()
        val size = min(getSize(), 50)
        val soundLevel = getSound(observer)?.strength ?: 0
        val sneak = soul.getCurrent(SNEAK)
        val darkLevel = (MAX_LIGHT - location.getLocation().getLightLevel(this, lightSources)).clamp(0, 10)
        val adjustedDark = (darkLevel * darkLevel)
        return (sneak + adjustedDark - size - soundLevel).clamp(0, 100)
    }

    suspend fun perceives(other: Thing): Boolean {
        if (GameState.getDebugBoolean(DebugType.CLARITY) || this === other) return true
        return location == other.location && getClarity() >= other.getStealthLevel(this) || inventory.exists(other)
    }

    fun propString(key: String, default: String = "") = properties.values.getString(key, default)

}

suspend fun List<Thing>.perceivedBy(source: Thing): List<Thing> {
    if (GameState.getDebugBoolean(DebugType.CLARITY)) return this
    val clarity = source.getClarity()
    val lightSources = source.location.getLocation().getLightSources()

    return filter { other ->
        source === other || clarity >= other.getStealthLevel(source, lightSources) || source.inventory.exists(other)
    }
}

fun List<Thing>.toThingString(relations: Relations = emptyMap()): String {
    return sortedByDescending { it.getSize() }.joinToString(", ") { it.getDisplayName(relations) }
}
