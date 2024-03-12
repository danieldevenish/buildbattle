package wtf.nucker.buildbattle.state.game

import com.simplymerlin.fsmchamp.State
import com.simplymerlin.fsmchamp.StateSeries
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.inventory.InventoryClickEvent
import wtf.nucker.buildbattle.config.MessageConfig
import wtf.nucker.buildbattle.manager.PlayerManager
import wtf.nucker.buildbattle.state.api.BukkitListener
import java.util.*

class JudgingSeries(
	private val playerManager: PlayerManager,
	private val votes: MutableMap<UUID, Int>,
	private val messages: MessageConfig
) : StateSeries(), BukkitListener<JudgingSeries> {
	override val state: JudgingSeries
		get() = this

	val currentPhase: State
		get() = states[current]

	init {
		cancelEvent(BlockPlaceEvent::class)
		cancelEvent(BlockBreakEvent::class)
		cancelEvent(InventoryClickEvent::class)
	}

	override fun onStart() {
//		super.onStart() - removed so that the state doesn't end prematurely. All necessary code copied over.
		playerManager.playerBuildAreas
			.map { Bukkit.getOfflinePlayer(it.key) to it.value }
			.filter { it.first.isOnline }
			.associate { it.first.player!! to it.second }
			.forEach { (player, area) ->
				add(JudgePlayerState(messages, area) {
					votes[player.uniqueId] = (votes[player.uniqueId] ?: 0) + it
				})
			}
		Bukkit.getOnlinePlayers().forEach { it.gameMode = GameMode.CREATIVE }

		states[current].start()
	}
}