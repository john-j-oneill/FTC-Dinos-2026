package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

/*
 * Launcher flywheel gains and setpoint, editable live from FTC Dashboard's Configuration panel
 * (group "Launcher") while an OpMode runs. DriveTrain reads these every loop, so an edit takes
 * effect on the next loop with no redeploy.
 *
 * The fields are public static and NOT final: Dashboard can only edit non-final fields.
 * Edits made in the Dashboard are lost when the app restarts. When you find good values,
 * type them in here so they stick.
 *
 * Without the Dashboard (at events), these are just the values the robot uses.
 */
@Config("Launcher")
public final class LauncherTuning {

    private LauncherTuning() {
        // Not instantiable: this class only holds tunable values.
    }

    // Velocity PIDF for the launch motor (REV hub units; F is applied to the target velocity).
    public static double P = 20;
    public static double I = 0.1;
    public static double D = 0;
    public static double F = 14;

    /**
     * Launch speed in ticks per second when the operator isn't using the right trigger, before
     * the operator's D-pad adjustment (see AdjustableNumbers).
     */
    public static double DEFAULT_VELOCITY = 1180;

    /** How much one operator D-pad press changes the launch speed (INIT or match), in ticks/sec. */
    public static double ADJUST_STEP = 20;

    /** Largest D-pad adjustment allowed either way, in ticks/sec. */
    public static double ADJUST_MAX = 200;
}
