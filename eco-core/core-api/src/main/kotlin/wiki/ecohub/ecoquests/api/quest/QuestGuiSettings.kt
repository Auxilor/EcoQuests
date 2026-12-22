package wiki.ecohub.ecoquests.api.quest

/** A quest's `gui` section. */
data class QuestGuiSettings(
    /** `gui.enabled`. */
    val isEnabled: Boolean,
    /** `gui.always`: shown before it is started. */
    val isAlways: Boolean,
    /** `gui.hide-locked`: with [isAlways], hidden until its start conditions are met. */
    val hidesLocked: Boolean,
    /** `gui.show-completed`: still shown once completed. */
    val showsCompleted: Boolean,
    /** `gui.position`; null when the quest is placed automatically. */
    val position: QuestGuiPosition?
)
