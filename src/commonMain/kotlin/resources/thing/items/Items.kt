package resources.thing.items

import core.properties.TagStrings.SMALL
import core.thing.item.ItemResource
import core.thing.things
import crafting.material.MaterialStrings.BRONZE
import crafting.material.MaterialStrings.CLOTH
import crafting.material.MaterialStrings.DIRT
import crafting.material.MaterialStrings.IRON
import crafting.material.MaterialStrings.LEATHER
import crafting.material.MaterialStrings.WOOD
import resources.behaviors.burnToAsh
import resources.behaviors.learnRecipe
import traveling.scope.LIT_LIGHT

class Items : ItemResource {

    override suspend fun values() = things {

        thing("Tinder Box") {
            body { mat(CLOTH) }
            description("This can light flammable things on fire.")
            props {
                value("weight", 1)
                tag("Fire Starter")
            }
        }
        thing("Logs") {
            body { mat(WOOD) }
            description("A pile of logs.")
            burnToAsh(1)
            props {
                value("weight", 1)
            }
        }

        thing("Ash") {
            body { mat(DIRT) }
            description("The result of a fire's unconstrained hunger.")
        }

        thing("Pie Tin") {
            body { mat(IRON) }
            description("The tin ring is slightly bronzed from repeated trips through fire.")
            props {
                value("weight", 1)
            }
        }

        thing("Bucket") {
            body { mat(WOOD) }
            description("Any empty bucket that can be filled with liquids. Avoid kicking it.")
            props {
                value("weight", 1)
            }
        }

        thing("Bucket of Water") {
            body { mat(WOOD) }
            description("Looks clean enough.")
            props {
                value("weight", 2)
            }
        }

        thing("Pot") {
            body {
                mat(DIRT)
            }
            description("An empty pot that can be filled with fine grained solids.")
            props {
                value("weight", 1)
            }
        }

        thing("Apple Pie Recipe") {
            body {
                mat(CLOTH)
            }
            description("It's a recipe to make Apple Pie")
            props {
                value("weight", 0)
            }
            learnRecipe("Apple Pie")
        }

        thing("Lantern") {
            body {
                mat(IRON)
            }
            description("The metal cage is battered, and the glass seems to seep down towards the base.")
            props {
                value("fireHealth", 2)
                value(LIT_LIGHT, 7)
                tag("Metal", "Flammable", "Light", SMALL)
            }
            behavior("Burn Out", "fireHealth" to 5)
        }

        thing("Leather") {
            body {
                mat(LEATHER)
            }
            description("It's odd to think this was once something's skin.")
            props {
                tag(SMALL)
            }
        }

        thing("Bronze Ingot") {
            body {
                mat(BRONZE)
            }
            description("A bar of pure metal, ready to be worked into something more.")
            props {
                tag("Ingot", SMALL)
            }
        }

        thing("Iron Ingot") {
            body {
                mat(IRON)
            }
            description("A bar of pure metal, ready to be worked into something more.")
            props {
                tag("Ingot", SMALL)
            }
        }

        thing("Gem") {
            body {
                mat("Emerald")
            }
            description("A shining gemstone.")
            props {
                tag("Gem", SMALL)
            }
        }

    }

}
