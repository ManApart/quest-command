package crafting.material

import core.ai.behavior.BehaviorsBuilder
import core.properties.Properties
import core.properties.PropsBuilder

class MaterialsGroupBuilder {
    internal val children = mutableListOf<MaterialBuilder>()
    private var propsBuilder = PropsBuilder()
    private val behaviors = mutableListOf<String>()
    private var behaviorBuilders: BehaviorsBuilder<Material>? = null

    fun props(initializer: PropsBuilder.() -> Unit) {
        propsBuilder.apply(initializer)
    }

    fun props(properties: Properties) {
        propsBuilder.props(properties)
    }

    fun behavior(vararg name: String) = behaviors.addAll(name)
    fun behavior(name: List<String>) = behaviors.addAll(name)
    fun behaviors(initializer: BehaviorsBuilder<Material>.() -> Unit) {
        behaviorBuilders = BehaviorsBuilder<Material>().apply(initializer)
    }

    fun material(name: String, density: Int = 0, roughness: Int = 0, initializer: MaterialBuilder.() -> Unit = {}) {
        children.add(MaterialBuilder(name).apply {
            this.density = density
            this.roughness = roughness
            initializer()
        })
    }

    fun build(): List<Material> {
        return children.map { it.build(listOf(propsBuilder), behaviors, behaviorBuilders?.build() ?: emptyList()) }
    }
}
