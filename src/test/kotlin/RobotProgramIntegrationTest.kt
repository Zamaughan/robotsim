import api.BallFinderProgram
import api.DefaultRobotApi
import api.HeatSeekerProgram
import api.LineFollowerProgram
import command.CommandInvoker
import environment.LineMazeEnvironment
import environment.ObstacleCourseEnvironment
import environment.TemperatureGradientEnvironment
import sim.Simulation
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * End-to-end tests: drive each registered [api.RobotProgram] against a real [Simulation] (no
 * JavaFX UI involved — just repeated `step(dt)` calls, the same thing the app's AnimationTimer
 * does every frame) and check that the matching environment's objective is eventually met.
 *
 * These run at a fixed 60fps timestep for a generous tick budget. If one of these ever starts
 * failing after a behavior tweak, the assertion message includes the final objective status,
 * which is usually enough to tell you what the robot was doing when it ran out of ticks.
 */
class RobotProgramIntegrationTest {

    private val dt = 1.0 / 60.0

    @Test
    fun `line follower reaches the end of the line maze`() {
        val simulation = Simulation(LineMazeEnvironment())
        val api = DefaultRobotApi(CommandInvoker(), { simulation.robot }, { simulation.robot })
        val program = LineFollowerProgram()

        program.startProgram(api)
        val reached = runUntilObjectiveMet(simulation, maxTicks = 5_400) // 90s simulated
        program.stopProgram(api)

        assertTrue(reached, "line follower never reached the end — final status: ${simulation.objectiveStatus()}")
    }

    @Test
    fun `heat seeker reaches the hot spot`() {
        val simulation = Simulation(TemperatureGradientEnvironment())
        val api = DefaultRobotApi(CommandInvoker(), { simulation.robot }, { simulation.robot })
        val program = HeatSeekerProgram()

        program.startProgram(api)
        val reached = runUntilObjectiveMet(simulation, maxTicks = 7_200) // 120s simulated
        program.stopProgram(api)

        assertTrue(reached, "heat seeker never reached the hot spot — final status: ${simulation.objectiveStatus()}")
    }

    @Test
    fun `ball finder touches the red ball`() {
        val simulation = Simulation(ObstacleCourseEnvironment())
        val api = DefaultRobotApi(CommandInvoker(), { simulation.robot }, { simulation.robot })
        val program = BallFinderProgram()

        program.startProgram(api)
        val reached = runUntilObjectiveMet(simulation, maxTicks = 10_800) // 180s simulated
        program.stopProgram(api)

        assertTrue(reached, "ball finder never reached the ball — final status: ${simulation.objectiveStatus()}")
    }

    /** Steps [simulation] up to [maxTicks] times, stopping early once the objective is met. */
    private fun runUntilObjectiveMet(simulation: Simulation, maxTicks: Int): Boolean {
        repeat(maxTicks) {
            simulation.step(dt)
            if (isObjectiveMet(simulation.objectiveStatus())) return true
        }
        return false
    }

    private fun isObjectiveMet(status: String): Boolean =
        status.contains("\uD83C\uDF89") || status.contains("\uD83D\uDD25") // 🎉 or 🔥
}
