package wtf.nucker.buildbattle.command

import com.github.stefvanschie.inventoryframework.gui.GuiItem
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.PaginatedPane
import com.github.stefvanschie.inventoryframework.pane.Pane
import com.github.stefvanschie.inventoryframework.pane.StaticPane
import com.github.stefvanschie.inventoryframework.pane.util.Slot
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import revxrsal.commands.annotation.Command
import wtf.nucker.buildbattle.manager.CreativeManager
import java.text.SimpleDateFormat
import java.util.Date

class CreativeCommand(private val creativeManager: CreativeManager) {

	@Command("creative")
	fun creativeCommand(player: Player) {
		if(creativeManager.isPlayerInSession(player)) {
			creativeManager.unloadSession(player)
		} else {
			val builds = creativeManager.getCreativeBuildsFor(player)
			CreativeGui(builds).show(player)
		}
	}


	private inner class CreativeGui(private val builds: List<CreativeManager.CreativeSave>) : ChestGui(1, "Creative Showcases") {

		val previousPage: ItemStack = ItemStack(Material.ARROW).also { item ->
			item.editMeta {
				it.displayName(Component.text("Previous Page"))
			}
		}

		val nextPage: ItemStack = ItemStack(Material.ARROW).also { item ->
			item.editMeta {
				it.displayName(Component.text("Next Page"))
			}
		}

		init {
			val paginator = PaginatedPane(1, 0, 7, 1)
			paginator.populateWithGuiItems(
				builds.mapIndexed { i, save -> buildToGuiItem(save, i) }
			)

			val paginatorControls = StaticPane(0, 0, 9, 1, Pane.Priority.LOW)
			paginatorControls.addItem(GuiItem(previousPage) {
				it.isCancelled = true
				if(paginator.page - 1 < 0) {
					it.whoClicked.sendMessage("Too Far Back")
					return@GuiItem
				}
				paginator.page--
			}, Slot.fromIndex(0))
			paginatorControls.addItem(GuiItem(nextPage) {
				it.isCancelled = true
				if(paginator.page + 1 > paginator.pages - 1) {
					it.whoClicked.sendMessage("Too Far Forward")
					return@GuiItem
				}
				paginator.page++
			}, Slot.fromIndex(8))


			addPane(paginator)
			addPane(paginatorControls)
		}

		fun buildToGuiItem(creativeSave: CreativeManager.CreativeSave, index: Int): GuiItem {
			val date = SimpleDateFormat("dd/mm/yyyy").format(Date(creativeSave.date))
			val item = ItemStack(Material.BRICKS)
			item.editMeta {
				it.displayName(Component.text(date, NamedTextColor.GREEN))
				it.lore(listOf(
					Component.empty(),
					Component.text("Click here to load your build", NamedTextColor.GRAY),
					Component.text("from a game you won on the $date", NamedTextColor.GRAY)
				))
			}

			return GuiItem(item) {
				creativeManager.loadSave(it.whoClicked as? Player ?: return@GuiItem, index)
			}
		}
	}
}