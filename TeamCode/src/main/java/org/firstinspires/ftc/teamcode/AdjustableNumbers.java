package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.function.DoubleSupplier;

/*
 * Numbers the operator can adjust on the fly with gamepad2's D-pad, without reprogramming.
 *
 * They live in static fields, so they stay in memory from one OpMode to the next while the
 * Robot Controller app keeps running. That is how an adjustment made during AUTO INIT carries
 * into TeleOp. Restarting the app or power-cycling the robot puts them back to zero.
 *
 * Operator controls (gamepad2):
 *   During INIT:  D-pad right  = select the next number (the screen marks it with ">")
 *                 D-pad up/down = adjust the selected number
 *                 D-pad left   = reset the selected number to 0
 *   During the match: D-pad up/down always adjusts the FIRST number in the list (launch speed),
 *                 whatever was selected in INIT, since the operator can't watch the screen then.
 *
 * Lifecycle, all handled by InitInfo.waitForStart() so OpModes don't have to remember:
 *   - AUTO INIT starts a new match: every adjustment resets to zero.
 *   - TeleOp INIT does NOT reset, so the auto-INIT adjustments carry over.
 * TeleOp OpModes also call update(gamepad2, false) every loop for the mid-match adjustment.
 *
 * To add a number: declare it like LAUNCH_SPEED below, add it to ALL, and use its value() where
 * the robot needs it. Nothing else changes.
 */
public final class AdjustableNumbers {

    /** One adjustable number: a tuned base value plus the operator's adjustment. */
    public static final class Adjustable {
        private final String name;
        private final String units;
        private final DoubleSupplier base;
        private final DoubleSupplier step;
        private final DoubleSupplier maxAdjust;
        private double adjust = 0;

        /**
         * @param base      the tuned value before adjustment, read fresh each time so Dashboard
         *                  edits apply
         * @param step      how much one D-pad press changes it
         * @param maxAdjust the largest adjustment allowed either way
         */
        public Adjustable(String name, String units,
                          DoubleSupplier base, DoubleSupplier step, DoubleSupplier maxAdjust) {
            this.name = name;
            this.units = units;
            this.base = base;
            this.step = step;
            this.maxAdjust = maxAdjust;
        }

        /** The value to use: base plus the operator's adjustment. */
        public double value() {
            return base.getAsDouble() + adjust;
        }

        /** The operator's current adjustment. */
        public double adjust() {
            return adjust;
        }

        private void nudge(int direction) {
            double max = maxAdjust.getAsDouble();
            adjust = Math.max(-max, Math.min(max, adjust + direction * step.getAsDouble()));
        }

        private String describe() {
            return String.format("%s: %.0f %s (%+.0f)", name, value(), units, adjust);
        }
    }

    // ---------------------------------------------------------------------------------------
    // The numbers. The first one is what the D-pad adjusts during the match.
    // ---------------------------------------------------------------------------------------

    /** Launcher flywheel speed. Base and step sizes are in LauncherTuning. */
    public static final Adjustable LAUNCH_SPEED = new Adjustable(
            "Launch speed", "ticks/sec",
            () -> LauncherTuning.DEFAULT_VELOCITY,
            () -> LauncherTuning.ADJUST_STEP,
            () -> LauncherTuning.ADJUST_MAX);

    private static final Adjustable[] ALL = {
            LAUNCH_SPEED,
    };

    /** Which number the D-pad adjusts during INIT. */
    private static int selected = 0;

    private AdjustableNumbers() {
        // Not instantiable.
    }

    /** Sets every adjustment back to zero. Called at AUTO INIT, i.e. the start of a match. */
    public static void reset() {
        for (Adjustable number : ALL) {
            number.adjust = 0;
        }
        selected = 0;
    }

    /** True if any number has a nonzero adjustment. */
    public static boolean anyAdjusted() {
        for (Adjustable number : ALL) {
            if (number.adjust != 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Reads the operator's D-pad. Call on every loop of TeleOp; InitInfo calls it during INIT.
     *
     * @param inInit true during INIT (select, adjust and reset); false during the match (only
     *               up/down, on the first number)
     */
    public static void update(Gamepad operator, boolean inInit) {
        // Read every button every loop so a press doesn't linger and fire later.
        boolean up = operator.dpadUpWasPressed();
        boolean down = operator.dpadDownWasPressed();
        boolean right = operator.dpadRightWasPressed();
        boolean left = operator.dpadLeftWasPressed();

        Adjustable target = inInit ? ALL[selected] : ALL[0];
        if (up) {
            target.nudge(+1);
        }
        if (down) {
            target.nudge(-1);
        }
        if (inInit && right) {
            selected = (selected + 1) % ALL.length;
        }
        if (inInit && left) {
            target.adjust = 0;
        }
    }

    /** Lines for the INIT screen: every number, with the selected one marked. */
    public static void addInitTelemetry(Telemetry telemetry) {
        for (int i = 0; i < ALL.length; i++) {
            telemetry.addLine((i == selected ? "> " : "  ") + ALL[i].describe());
        }
        telemetry.addLine("    Operator D-pad: up/down adjust, right = next, left = reset");
    }

    /** Lines for the match screen. */
    public static void addTelemetry(Telemetry telemetry) {
        for (Adjustable number : ALL) {
            telemetry.addLine(number.describe());
        }
    }
}
