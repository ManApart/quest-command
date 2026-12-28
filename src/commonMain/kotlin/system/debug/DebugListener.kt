package system.debug

import core.GameState
import core.events.EventListener
import core.history.displayToMe
import status.stat.StatKind
import traveling.location.weather.WeatherManager

class DebugListListener : EventListener<DebugListEvent>() {
    override suspend fun complete(event: DebugListEvent) {
        event.subject.displayToMe("Gamestate properties are: " + GameState.properties.toString())
    }
}

class DebugOptionListener : EventListener<DebugOptionsEvent>() {
    override suspend fun complete(event: DebugOptionsEvent) {
        event.subject.displayToMe("Debug options are: \n\t" + DebugType.entries.joinToString("\n\t") { "${it.commandName}: (${it.description})" })
    }
}

class DebugToggleListener : EventListener<DebugToggleEvent>() {
    override suspend fun complete(event: DebugToggleEvent) {
        event.debugTypes.forEach { debugType ->
            GameState.putDebug(debugType, event.toggledOn)
            event.subject.displayToMe("Set ${debugType.description} to ${GameState.getDebugBoolean(debugType)}")
        }
    }
}

class DebugStatListener : EventListener<DebugStatEvent>() {
    override suspend fun complete(event: DebugStatEvent) {
        if (event.statKind == StatKind.LEVELED) {
            event.subject.soul.setStat(event.statName, event.level)
            val newStat = event.subject.soul.getStatOrNull(event.statName)
            event.subject.displayToMe("Set ${event.subject.name}'s ${event.statName} to ${newStat?.current} / ${newStat?.max}")
        } else {
            event.subject.properties.values.put(event.statName, event.level)
            event.subject.displayToMe("Set ${event.subject.name}'s ${event.statName} to ${event.subject.properties.values.getInt(event.statName)}")
        }
    }
}

class DebugTagListener : EventListener<DebugTagEvent>() {
    override suspend fun complete(event: DebugTagEvent) {
        if (event.isAddingTag) {
            event.subject.properties.tags.add(event.tag)
        } else {
            event.subject.properties.tags.remove(event.tag)
        }
        event.subject.displayToMe("${event.subject}'s tags are now ${event.subject.properties.tags}")
    }
}

class DebugWeatherListener : EventListener<DebugWeatherEvent>() {
    override suspend fun complete(event: DebugWeatherEvent) {
        if (WeatherManager.weatherExists(event.weather)) {
            val weather = WeatherManager.getWeather(event.weather)
            event.subject.currentLocation().updateWeather(weather)
            event.subject.displayToMe("Updated weather to ${weather.name}.")
        } else {
            event.subject.displayToMe("Could not find weather ${event.weather}.")
        }

    }
}
