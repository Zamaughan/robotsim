package api

import observer.Observer

/**
 * Gradient-ascent program for the Temperature Gradient environment, using only a single
 * temperature reading at the robot's center (no directional/bearing sensor).
 *
 * The strategy is "run and tumble" (the same reactive idea bacteria use to climb a chemical
 * gradient with no directional sense): drive straight as long as the temperature isn't dropping
 * from one tick to the next; the moment it drops, that means the last bit of motion took us the
 * wrong way, so flip the turn bias and spin briefly before trying straight again. Over many
 * ticks this biases the path up the gradient without ever needing to know *which way* is hotter
 * in advance.
 *
 * A separate subscription to the collision sensor overrides this with an escape maneuver: on the
 * rising edge of a collision, spin away (flipping bias) for a fixed number of ticks before
 * resuming normal gradient-following. Turning in place always has zero linear velocity, so it
 * can't itself cause a new collision — it's a safe way to break contact with an obstacle.
 */
class HeatSeekerProgram : AbstractRobotProgram() {

    override val name = "Heat Seeker"

    private val driveSpeed = 110.0
    private val turnSpeed = 80.0
    private val escapeDurationTicks = 40

    private var previousTemperature: Double? = null
    private var turnBias = 1.0
    private var escapeTicksRemaining = 0
    private var colliding = false

    override fun onStart(robot: RobotApi) {
        previousTemperature = null
        turnBias = 1.0
        escapeTicksRemaining = 0
        colliding = false

        track(robot.sensors.collision, Observer { hit -> onCollision(hit) })
        track(robot.sensors.temperature, Observer { t -> react(t) })
    }

    private fun onCollision(hit: Boolean) {
        if (hit && !colliding) {
            escapeTicksRemaining = escapeDurationTicks
            turnBias = -turnBias
        }
        colliding = hit
    }

    private fun react(currentTemperature: Double) {
        if (escapeTicksRemaining > 0) {
            escapeTicksRemaining--
            steer()
            return
        }

        val previous = previousTemperature
        previousTemperature = currentTemperature

        if (previous != null && currentTemperature < previous) {
            turnBias = -turnBias
            steer()
        } else {
            drive(driveSpeed, driveSpeed)
        }
    }

    private fun steer() {
        if (turnBias > 0) drive(turnSpeed, -turnSpeed) else drive(-turnSpeed, turnSpeed)
    }
}
