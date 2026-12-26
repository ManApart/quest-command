package system.debug

import core.GameState
import core.events.EventListener
import core.history.displayToMe
import status.stat.StatKind
import traveling.location.weather.WeatherManager

class DebugListListener : EventListener<DebugListEvent>() {
    override suspend fun complete(event: DebugListEvent) {
        event.source.displayToMe("Gamestate properties are: " + GameState.properties.toString())
    }
}

class DebugOptionListener : EventListener<DebugOptionsEvent>() {
    override suspend fun complete(event: DebugOptionsEvent) {
        event.source.displayToMe("Debug options are: \n\t" + DebugType.entries.joinToString("\n\t") { "${it.commandName}: (${it.description})" })
    }
}

class DebugToggleListener : EventListener<DebugToggleEvent>() {
    override suspend fun complete(event: DebugToggleEvent) {
        event.debugTypes.forEach { debugType ->
            GameState.putDebug(debugType, event.toggledOn)
            event.source.displayToMe("Set ${debugType.description} to ${GameState.getDebugBoolean(debugType)}")
        }
    }
}

class DebugStatListener : EventListener<DebugStatEvent>() {
    override suspend fun complete(event: DebugStatEvent) {
        if (event.statKind == StatKind.LEVELED) {
            event.source.soul.setStat(event.statName, event.level)
            val newStat = event.source.soul.getStatOrNull(event.statName)
            event.source.displayToMe("Set ${event.source.name}'s ${event.statName} to ${newStat?.current} / ${newStat?.max}")
        } else {
            event.source.properties.values.put(event.statName, event.level)
            event.source.displayToMe("Set ${event.source.name}'s ${event.statName} to ${event.source.properties.values.getInt(event.statName)}")
        }
    }
}

class DebugTagListener : EventListener<DebugTagEvent>() {
    override suspend fun complete(event: DebugTagEvent) {
        if (event.isAddingTag) {
            event.source.properties.tags.add(event.tag)
        } else {
            event.source.properties.tags.remove(event.tag)
        }
        event.source.displayToMe("${event.source}'s tags are now ${event.source.properties.tags}")
    }
}

class DebugWeatherListener : EventListener<DebugWeatherEvent>() {
    override suspend fun complete(event: DebugWeatherEvent) {
        if (WeatherManager.weatherExists(event.weather)) {
            val weather = WeatherManager.getWeather(event.weather)
            event.source.currentLocation().updateWeather(weather)
            event.source.displayToMe("Updated weather to ${weather.name}.")
        } else {
            event.source.displayToMe("Could not find weather ${event.weather}.")
        }

    }
}
