package explore.look

import core.Player
import core.body.Body
import core.body.BodyPart
import core.events.PlayerEvent
import core.thing.Thing

data class LookEvent(override val subject: Player, val thing: Thing? = null, val body: Body? = null, val part: BodyPart? = null) : PlayerEvent
