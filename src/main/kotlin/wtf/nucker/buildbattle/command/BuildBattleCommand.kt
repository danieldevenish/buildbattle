package wtf.nucker.buildbattle.command

import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import revxrsal.commands.annotation.AutoComplete
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.Optional
import revxrsal.commands.bukkit.annotation.CommandPermission
import wtf.nucker.buildbattle.BuildBattle
import wtf.nucker.buildbattle.config.MessageConfig.Companion.placeholder
import wtf.nucker.buildbattle.config.SettingsConfig
import wtf.nucker.buildbattle.manager.ConfigManager
import wtf.nucker.buildbattle.state.BuildBattleSeries
import wtf.nucker.buildbattle.state.DormantState
import wtf.nucker.buildbattle.state.game.BuildingState
import wtf.nucker.buildbattle.state.game.LobbyState

class BuildBattleCommand(private val plugin: BuildBattle, private val config: SettingsConfig) {

	private val messages = config.messages
	private val stateManager = plugin.stateManager

	@Command("buildbattle create")
	@CommandPermission("buildbattle.game.create")
	@AutoComplete("@themes *")
	fun createGame(sender: CommandSender, @Optional theme: String = plugin.config.themes.random()) {
		if(stateManager.currentState !is DormantState) {
			sender.sendMessage(messages.gameAlreadyCreated)
			return
		}
		stateManager.addNext(BuildBattleSeries(plugin, theme))
		sender.sendMessage(messages.gameCreated.placeholder("theme", theme))
		stateManager.currentState.end()
	}

	@Command("buildbattle start")
	@CommandPermission("buildbattle.game.start")
	fun startGame(sender: CommandSender) {
		val state = stateManager.currentState
		if(state !is BuildBattleSeries) {
			sender.sendMessage(messages.gameNotCreated)
			return
		}
		if(state.currentPhase !is LobbyState) {
			sender.sendMessage(messages.gameAlreadyStarted)
			return
		}
		state.currentPhase.end()
		sender.sendMessage(messages.gameStarted)
	}

	@Command("buildbattle cancel")
	@CommandPermission("buildbattle.game.cancel")
	fun cancelGame(sender: CommandSender) {
		if(stateManager.currentState !is BuildBattleSeries) {
			sender.sendMessage(messages.gameNotCreated)
			return
		}
		stateManager.addNext(DormantState(true, messages))
		stateManager.skip()
		sender.sendMessage(messages.gameCancelled)
		Bukkit.getOnlinePlayers().forEach { it.showTitle(messages.gameCancelledTitle) }
	}

	@Command("buildbattle stop")
	@CommandPermission("buildbattle.game.stop")
	fun stopBuilding(sender: CommandSender) {
		val state = stateManager.currentState
		if(state !is BuildBattleSeries) {
			sender.sendMessage(messages.gameNotCreated)
			return
		}
		if(state.currentPhase !is BuildingState) {
			sender.sendMessage(messages.gameNotInBuildingPhase)
			return
		}
		state.skip()
		sender.sendMessage(messages.buildPhaseSkipped)
		Bukkit.broadcast(messages.buildPhaseSkippedAnnouncement)
	}

	@Command("buildbattle reload")
	@CommandPermission("buildbattle.reload")
	fun reloadCommand(sender: CommandSender) {
		ConfigManager.reloadConfig("config.yml", config)
		sender.sendMessage("Config Reloaded")
	}
}