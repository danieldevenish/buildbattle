package wtf.nucker.buildbattle.command

import com.simplymerlin.fsmchamp.StateSeries
import org.bukkit.command.CommandSender
import revxrsal.commands.annotation.Command
import wtf.nucker.buildbattle.manager.StateManager
import wtf.nucker.buildbattle.state.BuildBattleSeries
import wtf.nucker.buildbattle.state.game.JudgingSeries

class StateDebugCommand(private val stateManager: StateManager) {

	@Command("currentstate")
	fun currentStateCommand(sender: CommandSender) {
		sender.sendMessage("We are currently in state ${stateManager.currentState::class.qualifiedName}")
		if(stateManager.currentState is BuildBattleSeries) {
			sender.sendMessage("And we are in phase ${(stateManager.currentState as BuildBattleSeries).currentPhase::class.qualifiedName}")
		}
	}

	@Command("skipstate")
	fun skipState(sender: CommandSender) {
		fun skip() {
			val currentState = stateManager.currentState
			if(currentState is BuildBattleSeries) {
				if(currentState.currentPhase is JudgingSeries) {
					(currentState.currentPhase as JudgingSeries).skip()
					return
				}
				currentState.skip()
				return
			}
			stateManager.skip()
		}
		skip()
		sender.sendMessage("Skipped!")
	}
}