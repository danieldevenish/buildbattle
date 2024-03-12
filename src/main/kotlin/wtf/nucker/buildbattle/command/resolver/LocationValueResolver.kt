package wtf.nucker.buildbattle.command.resolver

import org.bukkit.Location
import revxrsal.commands.bukkit.BukkitCommandActor
import revxrsal.commands.process.ValueResolver

object LocationValueResolver : ValueResolver<Location> {
	override fun resolve(context: ValueResolver.ValueResolverContext): Location {
		val sender = (context.actor() as BukkitCommandActor).requirePlayer()
		// Getting raw input
		val rawX = context.pop()
		val rawY = context.pop()
		val rawZ = context.pop()
		// Getting context-based coordinates
		val x = (if (rawX != "~") rawX?.toDoubleOrNull() else sender.location.x)
			?: throw RuntimeException("${context.parameter()}: $rawX")
		val y = (if (rawY != "~") rawY?.toDoubleOrNull() else sender.location.y)
			?: throw RuntimeException("${context.parameter()}: $rawY")
		val z = (if (rawZ != "~") rawZ?.toDoubleOrNull() else sender.location.z)
			?: throw RuntimeException("${context.parameter()}: $rawZ")
		// Returning Location
		return Location(sender.location.world, x, y, z)
	}
}
