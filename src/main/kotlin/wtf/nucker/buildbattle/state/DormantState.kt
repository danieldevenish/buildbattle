package wtf.nucker.buildbattle.state

import com.simplymerlin.fsmchamp.State
import net.kyori.adventure.audience.Audience
import org.bukkit.Bukkit
import wtf.nucker.buildbattle.config.MessageConfig

class DormantState(private val cancelled: Boolean = false, private val messages: MessageConfig): State() {
	override var time: Int = 10

	private val globalAudience
		get() = Audience.audience(Bukkit.getOnlinePlayers().asIterable())

	override fun onStart() {
		if(cancelled) {

		}
	}

	override fun onUpdate() {
		time = 10
	}

	override fun onEnd() {
	}
}