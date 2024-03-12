package wtf.nucker.buildbattle.manager

import net.kyori.adventure.audience.Audience
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import wtf.nucker.buildbattle.BuildBattle
import wtf.nucker.buildbattle.state.game.LobbyState
import java.util.*

class PlayerManager(private val buildBattle: BuildBattle) : Listener {

	private val playerModes: MutableMap<UUID, PlayMode> = mutableMapOf()
	val playerBuildAreas: MutableMap<UUID, AreaManager.BuildArea> = mutableMapOf()

	val allPlayers: List<Player>
		get() = playerModes
			.keys
			.map { Bukkit.getOfflinePlayer(it) }
			.filter { it.isOnline }
			.map { it.player!! }
			.toList()

	val playingPlayers: List<Player>
		get() = playerModes
			.filter { it.value == PlayMode.PLAYING }
			.keys
			.map { Bukkit.getOfflinePlayer(it) }
			.filter { it.isOnline }
			.map { it.player!! }
			.toList()
	val playingAudience: Audience
		get() = Audience.audience(playingPlayers.asIterable())

	val spectatingPlayers: List<Player>
		get() = playerModes
			.filter { it.value == PlayMode.SPECTATING }
			.keys
			.map { Bukkit.getOfflinePlayer(it) }
			.filter { it.isOnline }
			.map { it.player!! }
			.toList()

	val globalAudience: Audience
		get() = Audience.audience(Bukkit.getOnlinePlayers())

	init {
		Bukkit.getPluginManager().registerEvents(this, buildBattle)
	}

	fun onPlayerJoin(event: PlayerJoinEvent) {
		if(buildBattle.stateManager.currentState !is LobbyState) {
			setPlayerModeTo(event.player, PlayMode.SPECTATING)
			event.player.gameMode = GameMode.SPECTATOR
		}
	}

	@EventHandler
	fun onPlayerLeave(event: PlayerQuitEvent) {
		playerModes.remove(event.player.uniqueId)
	}

	fun whatModeIs(player: Player) = playerModes[player.uniqueId] ?: PlayMode.SPECTATING

	fun setPlayerModeTo(player: Player, newMode: PlayMode) {
		playerModes[player.uniqueId] = newMode
	}


	fun swapPlayerMode(player: Player): PlayMode {
		val newMode = if (whatModeIs(player) == PlayMode.SPECTATING) PlayMode.PLAYING else PlayMode.SPECTATING
		setPlayerModeTo(player, newMode)
		return newMode
	}

	enum class PlayMode {
		PLAYING,
		SPECTATING
	}
}