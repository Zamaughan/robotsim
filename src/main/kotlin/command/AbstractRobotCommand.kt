package command

/**
 * Template Method base for every command that drives the robot by setting track velocities.
 *
 * Subclasses only declare *what* velocities the action wants ([targetLeft], [targetRight]);
 * this base class owns *how* undo works for all of them: [execute] snapshots the actuator's
 * current velocities before applying the new ones, and [undo] restores that snapshot. Both are
 * `final` so a subclass can't accidentally break the undo contract.
 */
abstract class AbstractRobotCommand(
    protected val actuator: RobotActuator,
) : Command {

    private var previousLeft: Double = 0.0
    private var previousRight: Double = 0.0

    protected abstract val targetLeft: Double
    protected abstract val targetRight: Double

    final override fun execute() {
        previousLeft = actuator.leftTrackVelocity
        previousRight = actuator.rightTrackVelocity
        actuator.setTrackVelocities(targetLeft, targetRight)
    }

    final override fun undo() {
        actuator.setTrackVelocities(previousLeft, previousRight)
    }
}
