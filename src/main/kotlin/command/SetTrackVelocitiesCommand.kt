package command

/**
 * Sets both track velocities to the given [left]/[right] values. This is the one primitive
 * "drive" command in the app: manual buttons/keys and every [api.RobotProgram] all build one of
 * these (with different velocities) and run it through [api.RobotApi.perform].
 *
 * The companion factories give call sites semantic names (`forward`, `turnLeft`, ...) that
 * mirror the classic skid-steer command → velocity mapping, without needing a separate class
 * per verb — they all reduce to "set these two track velocities."
 */
class SetTrackVelocitiesCommand(
    actuator: RobotActuator,
    left: Double,
    right: Double,
) : AbstractRobotCommand(actuator) {

    override val targetLeft: Double = left
    override val targetRight: Double = right

    companion object {
        fun forward(actuator: RobotActuator, speed: Double) =
            SetTrackVelocitiesCommand(actuator, speed, speed)

        fun backward(actuator: RobotActuator, speed: Double) =
            SetTrackVelocitiesCommand(actuator, -speed, -speed)

        // Sign convention verified against the kinematics (omega = (vR - vL) / trackWidth) and
        // cross-checked against ControlPanel's already-wired "◄ Left" button, which commands
        // (+turn, -turn) and is the ground truth for what a visual left turn is.

        /** Spin left in place: left track advances, right track reverses. */
        fun turnLeft(actuator: RobotActuator, turnSpeed: Double) =
            SetTrackVelocitiesCommand(actuator, turnSpeed, -turnSpeed)

        /** Spin right in place: left track reverses, right track advances. */
        fun turnRight(actuator: RobotActuator, turnSpeed: Double) =
            SetTrackVelocitiesCommand(actuator, -turnSpeed, turnSpeed)

        fun stop(actuator: RobotActuator) =
            SetTrackVelocitiesCommand(actuator, 0.0, 0.0)
    }
}
