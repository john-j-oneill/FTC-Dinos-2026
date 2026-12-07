package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/*
 * Numbers the operator can adjust on the fly with gamepad2's D-pad, without reprogramming.
 *
 * They live in static fields, so they stay in memory from one OpMode to the next while the
 * Robot Controller app keeps running. That is how an adjustment made during AUTO INIT carries
 * into TeleOp. Restarting the app or power-cycling the robot puts them back to zero.
 *
 * Lifecycle, all handled by InitInfo.waitForStart() so OpModes don't have to remember:
 *   - AUTO INIT starts a new match: every adjustment resets to zero.
 *   - Any INIT (auto or TeleOp): the operator can adjust; D-pad left resets to zero.
 *   - TeleOp INIT does NOT reset, so the auto-INIT adjustment carries over.
 * TeleOp OpModes also call update() every loop so the operator can keep adjusting mid-match.
 *
 * Operator controls (gamepad2): D-pad up / down = adjust, D-pad left = reset (INIT only).
 *
 * Today there is one number, the launch speed. To add another, give it a field, a getter,
 * and lines in update(), reset() and addTelemetry(). A second one would also need its own
 * buttons, since the D-pad is taken.
 */
public final class AdjustableNumbers {

    /** Operator's launch speed adjustment, in ticks/sec, added to the tuned default. */
    private static double launchAdjust = 0;

    private AdjustableNumbers() {
        // Not instantiable.
    }

    /** The launch speed to use: the tuned default plus the operator's adjustment. Ticks/sec. */
    public static double launchSetpoint() {
        return LauncherTuning.DEFAULT_VELOCITY + launchAdjust;
    }

    /** The operator's current launch adjustment, in ticks/sec. */
    public static double launchAdjust() {
        return launchAdjust;
    }

    /** Sets every adjustment back to zero. Called at AUTO INIT, i.e. the start of a match. */
    public static void reset() {
        launchAdjust = 0;
    }

    /**
     * Reads the operator's D-pad. Call on every loop of TeleOp; InitInfo calls it during INIT.
     *
     * @param inInit true during INIT, where D-pad left resets; false during the match, where
     *               it is ignored so a stray press can't wipe the adjustment
     */
    public static void update(Gamepad operator, boolean inInit) {
        if (operator.dpadUpWasPressed()) {
            launchAdjust += LauncherTuning.ADJUST_STEP;
        }
        if (operator.dpadDownWasPressed()) {
            launchAdjust -= LauncherTuning.ADJUST_STEP;
        }
        // Read every loop so the press doesn't linger and fire later, but only act in INIT.
        if (operator.dpadLeftWasPressed() && inInit) {
            reset();
        }
        double max = LauncherTuning.ADJUST_MAX;
        launchAdjust = Math.max(-max, Math.min(max, launchAdjust));
    }

    /** Lines for the INIT screen. */
    public static void addInitTelemetry(Telemetry telemetry) {
        telemetry.addLine(String.format("Launch speed: %.0f ticks/sec (%+.0f)",
                launchSetpoint(), launchAdjust));
        telemetry.addLine("    Operator: D-pad up/down adjusts, left resets to 0.");
    }

    /** One line for the match screen. */
    public static void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Launch set", "%.0f (%+.0f, gamepad2 D-pad)", launchSetpoint(), launchAdjust);
    }
}
