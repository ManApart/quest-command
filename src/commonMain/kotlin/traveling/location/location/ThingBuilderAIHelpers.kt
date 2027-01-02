package traveling.location.location

import core.ai.knowledge.Subject
import core.thing.ThingBuilder

fun ThingBuilder.learnBedLocation(bedName: String, location: String, network: String) {
    addPostBuildTransform { thing, _ -> thing.mind.learn(Subject(bedName, location, network), "MyBed") }
}

fun ThingBuilder.learnWorkLocation(location: String, network: String) {
    addPostBuildTransform { thing, _ ->
        thing.mind.learn(Subject(null, location, network), "MyWorkplace")
    }
}
