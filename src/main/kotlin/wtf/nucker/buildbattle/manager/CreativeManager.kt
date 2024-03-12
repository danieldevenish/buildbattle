package wtf.nucker.buildbattle.manager

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import wtf.nucker.buildbattle.config.SettingsConfig
import wtf.nucker.buildbattle.state.DormantState
import java.util.UUID

class CreativeManager(private val areaManager: AreaManager, private val stateManager: StateManager, private val settings: SettingsConfig) : Listener {

	private val config: CreativeConfig = ConfigManager.loadConfig("creative.json")
	private val creativeLoadSessions: MutableMap<UUID, CreativeSession> = mutableMapOf()

	fun isPlayerInSession(player: Player): Boolean = player.uniqueId in creativeLoadSessions.keys

	fun saveCreative(uuid: UUID, blocks: List<CreativeSaveBlock>) {
		val saves: MutableList<CreativeSave> = config.creativeBuilds[uuid] ?: mutableListOf()
		saves.add(CreativeSave(blocks, System.currentTimeMillis()))
		config.creativeBuilds[uuid] = saves
		ConfigManager.reloadConfig("creative.json", config)
	}

	fun loadSave(player: Player, index: Int) {
		if(stateManager.currentState !is DormantState) {
			player.sendMessage(Component.text("You cannot do this during a game"))
			return
		}

		val area = areaManager.areas.filter { !it.inUse }.randomOrNull()
		if(area == null) {
			player.sendMessage(Component.text("There are no build areas available", NamedTextColor.RED))
			return
		}

		val build = config.creativeBuilds[player.uniqueId]?.getOrNull(index)
		if(build == null) {
			player.sendMessage(Component.text("Unable to load creative build. There is no build of this index", NamedTextColor.RED))
			return
		}

		val session = CreativeSession(build, area)
		creativeLoadSessions[player.uniqueId] = session
		player.teleport(area.center)
		player.inventory.clear()
		player.gameMode = GameMode.CREATIVE
	}

	fun unloadSession(player: Player) {
		val session = creativeLoadSessions[player.uniqueId] ?: return
		session.unloadSession()
		creativeLoadSessions.remove(player.uniqueId)
		player.gameMode = settings.defaultGameMode
		player.inventory.clear()
		player.teleport(settings.spawnLocation)
	}

	fun unloadAllSessions() {
		creativeLoadSessions.forEach { (id, _) ->
			val player = Bukkit.getPlayer(id) ?: return@forEach
			unloadSession(player)
		}
	}

	fun getCreativeBuildsFor(player: Player): List<CreativeSave> = config.creativeBuilds[player.uniqueId] ?: listOf()

	@EventHandler
	fun blockPlaceEvent(event: BlockPlaceEvent) {
		event.isCancelled = event.player.uniqueId in creativeLoadSessions.keys
	}

	@EventHandler
	fun blockBreakEvent(event: BlockBreakEvent) {
		event.isCancelled = event.player.uniqueId in creativeLoadSessions.keys
	}

	@ConfigSerializable
	data class CreativeConfig(
		val creativeBuilds: MutableMap<UUID, MutableList<CreativeSave>> = mutableMapOf()
	)

	@ConfigSerializable
	data class CreativeSave(
		val blocks: List<CreativeSaveBlock> = emptyList(),
		val date: Long = System.currentTimeMillis()
	)

	@ConfigSerializable
	data class CreativeSaveBlock(
		val location: AreaManager.RelativeLocation = AreaManager.RelativeLocation(.0, .0, .0),
		val block: Material = Material.AIR
	)

	data class CreativeSession(
		val save: CreativeSave,
		val area: AreaManager.BuildArea
	) {
		init {
			area.inUse = true
			save.blocks.forEach {
				(it.location absoluteTo area.center).block.type = it.block
			}
		}

		fun unloadSession() {
			save.blocks.forEach {
				(it.location absoluteTo area.center).block.type = Material.AIR
			}
			area.inUse = false
		}
	}
}