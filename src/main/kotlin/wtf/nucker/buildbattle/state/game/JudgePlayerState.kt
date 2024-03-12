package wtf.nucker.buildbattle.state.game

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wtf.nucker.buildbattle.config.MessageConfig
import wtf.nucker.buildbattle.manager.AreaManager
import wtf.nucker.buildbattle.state.api.BukkitState
import java.util.*

class JudgePlayerState(
	private val messages: MessageConfig,
	private val area: AreaManager.BuildArea,
	private val returnVotes: (Int) -> Unit) : BukkitState() {

	override var time: Int = 20 * 30

	private val votes: MutableMap<UUID, Int> = mutableMapOf()

	init {
		registerListener(PlayerInteractEvent::class) {
			val item = it.item ?: return@registerListener
			if(!item.itemMeta.persistentDataContainer.has(voteNamespace)) return@registerListener
			val player = it.player
			val vote = item.itemMeta.persistentDataContainer.get(voteNamespace, PersistentDataType.INTEGER)!!

			val message: Component = when(vote) {
				-2 -> messages.superBadVote
				-1 -> messages.badVote
				1 -> messages.goodVote
				2 -> messages.superGoodVote
				else -> Component.text("ERROR")
			}
			votes[player.uniqueId] = vote
			player.sendMessage(message)
		}
	}

	override fun onStart() {
		Bukkit.getOnlinePlayers().forEach {
			it.teleport(area.center)
			it.inventory.clear()
			it.inventory.addItem(superBadItem)
			it.inventory.addItem(badItem)
			it.inventory.addItem(goodItem)
			it.inventory.addItem(superGoodItem)
		}
	}

	override fun onUpdate() {
	}

	override fun onEnd() {
		returnVotes(votes.values.sum())
	}

	private companion object PlayerItems {
		val voteNamespace = NamespacedKey("buildbattle", "vote")

		private val superBadMaterial = Material.RED_WOOL
		private val badMaterial = Material.ORANGE_WOOL
		private val goodMaterial = Material.GREEN_WOOL
		private val superGoodMaterial = Material.LIME_WOOL

		val superBadItem = ItemStack(superBadMaterial).also { item ->
			item.editMeta {
				it.displayName(Component.text("Super Bad", NamedTextColor.RED))
				it.lore(listOf(
					Component.empty(),
					Component.text("Click to vote SUPER BAD", NamedTextColor.GRAY)
				))
				it.persistentDataContainer.set(voteNamespace, PersistentDataType.INTEGER, -2)
			}
		}
		val badItem = ItemStack(badMaterial).also { item ->
			item.editMeta {
				it.displayName(Component.text("Bad", NamedTextColor.GOLD))
				it.lore(listOf(
					Component.empty(),
					Component.text("Click to vote BAD", NamedTextColor.GRAY)
				))
				it.persistentDataContainer.set(voteNamespace, PersistentDataType.INTEGER, -1)
			}
		}
		val goodItem = ItemStack(goodMaterial).also { item ->
			item.editMeta {
				it.displayName(Component.text("Good", NamedTextColor.DARK_GREEN))
				it.lore(listOf(
					Component.empty(),
					Component.text("Click to vote GOOD", NamedTextColor.GRAY)
				))
				it.persistentDataContainer.set(voteNamespace, PersistentDataType.INTEGER, 1)
			}
		}
		val superGoodItem = ItemStack(superGoodMaterial).also { item ->
			item.editMeta {
				it.displayName(Component.text("Super Good", NamedTextColor.GREEN))
				it.lore(listOf(
					Component.empty(),
					Component.text("Click to vote SUPER GOOD", NamedTextColor.GRAY)
				))
				it.persistentDataContainer.set(voteNamespace, PersistentDataType.INTEGER, 2)
			}
		}
	}
}
