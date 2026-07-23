package ui

import javafx.geometry.Insets
import javafx.scene.control.Label
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import kotlin.math.roundToInt
import model.Robot
import observer.LabelObserver
import observer.Observer

/**
 * A live readout of the sensor values — the *consumer* side of the Observer pattern.
 *
 * The layout (labels) is provided. Making it live is your job: in [bindTo] you subscribe an
 * observer to each sensor so the matching label updates when the sensor reports a reading.
 */
class TelemetryPanel : VBox(6.0) {

    private val title = styledLabel("Telemetry", 15.0, bold = true)
    private val sonar = valueLabel()
    private val temperature = valueLabel()
    private val vision = valueLabel()
    private val line = valueLabel()
    private val collision = valueLabel()

    init {
        padding = Insets(12.0)
        prefWidth = 210.0
        style = "-fx-background-color: #14171c;"
        children.addAll(
            title,
            captioned("Sonar (distance)", sonar),
            captioned("Temperature", temperature),
            captioned("Vision (color)", vision),
            captioned("Line L / C / R", line),
            captioned("Collision", collision),
        )
    }

    /**
     * Subscribe observers to the given robot's sensors so the labels update live. Called whenever
     * the robot is (re)created — on startup, environment change, and reset. The previous robot's
     * sensors (and their subscriber lists) are simply discarded along with that robot instance;
     * there's nothing to unsubscribe from since nothing will ever tick them again.
     */
    fun bindTo(robot: Robot) {
        // Single-value readouts: each gets its own reusable LabelObserver.
        robot.sonar.subscribe(LabelObserver(sonar) { d -> "${d.roundToInt()} units" })
        robot.temperature.subscribe(LabelObserver(temperature) { t -> "${t}°" })
        robot.vision.subscribe(LabelObserver(vision) { c -> hexOf(c) })
        robot.collision.subscribe(LabelObserver(collision) { hit -> if (hit) "BUMP" else "clear" })

        // The "Line L / C / R" readout combines three sensors into one label, so it can't be a
        // single LabelObserver (which only ever sees one sensor's value). Instead, three small
        // observers share closure state and re-render the combined string whenever any of them
        // fires — the same "cache each value, recompute on any update" approach a RobotProgram
        // uses when it needs several sensors at once.
        var left = false
        var center = false
        var right = false
        fun renderLine() {
            line.text = "${dot(left)}  ${dot(center)}  ${dot(right)}"
        }
        robot.lineLeft.subscribe(Observer { v -> left = v; renderLine() })
        robot.lineCenter.subscribe(Observer { v -> center = v; renderLine() })
        robot.lineRight.subscribe(Observer { v -> right = v; renderLine() })
    }

    private fun dot(onLine: Boolean) = if (onLine) "\u25CF" else "\u25CB" // filled / hollow circle

    private fun hexOf(c: Color): String =
        "#%02X%02X%02X".format((c.red * 255).roundToInt(), (c.green * 255).roundToInt(), (c.blue * 255).roundToInt())

    private fun captioned(caption: String, value: Label): VBox =
        VBox(2.0, styledLabel(caption, 11.0, color = "#8b949e"), value)

    private fun valueLabel() = styledLabel("—", 18.0, bold = true)

    private fun styledLabel(text: String, size: Double, bold: Boolean = false, color: String = "#e6edf3"): Label =
        Label(text).apply {
            style = "-fx-font-size: ${size}px; -fx-text-fill: $color;" +
                if (bold) " -fx-font-weight: bold;" else ""
        }
}
