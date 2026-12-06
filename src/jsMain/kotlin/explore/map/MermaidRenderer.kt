package explore.map

import core.Player
import core.history.displayToMe

actual fun renderMermaid(source: Player, mermaid: String) {
    source.displayToMe(mermaid)
}