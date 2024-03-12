package wtf.nucker.buildbattle.config

import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Location
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Comment

@ConfigSerializable
data class SettingsConfig(
	val themes: List<String> = listOf("Dogs", "Cats", "Boats", "Trains"),
	@Comment("The gamemode when no game is running") val defaultGameMode: GameMode = GameMode.ADVENTURE,
	val spawnLocation: Location = Location(Bukkit.getWorld("world"), 0.0, 64.0, 0.0),
	val messages: MessageConfig = MessageConfig()
)
