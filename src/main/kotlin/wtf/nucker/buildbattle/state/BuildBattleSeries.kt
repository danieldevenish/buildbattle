package wtf.nucker.buildbattle.state

import com.simplymerlin.fsmchamp.StateSeries
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import wtf.nucker.buildbattle.BuildBattle
import wtf.nucker.buildbattle.manager.AreaManager
import wtf.nucker.buildbattle.manager.AreaManager.RelativeLocation.Companion.relativeTo
import wtf.nucker.buildbattle.manager.CreativeManager
import wtf.nucker.buildbattle.manager.PlayerManager
import wtf.nucker.buildbattle.state.api.BukkitListener
import wtf.nucker.buildbattle.state.game.*
import java.util.*

class BuildBattleSeries(
	private val plugin: BuildBattle,
	var theme: String,
	playerManager: PlayerManager = PlayerManager(plugin),
	private val votes: MutableMap<UUID, Int> = mutableMapOf(),
	private val playerAreas: MutableMap<UUID, AreaManager.BuildArea> = mutableMapOf()
) : StateSeries(

	LobbyState({ theme }, playerManager, plugin.areaManager),
	PrepareState(plugin, playerManager) { playerAreas[it.first] = it.second },
	BuildingState(plugin, playerManager),
	PreJudgingState(playerManager),
	JudgingSeries(playerManager, votes, plugin.config.messages),

), BukkitListener<BuildBattleSeries> {

	override val state: BuildBattleSeries = this

	val currentPhase
		get() = states[current]

	init {
		registerListener(BlockPlaceEvent::class, EventPriority.LOW) {
			if(!it.isCancelled) {
				val area = playerAreas[it.player.uniqueId] ?: return@registerListener
				area.placedBlocks.add(it.block.location)
			}
		}
		registerListener(BlockBreakEvent::class) {
			if(!it.isCancelled) {
				val area = playerAreas[it.player.uniqueId] ?: return@registerListener
				if(it.block.location !in area.placedBlocks) {
					it.isCancelled = true
					return@registerListener
				}
				area.placedBlocks.remove(it.block.location)
			}
		}
	}

	override fun onEnd() {
		super.onEnd()
		val winners = votes
			.entries
			.sortedByDescending { it.value }
			.take(3)
		winners.forEachIndexed { place, entry ->
			Bukkit.broadcast(Component.text("In ${place + 1} is ${Bukkit.getOfflinePlayer(entry.key).name} at ${entry.value} points"))
		}

		playerAreas.forEach { (id, area) ->
			val creativeSave: MutableList<CreativeManager.CreativeSaveBlock> = mutableListOf()
			area.placedBlocks.forEach {
				creativeSave.add(CreativeManager.CreativeSaveBlock(it relativeTo area.center, it.block.type))
				it.block.type = Material.AIR
			}
			if(id in winners.map { it.key }) {
				plugin.creativeManager.saveCreative(id, creativeSave)
			}
			area.placedBlocks.clear()
		}

		Bukkit.getOnlinePlayers().forEach {
			it.inventory.clear()
			it.teleport(plugin.config.spawnLocation)
			it.gameMode = plugin.config.defaultGameMode
		}
		plugin.stateManager.addNext(DormantState(false, plugin.config.messages))
	}
}