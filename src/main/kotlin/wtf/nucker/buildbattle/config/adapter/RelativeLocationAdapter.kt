package wtf.nucker.buildbattle.config.adapter

import org.spongepowered.configurate.ConfigurationNode
import wtf.nucker.buildbattle.manager.AreaManager
import java.lang.reflect.Type

class RelativeLocationAdapter: Adapter<AreaManager.RelativeLocation> {

	override val type: Class<AreaManager.RelativeLocation> = AreaManager.RelativeLocation::class.java

	override fun deserialize(type: Type, node: ConfigurationNode): AreaManager.RelativeLocation? {
		if(node.isNull) return null

		check(!node.node("x").isNull)
		check(!node.node("y").isNull)
		check(!node.node("z").isNull)

		val x = node.node("x").double
		val y = node.node("y").double
		val z = node.node("z").double

		return AreaManager.RelativeLocation(x, y, z)
	}

	override fun serialize(type: Type, location: AreaManager.RelativeLocation?, node: ConfigurationNode) {
		if(location == null) {
			node.raw(null)
			return
		}

		node.node("x").set(location.x)
		node.node("y").set(location.y)
		node.node("z").set(location.z)
	}


}