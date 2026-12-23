package resources.thing.items

import core.ai.behavior.BehaviorStrings.EAT_ITEM
import core.properties.ParameterStrings
import core.properties.ValueStrings.HEAL_AMOUNT
import core.properties.ValueStrings.WEIGHT
import core.thing.item.ItemResource
import core.thing.things
import crafting.material.MaterialStrings.FLESH
import crafting.material.MaterialStrings.FOOD
import resources.thing.burnable

class Food : ItemResource {

    override suspend fun values() = things {
        thing("Apple") {
            body { mat(FOOD) }
            description("It glistens and smells of spring blossoms.")
            props {
                value(HEAL_AMOUNT, 1)
                value(WEIGHT, 1)
                tag("Raw", FOOD, "Fruit", "Slicable")
            }
        }

        thing("Apple Pie") {
            body { mat(FOOD) }
            description("Its golden brown crust smells delicious.")
            props {
                value(HEAL_AMOUNT, 10)
                value(WEIGHT, 1)
                value(EAT_ITEM, "Pie Tin")
                tag(FOOD)
            }
            behavior("Add on Eat")
        }

        thing("Wheat Bundle") {
            body { mat(FOOD) }
            description("It's stems lightly scratch your hands.")
            extends(burnable.get())
            param(ParameterStrings.FIRE_HEALTH, 1)
            param(ParameterStrings.ITEM_NAME, "Wheat Bundle")
            props {
                value(HEAL_AMOUNT, 1)
                value(WEIGHT, 1)
                tag("Raw", FOOD, "Fruit", "Slicable")
            }
        }

        thing("Wheat Flour") {
            body { mat(FOOD) }
            description("The finely ground wheat looks almost like silver sand.")
            props {
                value(WEIGHT, 1)
                tag("Grounded")
            }
        }

        thing("Dough") {
            body { mat(FOOD) }
            description("It may not be of much value alone, but it forms the base of many a great meal.")
            props {
                value(WEIGHT, 1)
            }
        }

        thing("Poor Quality Meat") {
            body { mat(FLESH) }
            description("It's pale and oily.")
            props {
                value(WEIGHT, 1)
                tag("Raw", "Meat", "Slicable")
            }

        }


    }

}
