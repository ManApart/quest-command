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

fun ThingBuilder.burnOut(fireHealth: Int = 1) {
    behavior("Burn Out")
    props {
        value(FIRE_HEALTH, fireHealth)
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

fun ThingBuilder.mill(toBeMilled: String, millResult: String) {
    behavior("Mill")
    props {
        value("toBeMilled", toBeMilled)
        value("millResult", millResult)
    }
}

fun ThingBuilder.slashHarvest(resultItem: String, count: Int = 1, message: String? = null) {
    behavior("Slash Harvest")
    props {
        value("harvestItem", resultItem)
        value("harvestCount", count)
        message?.let { value("harvestMessage", it) }
    }
}

fun ThingBuilder.restrictDestination(
    sourceNetwork: String,
    sourceLocation: String,
    destNetwork: String = sourceNetwork,
    destLocation: String,
    restricted: Boolean = true,
    message: String? = null,
    replacement: String? = null
) {
    behavior("Restrict Destination")
    props {
        value("connectionSourceNetwork", sourceNetwork)
        value("connectionSourceLocation", sourceLocation)
        value("connectionDestinationNetwork", destNetwork)
        value("connectionDestinationLocation", destLocation)
        value("connectionRestricted", restricted)
        message?.let { value("connectionMessage", it) }
        replacement?.let { value("connectionReplacementActivator", it) }
    }
}
