package traveling.location.location

import core.conditional.ConditionalString
import core.conditional.ConditionalStringBuilder
import core.conditional.unBuild
import core.properties.Properties
import core.properties.PropsBuilder
import core.properties.TagStrings.SOUND_DESCRIPTION
import core.properties.TagStrings.SOUND_LEVEL
import core.thing.ThingBuilderCustomizer
import explore.listen.SOUND_LEVEL_DEFAULT
import traveling.scope.LIGHT

class LocationRecipeBuilder(val name: String) {
    private val propsBuilder = PropsBuilder()
    private var descriptionBuilder = ConditionalStringBuilder("")
    private var weatherBuilder = ConditionalStringBuilder("Still")
    private var material = "Void"
    private val slots = mutableListOf<String>()
    private val activators = mutableMapOf<String, ThingBuilderCustomizer>()
    private val creatures = mutableMapOf<String, ThingBuilderCustomizer>()
    private val items = mutableMapOf<String, ThingBuilderCustomizer>()
    private var baseNames = mutableListOf<String>()
    private var bases = mutableListOf<LocationRecipeBuilder>()


    fun buildWithBase(builders: Map<String, LocationRecipeBuilder>): LocationRecipe {
        val bases = this.bases + baseNames.map { builders[it]!! }
        return build(bases)
    }

    fun build(): LocationRecipe {
        val props = propsBuilder.build()
        val desc = descriptionBuilder.build()
        val weatherChoice = weatherBuilder.build()

        return LocationRecipe(
            name,
            desc,
            activators,
            creatures,
            items,
            weather = weatherChoice,
            material = material,
            slots = slots,
            properties = props,
        )
    }

    fun build(bases: List<LocationRecipeBuilder>): LocationRecipe {
        val props = propsBuilder.build(bases.map { it.propsBuilder })
        val desc = descriptionBuilder.build(bases.map { it.descriptionBuilder })
        val weatherChoice = weatherBuilder.build(bases.map { it.weatherBuilder })
        val materialChoice = (listOf(material) + bases.map { it.material }.reversed()).firstOrNull { it != "Void" } ?: "Void"

        val allActivators = mutableMapOf<String, ThingBuilderCustomizer>()
        (bases.flatMap { it.activators.entries } + activators.entries).forEach { allActivators[it.key] = it.value }

        val allCreatures = mutableMapOf<String, ThingBuilderCustomizer>()
        (bases.flatMap { it.creatures.entries } + creatures.entries).forEach { allCreatures[it.key] = it.value }

        val allItems = mutableMapOf<String, ThingBuilderCustomizer>()
        (bases.flatMap { it.items.entries } + items.entries).forEach { allItems[it.key] = it.value }

        return LocationRecipe(
            name,
            desc,
            allActivators,
            allCreatures,
            allItems,
            weather = weatherChoice,
            material = materialChoice,
            slots = slots,
            properties = props,
        )
    }

    /**
     * Note that each time this function is used, the latter extends object will win any extension conflicts.
     * extends(tree) - fire health 2
     * extends(burnable) - fire health 1
     * The end thing will have fire health 1
     */
    fun extends(other: String) = baseNames.add(other)
    fun extends(other: LocationRecipeBuilder) = bases.add(other)

    fun props(initializer: PropsBuilder.() -> Unit) {
        propsBuilder.apply(initializer)
    }

    fun props(properties: Properties) {
        propsBuilder.props(properties)
    }

    fun slot(vararg slot: String) = this.slots.addAll(slot.toList())

    fun description(description: String) {
        descriptionBuilder.option(description)
    }

    fun description(initializer: ConditionalStringBuilder.() -> Unit) {
        descriptionBuilder.apply(initializer)
    }

    fun description(description: ConditionalString) {
        descriptionBuilder = description.unBuild()
    }

    fun activator(name: String, x: Int = 0, y: Int = 0, z: Int = 0) = activator(name) { position(x, y, z) }
    fun activator(name: String, custom: ThingBuilderCustomizer = {}) {
        activators[name] = custom
    }

    fun creature(name: String, x: Int = 0, y: Int = 0, z: Int = 0) = creature(name) { position(x, y, z) }
    fun creature(name: String, custom: ThingBuilderCustomizer = {}) {
        creatures[name] = custom
    }

    fun item(name: String, x: Int = 0, y: Int = 0, z: Int = 0) = item(name) { position(x, y, z) }
    fun item(name: String, custom: ThingBuilderCustomizer = {}) {
        items[name] = custom
    }

    fun material(material: String) {
        this.material = material
    }

    fun weather(weather: String) {
        weatherBuilder.option(weather)
    }

    fun weather(initializer: ConditionalStringBuilder.() -> Unit) {
        weatherBuilder.apply(initializer)
    }

    fun weather(weather: ConditionalString) {
        weatherBuilder = weather.unBuild()
    }

    fun lightLevel(level: Int) {
        this.propsBuilder.value(LIGHT, level)
    }

    fun sound(description: String) {
        sound(SOUND_LEVEL_DEFAULT, description)
    }

    fun sound(level: Int, description: String) {
        propsBuilder.value(SOUND_DESCRIPTION, description)
        propsBuilder.value(SOUND_LEVEL, level)
    }

}

fun locationRecipe(name: String, initializer: LocationRecipeBuilder.() -> Unit): LocationRecipeBuilder {
    return LocationRecipeBuilder(name).apply(initializer)
}

fun LocationRecipe.unBuild(): LocationRecipeBuilder {
    return locationRecipe(name) {
        description(description.options.first().option)
        activators.forEach { (name, custom) -> activator(name, custom) }
        creatures.forEach { (name, custom) -> creature(name, custom) }
        items.forEach { (name, custom) -> item(name, custom) }
        weather(weather.options.first().option)
        material(material)
        props(properties)
        slots.forEach { slot(it) }
    }
}
