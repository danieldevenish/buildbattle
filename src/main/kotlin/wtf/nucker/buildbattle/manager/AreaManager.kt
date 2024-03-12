package wtf.nucker.buildbattle.manager

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.util.Vector
import org.spongepowered.configurate.objectmapping.ConfigSerializable

class AreaManager {

	private val config: BuildAreaConfig = ConfigManager.loadConfig("buildareas.json")
	val areas: List<BuildArea>
		get() = config.buildAreas

	fun createArea(locations: Pair<Location, Location>) {
		config.buildAreas.add(BuildArea(locations.first, locations.second))
		ConfigManager.reloadConfig("buildareas.json", config)
	}

	fun deleteArea(buildArea: BuildArea) {
		config.buildAreas.remove(buildArea)
		ConfigManager.reloadConfig("buildareas.json", config)
	}

	fun findAreaByLocation(location: Location): BuildArea? = config.buildAreas.firstOrNull { location in it }

	@ConfigSerializable
	class BuildAreaConfig {
		val buildAreas: MutableList<BuildArea> = mutableListOf()
	}

	@ConfigSerializable
	data class BuildArea(
		private val location1: Location = Location(Bukkit.getWorlds().first(), 0.0, 0.0, 0.0),
		private val location2: Location = Location(Bukkit.getWorlds().first(), 0.0, 0.0, 0.0)
	) {
		@Transient var inUse: Boolean = false
		@Transient val placedBlocks: MutableList<Location> = mutableListOf()

		val center: Location
			get() {
				val centerX = (location1.x + location2.x) / 2.0
				val centerY = (location1.y + location2.y) / 2.0
				val centerZ = (location1.z + location2.z) / 2.0
				val world = location1.world // Assuming both locations are in the same world
				return Location(world, centerX, centerY, centerZ)
			}

		operator fun contains(location: Location): Boolean {
			val minX = location1.x.coerceAtMost(location2.x)
			val maxX = location1.x.coerceAtLeast(location2.x)
			val minY = location1.y.coerceAtMost(location2.y)
			val maxY = location1.y.coerceAtLeast(location2.y)
			val minZ = location1.z.coerceAtMost(location2.z)
			val maxZ = location1.z.coerceAtLeast(location2.z)

			return (location.x in minX..maxX && location.y in minY..maxY && location.z in minZ..maxZ)
		}
	}

	@ConfigSerializable
	class RelativeLocation(x: Double, y: Double, z: Double) : Vector(x, y, z) {
		constructor(center: Location, absolute: Location) : this(absolute.x - center.x, absolute.y - center.y, absolute.z - center.z)

		infix fun absoluteTo(location: Location) = location.clone().add(this)

		companion object {
			infix fun Location.relativeTo(center: Location): RelativeLocation = RelativeLocation(center, this)
		}
	}
}