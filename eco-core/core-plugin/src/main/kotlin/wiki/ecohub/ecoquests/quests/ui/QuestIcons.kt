package wiki.ecohub.ecoquests.quests.ui

import wiki.ecohub.ecoquests.quests.integration.QuestSettings
import wiki.ecohub.ecoquests.quests.model.QuestGuiState
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.StartService
import wiki.ecohub.ecoquests.quests.ui.menu.QuestNavigation
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.rules.holder.EmptyProvidedHolder

/** Each quest's icon in the quest menus, which starts the quest on click with `gui.click-to-start`. */
class QuestIcons(
    private val plugin: EcoPlugin,
    private val settings: QuestSettings,
    private val progress: ProgressService,
    private val start: StartService,
    private val text: QuestText,
    private val navigation: QuestNavigation
) {
    @Volatile
    private var slots = emptyMap<String, Slot>()

    fun rebuild(quests: List<Quest>) {
        slots = quests.associate { quest ->
            quest.id to slot({ player, _ -> icon(player, quest) }) {
                onLeftClick { player, _, _, menu -> tryStart(player, quest, menu) }
            }
        }
    }

    fun slotOf(quest: Quest): Slot? = slots[quest.id]

    private fun icon(player: Player, quest: Quest): ItemStack {
        val state = QuestGuiState.from(
            started = progress.hasStarted(player, quest),
            completed = progress.hasCompleted(player, quest) || progress.global.isComplete(quest),
            locked = !start.meetsStartConditions(player, quest)
        )

        return quest.display.look
            .itemFor(state)
            .clone()
            .modify {
                addLoreLines(text.format(plugin.configYml.getStrings("quests.icon.lore"), player, quest))
                addLoreLines(quest.effects.startConditions.getNotMetLines(player.toDispatcher(), EmptyProvidedHolder))

                if (settings.clickToStart && start.isStartableBy(player, quest)) {
                    addLoreLines(
                        text.format(plugin.configYml.getStrings("quests.icon.click-to-start-lore"), player, quest)
                    )
                }

                setDisplayName(
                    text.format(
                        listOf(quest.display.look.nameFor(state) ?: plugin.configYml.getString("quests.icon.name")),
                        player,
                        quest
                    ).first()
                )
            }
    }

    private fun tryStart(player: Player, quest: Quest, menu: Menu) {
        if (!settings.clickToStart) {
            return
        }

        val refusal = start.refusalFor(player, quest)

        if (refusal == null) {
            progress.start(player, quest)
            player.sendMessage(
                plugin.langYml.getMessage("started-quest-self").replace(oldValue = "%quest%", newValue = quest.name)
            )
            navigation.invalidateLayout(player)
            menu.refresh(player)
        } else {
            player.sendMessage(plugin.langYml.getMessage(refusal.langKey))
        }
    }
}
