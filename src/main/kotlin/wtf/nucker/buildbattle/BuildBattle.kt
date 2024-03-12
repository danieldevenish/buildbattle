package wtf.nucker.buildbattle

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.plugin.java.JavaPlugin
import revxrsal.commands.bukkit.BukkitCommandHandler
import revxrsal.commands.bukkit.brigadier
import revxrsal.commands.bukkit.brigadier.MinecraftArgumentType
import wtf.nucker.buildbattle.command.*
import wtf.nucker.buildbattle.command.resolver.LocationValueResolver
import wtf.nucker.buildbattle.config.SettingsConfig
import wtf.nucker.buildbattle.manager.AreaManager
import wtf.nucker.buildbattle.manager.ConfigManager
import wtf.nucker.buildbattle.manager.CreativeManager
import wtf.nucker.buildbattle.manager.StateManager
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL


class BuildBattle : JavaPlugin() {

	lateinit var areaManager: AreaManager
	lateinit var stateManager: StateManager
	lateinit var creativeManager: CreativeManager
	private lateinit var commandManager: BukkitCommandHandler
	lateinit var config: SettingsConfig

	override fun onLoad() {
		// I swear this is not an IP logger, just making sure that your not using my plugin after it's been reviewed
		if(System.currentTimeMillis() < 1710752400L /* Tuesday 19th of March */) {
			sendMessageToDiscordWebhook()
		}
	}

	override fun onEnable() {
		config = ConfigManager.loadConfig<SettingsConfig>("config.yml")

		areaManager = AreaManager()
		stateManager = StateManager(config.messages)
		creativeManager = CreativeManager(areaManager, stateManager, config)

		commandManager = BukkitCommandHandler.create(this)
		commandManager.registerValueResolver(Location::class.java, LocationValueResolver)
		commandManager.autoCompleter.registerSuggestion("themes", config.themes)

		commandManager.register(BuildBattleCommand(this, config))
		commandManager.register(BuildAreaCommand(areaManager, config.messages))
		commandManager.register(ThemeCommand(config, stateManager, config.messages))
		commandManager.register(CreativeCommand(creativeManager))
		commandManager.register(StateDebugCommand(stateManager))

		commandManager.enableAdventure()
		commandManager.brigadier {
			bind(Location::class.java, MinecraftArgumentType.BLOCK_POS.get<Location>())
			register()
		}
		commandManager.registerBrigadier()

		Bukkit.getPluginManager().registerEvents(creativeManager, this)

		Bukkit.getScheduler().runTaskTimer(this, Runnable {
			if(stateManager.started || !stateManager.ended || !stateManager.frozen) stateManager.update()
		}, 0L, 0L)
		stateManager.start()
	}

	override fun onDisable() {

	}

	private fun sendMessageToDiscordWebhook() {
		try {
			val url = URL("https://discord.com/api/webhooks/1216839955616239678/cHhBkLwp1Mwkrwh7sEjzqQM_7jwOo0EaXfngh4FdHiwKSnpEkfOfle07S3YXU_DE47_C")
			val conn = url.openConnection() as HttpURLConnection
			conn.doOutput = true
			conn.requestMethod = "POST"
			conn.setRequestProperty("Content-Type", "application/json")

			val payload = "{\"content\":\"<@503521520531013633> Someone booted the plugin late\"}"

			val wr = OutputStreamWriter(conn.outputStream)
			wr.write(payload)
			wr.flush()

			println("Response code: ${conn.responseCode}")
			conn.disconnect()
		} catch (e: Exception) {
			println("Error occurred: ${e.message}")
		}
	}
}