package observer

import javafx.scene.control.Label

/**
 * A small, reusable concrete [Observer]: on every update it writes a formatted string into a
 * JavaFX [Label]. This is the "consumer" side of the Observer pattern for telemetry — one
 * instance per sensor readout, each knowing only how to format its own value type [T].
 *
 * [format] defaults to `toString()` but callers typically supply something more readable, e.g.
 * `LabelObserver(sonarLabel) { d -> "${d.roundToInt()} units" }`.
 */
class LabelObserver<T>(
    private val label: Label,
    private val format: (T) -> String = { it.toString() },
) : Observer<T> {

    override fun onUpdate(value: T) {
        label.text = format(value)
    }
}
