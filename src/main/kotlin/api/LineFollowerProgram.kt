package api

import observer.Observer

/**
 * Classic three-sensor line follower for the Line Maze environment.
 *
 * The robot mounts [sensor.RobotSensors.lineLeft] / [lineCenter] / [lineRight] across its front.
 * Each tick, all three fire (they're on the same robot, updated together), so this program caches
 * the latest boolean from each and recomputes steering whenever any one of them updates:
 *
 *  - center on the line            → drive straight
 *  - only the left sensor is lit   → the line is to our left, so steer left to recenter
 *  - only the right sensor is lit  → steer right to recenter
 *  - none are lit (corner/lost)    → spin toward whichever side we were last correcting toward,
 *                                     to sweep back onto the line
 */
class LineFollowerProgram : AbstractRobotProgram() {

    override val name = "Line Follower"

    private val driveSpeed = 85.0
    private val turnSpeed = 65.0

    private var onLeft = false
    private var onCenter = false
    private var onRight = false

    // +1 = we were last steering right, -1 = last steering left. Used as the search direction
    // when the line disappears entirely (e.g. mid-corner).
    private var searchDirection = 1.0

    override fun onStart(robot: RobotApi) {
        onLeft = false
        onCenter = false
        onRight = false
        searchDirection = 1.0

        track(robot.sensors.lineLeft, Observer { v -> onLeft = v; react() })
        track(robot.sensors.lineCenter, Observer { v -> onCenter = v; react() })
        track(robot.sensors.lineRight, Observer { v -> onRight = v; react() })
    }

    private fun react() {
        when {
            onCenter -> drive(driveSpeed, driveSpeed)

            onLeft && !onRight -> {
                searchDirection = -1.0
                drive(turnSpeed, -turnSpeed) // spin left (verified: (+turn, -turn) = left, see SetTrackVelocitiesCommand)
            }

            onRight && !onLeft -> {
                searchDirection = 1.0
                drive(-turnSpeed, turnSpeed) // spin right
            }

            else -> {
                // Line lost (or both outer sensors lit at a wide junction with center clear) —
                // sweep in the direction we were last correcting toward to reacquire it.
                if (searchDirection > 0) drive(-turnSpeed, turnSpeed) else drive(turnSpeed, -turnSpeed)
            }
        }
    }
}
