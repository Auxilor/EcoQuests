package wiki.ecohub.ecoquests.quests.model

/** Why a player cannot start a quest from the menu, in the order it is checked. */
enum class StartRefusal(val langKey: String) {
    COMPLETED("cannot-start-completed"),
    STARTED("already-started"),
    CONDITIONS("cannot-start-conditions"),
    LIMIT("max-active-quests")
}
