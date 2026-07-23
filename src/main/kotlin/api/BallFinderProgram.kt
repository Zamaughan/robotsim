package api

import javafx.scene.paint.Color
import observer.Observer

/**
 * Finds and touches the red ball in the Obstacle Course environment using only the two forward
 * single-ray sensors: [sensor.RobotSensors.sonar] (distance to the nearest obstacle/wall ahead)
 * and [sensor.RobotSensors.vision] (color of the nearest thing ahead — red when the ball itself
 * is the nearest thing along that ray, which [sensor.VisionSensor] only reports when nothing
 * solid is closer).
 *
 * Neither sensor has any bearing/angular information — they only tell you what's directly ahead —
 * so this program cycles through three phases:
 *
 *  - **Driving**: go straight until the sonar reports something close ahead, then turn away.
 *  - **Scanning**: after driving a while without seeing red, pause and spin roughly a full turn
 *    in place. Since the ball is stationary, a full rotation is guaranteed to sweep the vision
 *    ray across it at least once (unless it's currently hidden behind an obstacle from this
 *    exact spot) — this is far more reliable than hoping to bump into the right heading by luck.
 *  - **Escaping**: on an actual collision, spin away for a fixed duration, same idea as
 *    [HeatSeekerProgram].
 *
 * The instant vision reports red, that takes priority over everything else — a clear line of
 * sight through to the ball means it's safe (and fastest) to just drive straight at it.
 */
class BallFinderProgram : AbstractRobotProgram() {

    override val name = "Ball Finder"

    private val driveSpeed = 100.0
    private val turnSpeed = 75.0
    private val safeDistance = 70.0
    private val escapeDurationTicks = 45
    private val ticksBetweenScans = 240 // ~4s @60fps of driving without seeing the ball
    private val scanDurationTicks = 75  // a bit over one full in-place rotation at turnSpeed

    private enum class Phase { DRIVING, ESCAPING, SCANNING }

    private var phase = Phase.DRIVING
    private var driveTicksSinceLastScan = 0
    private var escapeTicksRemaining = 0
    private var scanTicksRemaining = 0
    private var turnBias = 1.0
    private var sonarReading: Double? = null
    private var colliding = false

    override fun onStart(robot: RobotApi) {
        phase = Phase.DRIVING
        driveTicksSinceLastScan = 0
        escapeTicksRemaining = 0
        scanTicksRemaining = 0
        turnBias = 1.0
        sonarReading = null
        colliding = false

        track(robot.sensors.collision, Observer { hit -> onCollision(hit) })
        track(robot.sensors.sonar, Observer { d -> sonarReading = d })
        track(robot.sensors.vision, Observer { c -> react(c) })
    }

    private fun onCollision(hit: Boolean) {
        if (hit && !colliding) {
            escapeTicksRemaining = escapeDurationTicks
            turnBias = -turnBias
            phase = Phase.ESCAPING
        }
        colliding = hit
    }

    private fun react(aheadColor: Color) {
        if (isBallColor(aheadColor)) {
            // Clear line of sight to the ball beats whatever phase we were in.
            phase = Phase.DRIVING
            driveTicksSinceLastScan = 0
            drive(driveSpeed, driveSpeed)
            return
        }

        when (phase) {
            Phase.ESCAPING -> {
                steer()
                if (--escapeTicksRemaining <= 0) phase = Phase.DRIVING
            }

            Phase.SCANNING -> {
                steer()
                if (--scanTicksRemaining <= 0) {
                    phase = Phase.DRIVING
                    driveTicksSinceLastScan = 0
                }
            }

            Phase.DRIVING -> {
                val distance = sonarReading ?: Double.MAX_VALUE
                if (distance < safeDistance) {
                    turnBias = -turnBias
                    phase = Phase.ESCAPING
                    escapeTicksRemaining = escapeDurationTicks
                    steer()
                    return
                }

                driveTicksSinceLastScan++
                if (driveTicksSinceLastScan >= ticksBetweenScans) {
                    phase = Phase.SCANNING
                    scanTicksRemaining = scanDurationTicks
                    steer()
                    return
                }

                drive(driveSpeed, driveSpeed)
            }
        }
    }

    private fun steer() {
        if (turnBias > 0) drive(turnSpeed, -turnSpeed) else drive(-turnSpeed, turnSpeed)
    }

    private fun isBallColor(c: Color): Boolean = c.red > 0.6 && c.green < 0.35 && c.blue < 0.35
}
