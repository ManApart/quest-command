package validation

import quests.QuestManager
import kotlin.test.Test
import kotlin.test.assertTrue

class QuestValidator {

    private val quests = QuestManager.quests

    @Test
    fun validate() {
        assertTrue("Quests failed to load") { quests.isNotEmpty() }
    }
}
