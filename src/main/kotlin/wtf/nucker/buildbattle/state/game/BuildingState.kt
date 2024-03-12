package wtf.nucker.buildbattle.state.game

import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import wtf.nucker.buildbattle.BuildBattle
import wtf.nucker.buildbattle.manager.PlayerManager
import wtf.nucker.buildbattle.state.api.BukkitState

class BuildingState(private val plugin: BuildBattle, private val playerManager: PlayerManager) : BukkitState() {

	private val totalTime = 20 * 60 * 5 // 5 minutes
	override var time: Int = totalTime

	private val globalAudience
		get() = playerManager.globalAudience

	private val bossBarTimer: BossBar
		get() = BossBar.bossBar(
			Component.text("Time Remaining: ${formatSeconds(time / 20)}"),
			time.toFloat() / totalTime.toFloat(),
			BossBar.Color.PURPLE,
			BossBar.Overlay.NOTCHED_6,
		)

	override fun onStart() {
		globalAudience.showBossBar(bossBarTimer)
	}

	override fun onUpdate() {
		playerManager.allPlayers.forEach {
			it.activeBossBars().forEach { bar -> bar.removeViewer(it) }
			it.showBossBar(bossBarTimer)
		}
	}

	override fun onEnd() {
		playerManager.allPlayers.forEach {
			it.activeBossBars().forEach { bar -> bar.removeViewer(it) }
		}
	}

	private fun formatSeconds(seconds: Int): String {
		if (seconds < 60) {
			return "$seconds secs"
		} else {
			val minutes = seconds / 60
			val remainingSeconds = seconds % 60
			return if (remainingSeconds == 0) {
				"$minutes mins"
			} else {
				"$minutes mins $remainingSeconds secs"
			}
		}
	}
}