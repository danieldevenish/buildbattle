package wtf.nucker.buildbattle.command

import org.bukkit.command.CommandSender
import revxrsal.commands.annotation.AutoComplete
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.Optional
import revxrsal.commands.bukkit.annotation.CommandPermission
import wtf.nucker.buildbattle.config.MessageConfig
import wtf.nucker.buildbattle.config.MessageConfig.Companion.placeholder
import wtf.nucker.buildbattle.config.SettingsConfig
import wtf.nucker.buildbattle.manager.StateManager
import wtf.nucker.buildbattle.state.BuildBattleSeries
import wtf.nucker.buildbattle.state.game.LobbyState

class ThemeCommand(private val config: SettingsConfig, private val stateManager: StateManager, private val messages: MessageConfig) {

	@Command("settheme")
	@CommandPermission("buildbattle.settheme")
	@AutoComplete("@themes *")
	fun setTheme(sender: CommandSender, @Optional theme: String = config.themes.random()) {
		val state = stateManager.currentState
		if(state !is BuildBattleSeries) {
			sender.sendMessage(messages.gameNotCreated)
			return
		}
		if(state.currentPhase !is LobbyState) {
			sender.sendMessage(messages.gameAlreadyStarted)
		}
		if(theme !in config.themes) {
			sender.sendMessage(messages.themeNotValid.placeholder("theme", theme))
			return
		}
		state.theme = theme
		sender.sendMessage(messages.themeSet.placeholder("theme", theme))
	}
}