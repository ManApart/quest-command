package traveling.location.location

import core.conditional.ConditionalString
import core.properties.Properties
import core.thing.ThingBuilder
import core.thing.ThingBuilderCustomizer
import core.utility.Named
import crafting.material.Material

const val HEAT = "Heat"

//TODO - combine items and equipped items
//only do equip check if slots exist
data class LocationRecipe(
    override val name: String,
    val description: ConditionalString = ConditionalString(""),
    val activators: Map<String, ThingBuilderCustomizer> = mapOf(),
    val creatures: Map<String, ThingBuilderCustomizer> = mapOf(),
    val items: Map<String, ThingBuilderCustomizer> = mapOf(),
    val weatherChangeFrequency: Int = 5,
    val weather: ConditionalString = ConditionalString("Still"),
    val material: String = "Void",
    val properties: Properties = Properties(),
    val slots: List<String> = listOf()
) : Named {
    constructor(base: LocationRecipe) : this(
            base.name,
            base.description,
            base.activators.toMap(),
            base.creatures.toMap(),
            base.items.toMap(),
            base.weatherChangeFrequency,
            base.weather,
            base.material,
            Properties(base.properties),
            base.slots
    )

    override fun toString(): String {
        return name
    }

    fun getWeatherName() : String {
        return weather.getOption()
    }

    fun getDescription(): String {
        return description.getOption()
    }

}
