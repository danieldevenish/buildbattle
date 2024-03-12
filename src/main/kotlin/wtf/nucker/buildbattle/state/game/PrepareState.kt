package wtf.nucker.buildbattle.state.game

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.title.Title
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.scheduler.BukkitRunnable
import wtf.nucker.buildbattle.BuildBattle
import wtf.nucker.buildbattle.manager.AreaManager
import wtf.nucker.buildbattle.manager.PlayerManager
import wtf.nucker.buildbattle.state.api.BukkitState
import java.util.UUID

class PrepareState(private val plugin: BuildBattle, private val playerManager: PlayerManager, private val returnArea: (Pair<UUID, AreaManager.BuildArea>) -> Unit) : BukkitState() {
	override var time: Int = 10

	private val globalAudience
		get() = playerManager.globalAudience

	init {
		cancelEvent(BlockPlaceEvent::class)
		cancelEvent(BlockBreakEvent::class)
	}

	override fun onStart() {
		plugin.creativeManager.unloadAllSessions()

		var countdown = 10
		object : BukkitRunnable() {
			override fun run() {
				globalAudience.showTitle(
					Title.title(
					Component.text("Game starting..", NamedTextColor.GOLD),
					Component.text("The game starts in $countdown seconds", NamedTextColor.WHITE)
				))
				countdown--
				if(countdown <= 0 || (ended || frozen)) {
					cancel()
					end()
				}
			}
		}.runTaskTimer(plugin, 0L, 20L)
		playerManager.playingPlayers.forEachIndexed { i, player ->
			val area = plugin.areaManager.areas[i]
			player.teleport(area.center)
			playerManager.playerBuildAreas[player.uniqueId] = area
			player.gameMode = GameMode.CREATIVE
			returnArea(player.uniqueId to area)
		}
		playerManager.spectatingPlayers.forEach { it.gameMode = GameMode.SPECTATOR }
		Bukkit.broadcast(Component.text("Game has started!"))
	}

	override fun onUpdate() {
		time = 10
	}

	override fun onEnd() {
	}
}