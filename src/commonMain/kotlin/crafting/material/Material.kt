package crafting.material

import core.ai.behavior.Behavior
import core.properties.Properties
import core.utility.Named
import crafting.material.MaterialStrings.VOID
import magic.Element

val DEFAULT_MATERIAL = Material(VOID, 0, 0, Properties()) { 0 }

//Density 0 is void, 100 is diamond
//Roughness 0 is perfectly smooth, 100 is sandpaper
//Interaction strength 0 is unaffected and 100 is radically affected

data class Material(
    override val name: String,
    val density: Int,
    val roughness: Int,
    val properties: Properties = Properties(),
    val behaviors: List<Behavior<*, *>> = listOf(),
    //Do we need this alongside behaviors?
    val getInteractionStrength: (Element) -> Int = { 0 }
) : Named
