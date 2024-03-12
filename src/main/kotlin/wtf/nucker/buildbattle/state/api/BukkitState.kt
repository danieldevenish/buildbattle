package wtf.nucker.buildbattle.state.api

import com.simplymerlin.fsmchamp.State

abstract class BukkitState : State(), BukkitListener<BukkitState> {

	override val state: BukkitState
		get() = this
}