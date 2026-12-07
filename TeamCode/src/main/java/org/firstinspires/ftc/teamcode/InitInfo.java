package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;
import java.util.List;

/*
 * Pre-match checks shown on the Driver Station while an OpMode sits in INIT.
 *
 * Every OpMode calls InitInfo.waitForStart(this, gamepadsNeeded) in place of waitForStart().
 * Until START is pressed, the screen refreshes several times a second with:
 *   - the operator's adjustable numbers (see AdjustableNumbers)
 *   - problems first, loudly (missing controller, low battery, Dashboard enabled)
 *   - then the things that are fine
 * so the drive team can fix things in the moment, e.g. plug in a controller and watch the
 * warning disappear.
 *
 * To add a check: write a method like checkBattery() below and call it from addChecks().
 */
public final class InitInfo {

    // Battery thresholds, read at rest in INIT. A freshly charged 12 V FTC battery reads about
    // 13.5-14 V; it sags well below these numbers under load during a match.
    /** Below this: warn. */
    public static final double BATTERY_LOW_VOLTS = 12.8;
    /** Below this: warn loudly. */
    public static final double BATTERY_CRITICAL_VOLTS = 12.3;

    /** How often the INIT screen refreshes. */
    private static final long REFRESH_MS = 100;

    private InitInfo() {
        // Not instantiable.
    }

    /**
     * Use instead of waitForStart(). Shows the operator's adjustable numbers and the pre-match
     * checks, refreshed live, until the drive team presses START (or STOP).
     * <p>
     * In an @Autonomous OpMode this first resets the adjustable numbers, since auto INIT is the
     * start of a match. In TeleOp they carry over from auto. See AdjustableNumbers.
     *
     * @param opMode         the OpMode, usually {@code this}
     * @param gamepadsNeeded 0 for autonomous, 1 for driver only, 2 for driver and operator
     */
    public static void waitForStart(LinearOpMode opMode, int gamepadsNeeded) {
        boolean isAuto = opMode.getClass().isAnnotationPresent(Autonomous.class);
        if (isAuto) {
            AdjustableNumbers.reset();
        }
        boolean carriedOver = !isAuto && AdjustableNumbers.launchAdjust() != 0;

        while (opMode.opModeInInit()) {
            AdjustableNumbers.update(opMode.gamepad2, true);
            AdjustableNumbers.addInitTelemetry(opMode.telemetry);
            if (carriedOver) {
                opMode.telemetry.addLine("    (adjustment kept from the previous OpMode)");
            }
            opMode.telemetry.addLine("");

            addChecks(opMode, gamepadsNeeded);
            opMode.telemetry.update();
            opMode.sleep(REFRESH_MS);
        }
    }

    private static void addChecks(LinearOpMode opMode, int gamepadsNeeded) {
        List<String> problems = new ArrayList<>();
        List<String> ok = new ArrayList<>();

        if (gamepadsNeeded >= 1) {
            checkGamepad(opMode.gamepad1, "DRIVER (gamepad1)", "A", problems, ok);
        }
        if (gamepadsNeeded >= 2) {
            checkGamepad(opMode.gamepad2, "OPERATOR (gamepad2)", "B", problems, ok);
        }
        checkBattery(opMode, problems, ok);
        checkDashboard(problems, ok);

        Telemetry telemetry = opMode.telemetry;
        if (problems.isEmpty()) {
            telemetry.addLine("All good. Press START and go get 'em.");
        } else {
            telemetry.addLine(problems.size() == 1 ? "1 PROBLEM:" : problems.size() + " PROBLEMS:");
            for (String line : problems) {
                telemetry.addLine(line);
            }
        }
        telemetry.addLine("");
        for (String line : ok) {
            telemetry.addLine(line);
        }
    }

    private static void checkGamepad(Gamepad gamepad, String role, String assignButton,
                                     List<String> problems, List<String> ok) {
        if (gamepad.getGamepadId() == Gamepad.ID_UNASSOCIATED) {
            problems.add("!!! NO " + role + " CONTROLLER! Forgetting someone, mate?");
            problems.add("    Fix: hold START + " + assignButton + " on that controller.");
        } else {
            ok.add(role + ": connected");
        }
    }

    private static void checkBattery(LinearOpMode opMode, List<String> problems, List<String> ok) {
        double volts = batteryVolts(opMode);
        if (Double.isNaN(volts)) {
            problems.add("!!! Can't read the battery voltage. Is it plugged in?");
        } else if (volts < BATTERY_CRITICAL_VOLTS) {
            problems.add(String.format("!!! BATTERY %.1f V is comically low.", volts));
            problems.add("    Are you TRYING to lose this match? Swap it.");
        } else if (volts < BATTERY_LOW_VOLTS) {
            problems.add(String.format("Battery %.1f V is getting low. Swap it if you can.", volts));
        } else {
            ok.add(String.format("Battery: %.1f V", volts));
        }
    }

    private static void checkDashboard(List<String> problems, List<String> ok) {
        if (Dashboard.isEnabled()) {
            problems.add("!!! DASHBOARD ENABLED - NOT LEGAL AT EVENTS (R704 D)");
            problems.add("    Fix: INIT the Enable/Disable Dashboard TeleOp, press Start.");
        } else {
            ok.add("Dashboard: disabled (OK for events)");
        }
    }

    /** Lowest reading across the hub(s), or NaN if none reports a voltage. */
    private static double batteryVolts(LinearOpMode opMode) {
        double lowest = Double.NaN;
        for (VoltageSensor sensor : opMode.hardwareMap.voltageSensor) {
            double v = sensor.getVoltage();
            if (v > 0 && (Double.isNaN(lowest) || v < lowest)) {
                lowest = v;
            }
        }
        return lowest;
    }
}
