package command

/**
 * A composite of several [Command]s that execute/undo as a single undoable unit — one entry on
 * the invoker's history stack instead of several. [execute] runs the sub-commands in order;
 * [undo] reverses them in the opposite order, mirroring how you'd unwind a sequence of actions.
 *
 * Not required by any single button or program, but genuinely useful for grouping a multi-step
 * maneuver (e.g. "back up, then turn") into one undo step, and demonstrates that [Command]
 * implementations can be composed, not just built directly against [RobotActuator].
 */
class CompositeCommand(
    private val commands: List<Command>,
) : Command {

    override fun execute() {
        commands.forEach { it.execute() }
    }

    override fun undo() {
        commands.asReversed().forEach { it.undo() }
    }
}
