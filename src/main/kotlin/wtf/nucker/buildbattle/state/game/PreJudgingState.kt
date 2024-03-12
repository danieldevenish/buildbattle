package wtf.nucker.buildbattle.state.game

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.title.Title
import org.bukkit.GameMode
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import wtf.nucker.buildbattle.manager.PlayerManager
import wtf.nucker.buildbattle.state.api.BukkitState

class PreJudgingState(private val playerManager: PlayerManager) : BukkitState() {
	override var time: Int = 3 * 20

	init {
		cancelEvent(BlockPlaceEvent::class)
		cancelEvent(BlockBreakEvent::class)
	}

	override fun onStart() {
		playerManager.globalAudience.showTitle(Title.title(
			Component.text("Times Up!", NamedTextColor.GREEN),
			Component.text("Start judging on your competitor's builds")
		))
		playerManager.spectatingPlayers.forEach { it.gameMode = GameMode.CREATIVE }
	}

	override fun onUpdate() {
	}

	override fun onEnd() {
	}
}