package com.willfp.ecoquests.api.category

interface QuestCategory {
    val id: String

    /** The display name, formatted. */
    val name: String

    /** `gui.enabled`: if the category shows in the categories menu. */
    val showsInGui: Boolean

    /** `gui.lore`, before placeholders. */
    val guiLore: List<String>

    /** `gui.position` in menu coordinates; null when placed automatically. */
    val guiPosition: CategoryGuiPosition?
}
