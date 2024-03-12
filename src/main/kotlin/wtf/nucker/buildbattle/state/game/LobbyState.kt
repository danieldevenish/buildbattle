package wtf.nucker.buildbattle.state.game

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType
import wtf.nucker.buildbattle.manager.AreaManager
import wtf.nucker.buildbattle.manager.PlayerManager
import wtf.nucker.buildbattle.state.api.BukkitState
import java.util.function.Consumer

class LobbyState(var theme: () -> String, private val playerManager: PlayerManager, private val areaManager: AreaManager) : BukkitState() {

	override var time: Int = 10

	init {
		registerListener(PlayerJoinEvent::class) {
			preparePlayer(it.player)
		}
		registerListener(PlayerInteractEvent::class) {
			val item = it.item ?: return@registerListener
			if(!item.itemMeta.persistentDataContainer.has(spectateItemNamespace)) return@registerListener

			if(playerManager.playingPlayers.size >= areaManager.areas.size
				&& playerManager.whatModeIs(it.player) == PlayerManager.PlayMode.SPECTATING) {
				it.player.sendMessage("There is no room for more players")
				return@registerListener
			}

			val newMode = playerManager.swapPlayerMode(it.player)
			if(newMode == PlayerManager.PlayMode.PLAYING) {
				item.editMeta(playingMeta)
				item.type = playingMaterial
			} else {
				item.type = spectateMaterial
				item.editMeta(spectatingMeta)
			}

			it.player.inventory.setItem(it.player.inventory.heldItemSlot, item)
		}

		cancelEvent(BlockPlaceEvent::class)
		cancelEvent(BlockBreakEvent::class)
	}

	override fun onStart() {
		Bukkit.getOnlinePlayers().forEach {
			preparePlayer(it)
		}
	}

	override fun onUpdate() {
		time = 10
	}

	override fun onEnd() {
		Bukkit.getOnlinePlayers().forEach {
			it.inventory.clear()
		}
	}

	private fun preparePlayer(player: Player) {
		player.inventory.clear()
		player.inventory.addItem(spectateItem)
		playerManager.setPlayerModeTo(player, PlayerManager.PlayMode.SPECTATING)
	}

	private companion object PlayerItems {
		val spectateMaterial = Material.GRAY_DYE
		val playingMaterial = Material.LIME_DYE


		// Item Meta while player is in Spectating Mode
		val spectatingMeta: Consumer<ItemMeta> = Consumer {
			it.displayName(Component.text("Click to play", NamedTextColor.GREEN))
			it.lore(mutableListOf(
				Component.empty(),
				Component.text("Click the dye to play.", NamedTextColor.GRAY),
				Component.text("You will currently SPECTATE in this game", NamedTextColor.GRAY),
				Component.empty()
			))
		}

		// Item Meta while player is in Playing Mode
		val playingMeta: Consumer<ItemMeta> = Consumer {
			it.displayName(Component.text("Click to Spectate", NamedTextColor.GRAY))
			it.lore(mutableListOf(
				Component.empty(),
				Component.text("Click the dye to spectate.", NamedTextColor.GRAY),
				Component.text("You will currently PLAY in this game", NamedTextColor.GRAY),
				Component.empty()
			))
		}

		private val spectateItemNamespace = NamespacedKey("buildbattle", "spectate")
		private val spectateItem = ItemStack(spectateMaterial).also { item ->
			item.editMeta {
				it.persistentDataContainer.set(spectateItemNamespace, PersistentDataType.BOOLEAN, true)
			}
			item.editMeta(spectatingMeta)
		}
	}
}