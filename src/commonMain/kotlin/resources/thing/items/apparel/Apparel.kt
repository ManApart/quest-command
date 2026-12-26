package resources.thing.items.apparel

import core.body.BodyPartStrings.CHEST
import core.body.BodyPartStrings.WAIST
import core.body.EquipLayerStrings.BELT
import core.body.EquipLayerStrings.CLOTHING
import core.properties.DEFENSE
import core.properties.TagStrings.CONTAINER
import core.properties.TagStrings.OPEN
import core.properties.ValueStrings.CAPACITY
import core.properties.ValueStrings.WEIGHT
import core.thing.item.ItemResource
import core.thing.things
import crafting.material.MaterialStrings.CLOTH
import crafting.material.MaterialStrings.LEATHER
import resources.behaviors.burnToAsh

class Apparel : ItemResource {

    override suspend fun values() = things {
        thing("Brown Pants") {
            body { mat(CLOTH) }
            description("These pants used to be white.")
            props {
                value(WEIGHT, 1)
                value(DEFENSE, 1)
            }
            equipPants()
            burnToAsh()
        }

        thing("Old Shirt") {
            body { mat(CLOTH) }
            description("A faint scent of soil oozes from the worn cloth.")
            props {
                value(WEIGHT, 1)
                value(DEFENSE, 1)
            }
            equipTo(CLOTHING, CHEST)
            burnToAsh()
        }

        thing("Small Pouch") {
            body { mat(LEATHER) }
            description("A pouch for storing small items.")
            props {
                tag(OPEN, CONTAINER)
                value(WEIGHT, 1)
                value(DEFENSE, 1)
                value(CAPACITY, 3)
            }
            body("Sack")
            equipTo(BELT, WAIST)
        }
    }
}
