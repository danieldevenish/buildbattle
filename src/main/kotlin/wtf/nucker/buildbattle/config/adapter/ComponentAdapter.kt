package wtf.nucker.buildbattle.config.adapter

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.spongepowered.configurate.ConfigurationNode
import java.lang.reflect.Type

class ComponentAdapter : Adapter<Component> {

	private companion object {
		val MM = MiniMessage.miniMessage()
	}

	override val type: Class<Component> = Component::class.java

	override fun deserialize(type: Type, node: ConfigurationNode): Component? {
		if(node.isNull) return null
		return MM.deserialize(node.string!!)
	}

	override fun serialize(type: Type, component: Component?, node: ConfigurationNode) {
		if(component == null) {
			node.raw(null)
			return
		}
		node.node(MM.serialize(component))
	}
}