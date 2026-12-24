package core.properties

import core.GameState.properties
import core.properties.GuardManager.getGuardedValue
import core.utility.*

fun values(vararg props: Pair<String, Int>) = Values(props.associate { (k, v) -> k to v.toString() }.toMutableMap())

@kotlinx.serialization.Serializable
data class Values(private val properties: MutableMap<String, String> = mutableMapOf()) {
    constructor(vararg props: Pair<String, String>) : this(props.toMap().toMutableMap())
    constructor(base: Values, params: Map<String, String> = mapOf()) : this(base.properties.apply(params).toMutableMap())

    init {
        parseProperties()
    }

    override fun toString(): String {
        return if (properties.isEmpty()) "" else {
            properties.entries.joinToString(", ") { "${it.key} ${it.value}" }
        }
    }

    override fun equals(other: Any?): Boolean {
        return other is Values && properties.toSortedMap() == other.properties.toSortedMap()
    }

    override fun hashCode(): Int {
        return properties.hashCode()
    }

    private fun parseProperties() {
        val base = properties.toMap()
        properties.clear()
        base.entries.forEach {
            properties[it.key.lowercase()] = it.value.lowercase()
        }
    }

    fun getInt(key: String, default: Int = 0): Int {
        if (properties.containsKey(key.lowercase())) {
            return try {
                Integer.parseInt(properties[key.lowercase()])
            } catch (e: NumberFormatException) {
                default
            }
        }
        return default
    }

    fun getDouble(key: String, default: Double = 0.0): Double {
        if (properties.containsKey(key.lowercase())) {
            return try {
                properties[key.lowercase()]!!.toDouble()
            } catch (e: NumberFormatException) {
                default
            }
        }
        return default
    }

    fun getBoolean(key: String, default: Boolean = false): Boolean {
        if (properties.containsKey(key.lowercase())) {
            return properties[key.lowercase()]!!.toBoolean()
        }
        return default
    }

    operator fun get(key: String) = getString(key)
    fun getString(key: String, default: String = "") = getStringOrNull(key) ?: default
    fun getStringOrNull(key: String) = properties[key.lowercase()]

    fun getList(key: String, delimiter: String = ",", default: List<String> = listOf()): List<String> {
        return properties[key.lowercase()]?.split(delimiter) ?: default
    }

    fun put(key: String, value: String) {
        val lowKey = key.lowercase()
        val guarded = getGuardedValue(lowKey, getString(lowKey), value)
        properties[lowKey] = guarded
    }

    fun put(key: String, value: Int) {
        val lowKey = key.lowercase()
        val guarded = getGuardedValue(lowKey, getString(lowKey), value.toString())
        properties[lowKey] = guarded
    }

    fun put(key: String, value: Double) {
        val lowKey = key.lowercase()
        val guarded = getGuardedValue(lowKey, getString(lowKey), value.toString())
        properties[lowKey] = guarded
    }

    fun put(key: String, value: Boolean) {
        val lowKey = key.lowercase()
        val guarded = getGuardedValue(lowKey, getString(lowKey), value.toString())
        properties[lowKey] = guarded
    }

    fun clear(key: String) {
        properties.remove(key)
    }

    fun matches(other: Values, excluding: List<String>): Boolean {
        val filtered = properties.toMutableMap()
        val otherFiltered = other.properties.toMutableMap()
        excluding.forEach {
            filtered.remove(it)
            otherFiltered.remove(it)
        }
        return filtered.matches(otherFiltered)
    }

    fun matches(other: Values): Boolean {
        return properties.matches(other.properties)
    }

    fun has(value: String): Boolean {
        return properties.containsKey(value.lowercase())
    }

    fun hasInt(value: String): Boolean {
        return has(value) && getInt(value, Int.MAX_VALUE) != Int.MAX_VALUE
    }

    fun hasAll(other: Values): Boolean {
        return properties.hasAllOf(other.properties)
    }

    fun isEmpty(): Boolean {
        return properties.isEmpty()
    }

    fun getAll(): Map<String, String> {
        return properties.toMap()
    }

    fun clear() {
        properties.clear()
    }

    fun setFrom(other: Values) {
        other.properties.forEach { properties[it.key] = it.value }
    }

    fun inc(key: String, amount: Int) {
        put(key.lowercase(), (getInt(key, 0) + amount).toString())
    }

}
