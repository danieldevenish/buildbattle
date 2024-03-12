package wtf.nucker.buildbattle.state.api

import com.simplymerlin.fsmchamp.State
import org.bukkit.Bukkit
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.plugin.EventExecutor
import kotlin.reflect.KClass

interface BukkitListener<T : State> {
	val state: T

	private data class ListenerRegistration(val listener: Listener, val eventType: Class<out Event>)
	private val registeredListeners: MutableList<ListenerRegistration>
		get() = mutableListOf()


	fun <T : Event> registerListener(
		eventType: KClass<T>,
		priority: EventPriority = EventPriority.NORMAL,
		eventExecutor: (T) -> Unit
	) {
		val listener = object : Listener {}
		val registration = ListenerRegistration(listener, eventType.java)

		registeredListeners.add(registration)

		val executor = EventExecutor { _, event ->
			@Suppress("UNCHECKED_CAST")
			if(state.started && !state.ended && !state.frozen) {
				eventExecutor(event as T)
			}
		}

		Bukkit.getPluginManager().registerEvent(
			eventType.java,
			listener,
			priority,
			executor,
			Bukkit.getPluginManager().plugins.first()
		)
	}

	fun <T> cancelEvent(
		eventType: KClass<T>,
		priority: EventPriority = EventPriority.NORMAL,
		condition: (T) -> Boolean = { true }
	) where T : Event, T : Cancellable {
		registerListener(eventType, priority) {
			it.isCancelled = condition(it)
		}
	}
}