import command.Command
import command.CommandInvoker
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class RecordingCommand(private val name: String, private val log: MutableList<String>) : Command {
    override fun execute() { log.add("execute $name") }
    override fun undo() { log.add("undo $name") }
}

class CommandInvokerTest {

    @Test
    fun `run executes the command immediately and makes it undoable`() {
        val invoker = CommandInvoker()
        val log = mutableListOf<String>()

        invoker.run(RecordingCommand("a", log))

        assertEquals(listOf("execute a"), log)
        assertTrue(invoker.canUndo())
        assertFalse(invoker.canRedo())
    }

    @Test
    fun `undo reverses the last command and makes it redoable`() {
        val invoker = CommandInvoker()
        val log = mutableListOf<String>()
        invoker.run(RecordingCommand("a", log))

        invoker.undo()

        assertEquals(listOf("execute a", "undo a"), log)
        assertFalse(invoker.canUndo())
        assertTrue(invoker.canRedo())
    }

    @Test
    fun `redo re-executes the command and makes it undoable again`() {
        val invoker = CommandInvoker()
        val log = mutableListOf<String>()
        invoker.run(RecordingCommand("a", log))
        invoker.undo()

        invoker.redo()

        assertEquals(listOf("execute a", "undo a", "execute a"), log)
        assertTrue(invoker.canUndo())
        assertFalse(invoker.canRedo())
    }

    @Test
    fun `undo on an empty history is a no-op`() {
        val invoker = CommandInvoker()

        invoker.undo() // must not throw

        assertFalse(invoker.canUndo())
        assertFalse(invoker.canRedo())
    }

    @Test
    fun `redo on an empty history is a no-op`() {
        val invoker = CommandInvoker()

        invoker.redo() // must not throw

        assertFalse(invoker.canUndo())
        assertFalse(invoker.canRedo())
    }

    @Test
    fun `running a new command clears any pending redo history`() {
        val invoker = CommandInvoker()
        val log = mutableListOf<String>()
        invoker.run(RecordingCommand("a", log))
        invoker.undo()
        assertTrue(invoker.canRedo())

        invoker.run(RecordingCommand("b", log))

        assertFalse(invoker.canRedo(), "a fresh action should invalidate stale redo history")
    }

    @Test
    fun `multiple commands undo and redo in last-in-first-out order`() {
        val invoker = CommandInvoker()
        val log = mutableListOf<String>()

        invoker.run(RecordingCommand("a", log))
        invoker.run(RecordingCommand("b", log))
        invoker.undo() // undoes b
        invoker.undo() // undoes a
        invoker.redo() // re-executes a
        invoker.redo() // re-executes b

        assertEquals(
            listOf(
                "execute a", "execute b",
                "undo b", "undo a",
                "execute a", "execute b",
            ),
            log,
        )
    }
}
