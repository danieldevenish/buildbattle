package wtf.nucker.buildbattle.config

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextReplacementConfig
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.title.Title
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class MessageConfig(
	val gameNotCreated: Component = Component.text("You need to create a game first", NamedTextColor.RED),
	val gameAlreadyCreated: Component = Component.text("The game has already been created", NamedTextColor.RED),
	val gameAlreadyStarted: Component = Component.text("The game has already been started", NamedTextColor.RED),
	val gameCreated: Component = Component.text("Created game with theme of %theme%", NamedTextColor.GREEN),
	val gameStarted: Component = Component.text("You started the game", NamedTextColor.GREEN),
	val gameCancelled: Component = Component.text("You cancelled the game", NamedTextColor.GREEN),
	val gameNotInBuildingPhase: Component = Component.text("The game isn't in the building phase", NamedTextColor.RED),
	val buildPhaseSkipped: Component = Component.text("The build phase has been skipped", NamedTextColor.GREEN),
	val buildPhaseSkippedAnnouncement: Component = Component.text("An admin has skipped to judging", NamedTextColor.YELLOW),

	val buildAreaCreated: Component = Component.text("Created build area", NamedTextColor.GREEN),
	val buildAreaDeleted: Component = Component.text("You deleted the build area", NamedTextColor.GREEN),
	val listBuildAreas: Component = Component.text("There are %areas% areas"),
	val locationNotProvided: Component = Component.text("Please provide a location", NamedTextColor.RED),
	val locationNotBuildArea: Component = Component.text("This location is not in a build area.", NamedTextColor.RED),

	val themeSet: Component = Component.text("Set the theme to %theme%", NamedTextColor.GREEN),
	val themeNotValid: Component = Component.text("Not a valid theme", NamedTextColor.RED),

	val superBadVote: Component = Component.text("You voted SUPER BAD", NamedTextColor.RED),
	val badVote: Component = Component.text("You voted BAD", NamedTextColor.GOLD),
	val goodVote: Component = Component.text("You voted GOOD", NamedTextColor.DARK_GREEN),
	val superGoodVote: Component = Component.text("You voted SUPER GOOD", NamedTextColor.GREEN),

	val gameCancelledTitle: Title = Title.title(
		Component.text("Game Cancelled", NamedTextColor.RED),
		Component.text("The game has been cancelled by an admin", NamedTextColor.WHITE)
	)
) {
	companion object {
		fun Component.placeholder(id: String, value: Component) : Component {
			return replaceText(
				TextReplacementConfig
					.builder()
					.matchLiteral("%$id%")
					.replacement(value)
					.build()
			)
		}

		fun Component.placeholder(id: String, value: Any): Component = placeholder(id, Component.text(value.toString()))
	}
}