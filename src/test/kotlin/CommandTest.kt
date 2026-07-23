import command.Command
import command.CompositeCommand
import command.RobotActuator
import command.SetTrackVelocitiesCommand
import kotlin.test.Test
import kotlin.test.assertEquals

/** A bare-bones [RobotActuator] for testing commands without needing a real [model.Robot]. */
private class FakeActuator(
    override var leftTrackVelocity: Double = 0.0,
    override var rightTrackVelocity: Double = 0.0,
) : RobotActuator {
    override fun setTrackVelocities(left: Double, right: Double) {
        leftTrackVelocity = left
        rightTrackVelocity = right
    }
}

private class LoggingCommand(private val name: String, private val log: MutableList<String>) : Command {
    override fun execute() { log.add("execute $name") }
    override fun undo() { log.add("undo $name") }
}

class CommandTest {

    @Test
    fun `execute sets the actuator's track velocities`() {
        val actuator = FakeActuator()

        SetTrackVelocitiesCommand(actuator, 50.0, -30.0).execute()

        assertEquals(50.0, actuator.leftTrackVelocity)
        assertEquals(-30.0, actuator.rightTrackVelocity)
    }

    @Test
    fun `undo restores the velocities that were in effect before execute`() {
        val actuator = FakeActuator(leftTrackVelocity = 10.0, rightTrackVelocity = 20.0)
        val command = SetTrackVelocitiesCommand(actuator, 100.0, 100.0)

        command.execute()
        command.undo()

        assertEquals(10.0, actuator.leftTrackVelocity)
        assertEquals(20.0, actuator.rightTrackVelocity)
    }

    @Test
    fun `a second execute-undo cycle restores the velocities from just before it, not the original`() {
        val actuator = FakeActuator(leftTrackVelocity = 10.0, rightTrackVelocity = 10.0)
        val first = SetTrackVelocitiesCommand(actuator, 50.0, 50.0)
        val second = SetTrackVelocitiesCommand(actuator, 90.0, 90.0)

        first.execute()  // actuator: 10,10 -> 50,50
        second.execute() // actuator: 50,50 -> 90,90
        second.undo()     // actuator: 90,90 -> 50,50 (what it was just before `second` ran)

        assertEquals(50.0, actuator.leftTrackVelocity)
        assertEquals(50.0, actuator.rightTrackVelocity)
    }

    @Test
    fun `factory helpers produce the documented velocity pairs`() {
        val actuator = FakeActuator()

        SetTrackVelocitiesCommand.forward(actuator, 80.0).execute()
        assertEquals(80.0, actuator.leftTrackVelocity)
        assertEquals(80.0, actuator.rightTrackVelocity)

        SetTrackVelocitiesCommand.backward(actuator, 80.0).execute()
        assertEquals(-80.0, actuator.leftTrackVelocity)
        assertEquals(-80.0, actuator.rightTrackVelocity)

        SetTrackVelocitiesCommand.turnLeft(actuator, 50.0).execute()
        assertEquals(50.0, actuator.leftTrackVelocity)
        assertEquals(-50.0, actuator.rightTrackVelocity)

        SetTrackVelocitiesCommand.turnRight(actuator, 50.0).execute()
        assertEquals(-50.0, actuator.leftTrackVelocity)
        assertEquals(50.0, actuator.rightTrackVelocity)

        SetTrackVelocitiesCommand.stop(actuator).execute()
        assertEquals(0.0, actuator.leftTrackVelocity)
        assertEquals(0.0, actuator.rightTrackVelocity)
    }

    @Test
    fun `CompositeCommand executes sub-commands in order and undoes them in reverse order`() {
        val log = mutableListOf<String>()
        val composite = CompositeCommand(listOf(LoggingCommand("a", log), LoggingCommand("b", log)))

        composite.execute()
        assertEquals(listOf("execute a", "execute b"), log)

        log.clear()
        composite.undo()
        assertEquals(listOf("undo b", "undo a"), log)
    }
}
