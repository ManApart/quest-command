package resources.traveling.location.location

import traveling.location.location.learnBedLocation
import traveling.location.location.learnWorkLocation
import traveling.location.network.NetworkStrings.KANBARA
import traveling.location.network.NetworkStrings.KANBARA_COUNTRYSIDE
import traveling.location.network.NetworkResource
import traveling.location.network.networks

class KanbaraCountryside : NetworkResource {
    override val values = networks {
        network(KANBARA_COUNTRYSIDE) {
            locationNode("Kanbara Road") {
                connection {
                    x(-10)
                    connectsTo("Kanbara Gate", KANBARA)
                }
                connection("Northern Woods", y = 10)
                connection("Southern Woods", y = -10)
                connection("Kentle", x = 1000, y = 800)
                connection("Clovenwood", x = 2000, y = 1600)
                connection("Cadeya", x = 3000, y = 2500)
            }
            locationNode("Northern Woods"){
                location("Small Trees")
            }
            locationNode("Kentle") {
                connection("Farmer's Hut", y = -500)
                connection("Windmill", x = 250, y = -400)
                connection("Smith's Hut", x = -500)
            }

            locationNode("Farmer's Hut") {
                location("Farmer's Hut") {
                    creature("Farmer") {
                        learnBedLocation("Simple Bed", "Farmer's Hut Interior", "Kanbara Countryside")
                        learnWorkLocation("An Open Field", KANBARA_COUNTRYSIDE)
                    }
                }
            }
            locationNode("Farmer's Hut Interior") {
                connection("Farmer's Hut", y = 500)
            }

            locationNode("An Open Field") {
                location("Field")
                connection("Apple Tree", y = 100)
                connection("Barren Patch", y = -100)
                connection("Training Circle", x = 100)
                connection("Farmer's Hut", x = -100)
                connection("Windmill", x = 150, y = 100)
            }

            locationNode("Windmill") {
                connection("Stairs") {
                    thing("Stairs")
                    climbing()
                    z(20)
                    restricted()
                    connectsTo("Windmill - Second Floor", KANBARA_COUNTRYSIDE)
                }
            }

            locationNode("Windmill - Second Floor") {
                connection("Stairs") {
                    thing("Stairs")
                    climbing()
                    z(20)
                    restricted()
                    connectsTo("Windmill - Third Floor", KANBARA_COUNTRYSIDE)
                }
            }

            locationNode("Apple Tree") {
                connection {
                    thing("Apple Tree")
                    climbing()
                    z(15)
                    restricted()
                    connectsTo("Apple Tree Branches", KANBARA_COUNTRYSIDE)
                }
                connection("Cave Entrance", x = -100)
            }

            locationNode("Apple Tree Branches")

            locationNode("Barren Patch")

            locationNode("Cave Entrance") {
                connection("Cave Mouth")
            }
            locationNode("Cave Mouth") {
                connection("Wall Crack") {
                    thing("Wall Crack")
                    restricted()
                    hidden()
                    connectsTo("Cave Tunnel", KANBARA_COUNTRYSIDE)
                }
            }
            locationNode("Cave Tunnel")

            locationNode("Dwarven Tear River East") {
                connection {
                    x(10)
                    y(-10)
                    connectsTo("Kanbara City", KANBARA)
                }
            }
            locationNode("Dwarven Tear River West") {
                connection {
                    x(-10)
                    y(10)
                    connectsTo("Kanbara City", KANBARA)
                }
                connection("Dwarven Tear River East", x = -10)
                connection("Dwarven Tear River North Fork", x = 100, y = -200)
                connection("Dwarven Tear River South Fork", x = 100, y = -200)
            }
            locationNode("Dwarven Tear River North Fork") {
                connection("Eldar Island", y = -100)
            }
            locationNode("Dwarven Tear River South Fork") {
                connection("Eldar Island", y = 100)
            }
            locationNode("Eldar Island")
            locationNode("Dwarven Tear River Mouth") {
                connection("Dwarven Tear River North Fork", x = -100, y = 100)
                connection("Dwarven Tear River South Fork", x = -100, y = 100)
            }
        }
    }
}
