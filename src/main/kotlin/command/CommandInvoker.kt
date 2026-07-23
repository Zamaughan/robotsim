package command

/**
 * The Invoker. It runs commands and keeps an undo/redo history: [run] executes and pushes onto
 * the undo stack (clearing any redo history, since a new action invalidates it); [undo] pops the
 * undo stack, reverses it, and pushes it onto the redo stack; [redo] does the mirror image.
 */
class CommandInvoker {
    private val undoStack = ArrayDeque<Command>()
    private val redoStack = ArrayDeque<Command>()

    fun run(command: Command) {
        command.execute()
        undoStack.addLast(command)
        // A fresh action invalidates whatever redo history existed — you can't redo your way
        // back to a future that a new command just overwrote.
        redoStack.clear()
    }

    fun undo() {
        val command = undoStack.removeLastOrNull() ?: return
        command.undo()
        redoStack.addLast(command)
    }

    fun redo() {
        val command = redoStack.removeLastOrNull() ?: return
        command.execute()
        undoStack.addLast(command)
    }

    fun canUndo() = undoStack.isNotEmpty()
    fun canRedo() = redoStack.isNotEmpty()
}
