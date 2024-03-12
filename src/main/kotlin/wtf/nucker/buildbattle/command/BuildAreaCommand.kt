package wtf.nucker.buildbattle.command

import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.Optional
import revxrsal.commands.bukkit.annotation.CommandPermission
import wtf.nucker.buildbattle.config.MessageConfig
import wtf.nucker.buildbattle.config.MessageConfig.Companion.placeholder
import wtf.nucker.buildbattle.manager.AreaManager

class BuildAreaCommand(private val areaManager: AreaManager, private val messages: MessageConfig) {

	@Command("buildarea create")
	@CommandPermission("buildbattle.area.create")
	fun createArea(sender: CommandSender, location1: Location, location2: Location) {
		areaManager.createArea(location1 to location2)
		sender.sendMessage(messages.buildAreaCreated)
	}

	@Command("buildarea delete")
	@CommandPermission("buildbattle.area.delete")
	fun deleteArea(sender: CommandSender, @Optional areaLocation: Location? = null) {
		val location = areaLocation ?: if(sender is Player) sender.location else {
			sender.sendMessage(messages.locationNotProvided)
			return
		}

		val buildArea: AreaManager.BuildArea = areaManager.findAreaByLocation(location) ?: run {
			sender.sendMessage(messages.locationNotBuildArea)
			return
		}

		areaManager.deleteArea(buildArea)
		sender.sendMessage(messages.buildAreaDeleted)
	}

	@Command("buildarea list")
	@CommandPermission("buildbattle.area.list")
	fun listAreas(sender: CommandSender) {
		sender.sendMessage(messages.listBuildAreas.placeholder("areas", areaManager.areas.count()))
	}
}