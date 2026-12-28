package crafting.material

import core.ai.behavior.Behavior
import core.ai.behavior.BehaviorMaterialManager
import core.ai.behavior.BehaviorsBuilder
import core.properties.Properties
import core.properties.PropsBuilder
import core.thing.Thing
import magic.Element

class MaterialBuilder(val name: String) {
    var density = 0
    var roughness = 0
    var interaction: (Element) -> Int = { 0 }
    private var propsBuilder = PropsBuilder()
    private val behaviors = mutableListOf<String>()
    private var behaviorBuilders: BehaviorsBuilder<Thing>? = null

    fun props(initializer: PropsBuilder.() -> Unit) {
        propsBuilder.apply(initializer)
    }

    fun props(properties: Properties) {
        propsBuilder.props(properties)
    }

    fun tag(vararg tag: String) {
        tag.forEach {
            propsBuilder.tag(it)
        }
    }

    fun value(value: String, amount: Int) {
        propsBuilder.value(value, amount)
    }

    fun behavior(vararg name: String) = behaviors.addAll(name)
    fun behavior(name: List<String>) = behaviors.addAll(name)
    fun behaviors(initializer: BehaviorsBuilder<Thing>.() -> Unit) {
        behaviorBuilders = BehaviorsBuilder<Thing>().apply(initializer)
    }

    fun build(parentProps: List<PropsBuilder>, parentBehaviors: List<String>, parentCustomBehaviors: List<Behavior<*, Material>>): Material {
        return Material(
            name,
            density,
            roughness,
            propsBuilder.build(parentProps),
            (parentBehaviors + behaviors).map { BehaviorMaterialManager.getBehavior(it) } + parentCustomBehaviors + (behaviorBuilders?.build() ?: emptyList()),
            interaction)
    }
}
