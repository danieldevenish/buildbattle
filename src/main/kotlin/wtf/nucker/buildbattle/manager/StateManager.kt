package wtf.nucker.buildbattle.manager

import com.simplymerlin.fsmchamp.StateSeries
import wtf.nucker.buildbattle.config.MessageConfig
import wtf.nucker.buildbattle.state.DormantState

class StateManager(private val messages: MessageConfig) : StateSeries() {

	val currentState
		get() = states[current]

	init {
		add(DormantState(false, messages))

		start()
	}


	override fun onUpdate() {
		super.onUpdate()
		if(current + 1 > states.size - 1) {
			add(DormantState(true, messages))
		}
	}

	override fun onEnd() {
		super.onEnd()
	}

}