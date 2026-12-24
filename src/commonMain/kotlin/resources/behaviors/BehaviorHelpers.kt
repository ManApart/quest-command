package resources.behaviors

import core.ai.behavior.BehaviorStrings.ASH_AMOUNT
import core.ai.behavior.BehaviorStrings.CHOP_ITEMS
import core.properties.ValueStrings.FIRE_HEALTH
import core.thing.ThingBuilder

fun ThingBuilder.burnToAsh(fireHealth: Int = 1, ashAmount: Int = 1) {
    behavior("Burn to Ash")
    props {
        value(FIRE_HEALTH, fireHealth)
        value(ASH_AMOUNT, ashAmount)
        tag("Flammable")
    }
}

fun ThingBuilder.chopTree(chopHealth: Int, vararg resultItems: String = arrayOf("Logs")) {
    behavior("Chop Tree")
    props {
        value("chopHealth", chopHealth)
        value(CHOP_ITEMS, resultItems.toList())
    }
}

fun ThingBuilder.learnRecipe(recipe: String) {
    behavior("Learn Recipe")
    props { value("recipe", recipe) }
}
