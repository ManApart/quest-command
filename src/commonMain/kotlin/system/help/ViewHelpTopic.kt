package system.help

import core.Player
import core.events.EventListener
import core.history.displayToMe

class ViewHelpTopic : EventListener<ViewHelpTopicEvent>() {
    override suspend fun complete(event: ViewHelpTopicEvent) {
        when {
            event.topic != null -> viewTopic(event.subject, event.topic)
            else -> viewGroups(event.subject)
        }
    }

    private suspend fun viewGroups(source: Player) {
        val text = HelpTopicManager.getGroups().values.joinToString("\n") { topics ->
            topics.first().group + "\n\t" + topics.joinToString("\n\t") { it.topic }
        }
        source.displayToMe(text)
    }

    private suspend fun viewTopic(source: Player, topicName: String) {
        val topic = HelpTopicManager.getTopic(topicName)
        if (topic == null) {
            source.displayToMe("Unable to find topic $topicName")
        } else {
            source.displayToMe(topic.content)
        }
    }

}
