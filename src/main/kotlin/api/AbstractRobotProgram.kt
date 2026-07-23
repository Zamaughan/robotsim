package api

import command.SetTrackVelocitiesCommand
import observer.Observer
import sensor.Sensor

/**
 * Template Method base for [RobotProgram]s. It owns the two bits of bookkeeping every program
 * needs regardless of what it's trying to do:
 *
 *  - **Subscription cleanup.** Call [track] instead of `sensor.subscribe(...)` directly; every
 *    tracked subscription is automatically unsubscribed in [stopProgram], so a subclass can't
 *    forget and leak an observer onto a sensor that keeps notifying after the program stops.
 *  - **De-duplicated driving.** Call [drive] instead of `api.perform(...)` directly; it only
 *    issues a new [SetTrackVelocitiesCommand] when the requested velocities actually differ from
 *    the last ones commanded. Sensors notify every tick, so a naive "perform on every callback"
 *    program would push a near-identical command onto the undo history dozens of times a second.
 *
 * Subclasses implement [onStart] (subscribe to whatever sensors they need via [track], using
 * [drive] in the observer callbacks) and, if they have extra cleanup beyond stopping the robot,
 * [onStop].
 */
abstract class AbstractRobotProgram : RobotProgram {

    protected lateinit var api: RobotApi
        private set

    private val unsubscribers = mutableListOf<() -> Unit>()
    private var lastLeft: Double? = null
    private var lastRight: Double? = null

    final override fun startProgram(robot: RobotApi) {
        api = robot
        lastLeft = null
        lastRight = null
        onStart(robot)
    }

    final override fun stopProgram(robot: RobotApi) {
        unsubscribers.forEach { it() }
        unsubscribers.clear()
        drive(0.0, 0.0)
        onStop(robot)
    }

    /** Subscribe to sensors (via [track]) and start driving (via [drive]). */
    protected abstract fun onStart(robot: RobotApi)

    /** Extra cleanup beyond unsubscribing and stopping the robot. Default: nothing. */
    protected open fun onStop(robot: RobotApi) {}

    /** Subscribe [observer] to [sensor] and remember how to unsubscribe it on stop. */
    protected fun <T> track(sensor: Sensor<T>, observer: Observer<T>) {
        sensor.subscribe(observer)
        unsubscribers += { sensor.unsubscribe(observer) }
    }

    /** Perform a [SetTrackVelocitiesCommand] for (left, right) — but only if it actually changed. */
    protected fun drive(left: Double, right: Double) {
        if (left != lastLeft || right != lastRight) {
            api.perform(SetTrackVelocitiesCommand(api.actuator, left, right))
            lastLeft = left
            lastRight = right
        }
    }
}
