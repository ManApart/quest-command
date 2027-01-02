package resources.traveling.location.location

import core.GameState
import core.utility.RandomManager
import crafting.material.MaterialStrings.DIRT
import crafting.material.MaterialStrings.GRAVEL
import crafting.material.MaterialStrings.PLANT
import crafting.material.MaterialStrings.STONE
import crafting.material.MaterialStrings.WOOD
import traveling.location.location.LocationResource
import traveling.location.location.againstNorth
import traveling.location.location.locationDesc
import traveling.location.location.locations
import traveling.location.location.on
import traveling.location.location.within

class CommonLocations : LocationResource {
    override val values = locations {
        location("World") {
            material(DIRT)
        }

        location("Inside") {
            material(DIRT)
            props { tag("Inside") }
            weather {
                option("Distant Rain") { RandomManager.isSuccess(40) }
                option("Distant Storm") { RandomManager.isSuccess(10) }
                option("Calm")
            }
        }

        location("Inside Building") {
            extends("Inside")
            material(WOOD)
            activator("Wall Scone", x = 10)
            activator("Wall Scone", x = -10)
            lightLevel(2)
        }

        location("Outside") {
            material(DIRT)
            props { tag("Outside") }
            weather {
                option("Windy") { RandomManager.isSuccess(20) }
                option("Strong Wind") { RandomManager.isSuccess(10) }
                option("Gale") { RandomManager.isSuccess(5) }
                option("Light Fog") { RandomManager.isSuccess(20) }
                option("Fog") { RandomManager.isSuccess(5) }
                option("Rain") { RandomManager.isSuccess(20) }
                option("Heavy Rain") { RandomManager.isSuccess(30) }
                option("Thunderstorm") { RandomManager.isSuccess(5) }
                option("Soft Wind")
            }
            lightLevel(8)
        }

        location("City Wall") {
            extends("Outside")
            material(GRAVEL)
            activator("City Wall")
            props {
                tag("City")
            }
        }

        location("Farmer's Hut") {
            extends("Outside")
            description("The hut is small, but it's hewn logs are worn by the passage of time and polished by the passing of many caring hands.")
            activator("Well")
            item("Bucket")
            props {
                tag("City")
            }
        }

        location("Farmer's Hut Interior") {
            extends("Inside Building")
            description("The thatched roof hangs close to the ground; the single room is empty but for a small cooking range.")
            activator("Range") {
                locationDesc("by the door")
                position(y = 10)
            }
            activator("Simple Bed") {
                locationDesc("on the wall furthest from the door")
                position(y = -10)
            }
            item("Tinder Box") {
                on("Range", 1)
            }
            item("Pie Tin") {
                on("Range", -1)
            }
            item("Apple Pie Recipe") {
                on("Range", y = -1)
            }
            props {
                tag("Home")
            }
        }

        location("Smith's Hut") {
            extends("Outside")
            description("The open air hut smells of warm earth, ash, and iron. The posts and roof are blackened and dry.")
            item("Tinder Box") {
                againstNorth("Forge")
            }
            activator("Forge", x = -5)
            activator("Smithing Supply Chest", y = 5)
            props {
                tag("City")
            }
        }

        location("Field") {
            extends("Outside")
            material(PLANT)
            description {
                option("The red sun fills the waving grasses, making them glow. They sway like licks of flame.") {
                    GameState.timeManager.getHour() in 20..30 || GameState.timeManager.getHour() in 70..80
                }
                option("You feel the waist high grasses brush against you. You can hear their rustle expand into the distance.") {
                    GameState.timeManager.isNight()
                }
                option("The waist high grasses stretch into the distance. They don't obscure your view, but as they drift in the wind they give you the sensation of floating on a calm sea.")
            }
            activator("Wheat Field", x = 10)
            sound(1, "the occasional chirping of a bird")
        }

        location("Apple Tree") {
            extends("Outside")
            material(PLANT)
            description("The tree's leaves rustle in the wind, dusting it with the smell of apples.")
            sound(1, "the soft rustle of many leaves")
            activator("Apple Tree")
            item("Apple") {
//                locationDesc("high in the branches")
                within("Apple Tree", z = 3)
            }
            item("Apple") {
                againstNorth("Apple Tree")
            }
            item("Dulled Hatchet") {
//                locationDesc("leaning against the bark")
                againstNorth("Apple Tree")
            }
        }

        location("Apple Tree Branches") {
            extends("Outside")
            material("Wood")
            description("The crisp smell of apples permeates the air.")
            activator("Apple Tree Branches")
            item("Apple")
            item("Apple")
            item("Apple")
        }

        location("Small Trees") {
            extends("Outside")
            material(PLANT)
            description("There are a number of immature trees here.")
            activator("Tree")
        }

        location("Barren Patch") {
            extends("Outside")
            description("The surrounding grasses are yellow and thin. Towards the center the ground is nothing more than packed dirt.")
            creature("Rat")
        }

        location("Training Circle") {
            extends("Outside")
            description("The small sandy field is soft in its center; the pooled sand is churned from its often use. The edges of the circle are worn and nearly hard as rock.")
            creature("Magical Dummy")
        }

        location("Windmill") {
            extends("Inside Building")
            material(STONE)
            description("Large hewed stone encircle encircle a patchwork floor. It smells of wheat and yeast.")
            activator("Grain Bin")
            activator("Stairs")
            item("Pot")
        }

        location("Windmill - Second Floor") {
            description("The light is made golden by dust. The air is heavy.")
            extends("Inside Building")
            activator("Stairs")
        }

        location("Windmill - Third Floor") {
            description("A small set of windows gives a view of the outside. The stone was long ago plastered over and is now yellow brown.")
            extends("Inside Building")
            activator("Grain Chute") {
                props {
                    value("millDestNetwork", "Kanbara Countryside")
                    value("millDestLocation", "Windmill")
                }
            }
        }

        location("Cave Entrance") {
            extends("Outside")
            description("The large wall of rock and moss is rended by shadow.")
            item("Lantern")
        }

        location("Cave Mouth") {
            extends("Inside")
            material(STONE)
            description("The air is humid and heavy, interrupted by gasps of cooler wind from outside.")
            activator("Wall Crack")
        }

        location("Cave Tunnel") {
            extends("Inside")
            material(STONE)
            description("The damp, cool stone runs along either side of the tunnel.")
        }
    }
}
