package wiki.ecohub.ecoquests.quests.ui.menu

import wiki.ecohub.ecoquests.quests.service.VisibilityService
import wiki.ecohub.ecoquests.quests.ui.QuestIcons
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask

/** The `completed-gui` menu: the quests a player has completed. Closing it goes back to the quests menu. */
class CompletedQuestsMenu(
    private val plugin: EcoPlugin,
    private val visibility: VisibilityService,
    private val icons: QuestIcons,
    private val navigation: QuestNavigation
) {
    @Volatile
    private var menu: Menu? = null

    fun rebuild() {
        val config = plugin.configYml
        val questArea = QuestAreaComponent(
            config.getSubsection("completed-gui.quest-area"),
            FlatListQuestSlotProvider(visibility::shownCompletedQuests),
            icons::slotOf
        )
        val pageChangeSound = PlayableSound.create(config.getSubsection("completed-gui.page-change-sound"))

        menu = menu(config.getGUIRows("completed-gui")) {
            setTitle(config.getFormattedString("completed-gui.title"))

            maxPages { questArea.getPages(it) }

            setMask(config, "completed-gui")

            addComponent(ConfigButton(config.getSubsection("completed-gui.back")) { player, _, _, _ ->
                navigation.reopen(player)
            })

            addPageChanger(config, "completed-gui.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)

            addPageChanger(config, "completed-gui.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            addComponent(questArea)

            addCustomSlots(config, "completed-gui")

            onClose { event, _ ->
                plugin.scheduler.onEntity(event.player).run {
                    navigation.reopen(event.player as Player)
                }
            }
        }
    }

    fun open(player: Player) {
        menu?.open(player)
    }
}
