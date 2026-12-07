package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.stream.CameraStreamSource;

/*
 * The only place in TeamCode that talks to FTC Dashboard. OpModes call Dashboard.wrap() and
 * Dashboard.streamCamera() instead of FtcDashboard directly, so ENABLED covers all our calls.
 *
 * While practicing, open http://192.168.43.1:8080/dash on a laptop joined to the robot's Wi-Fi.
 *
 * NOT LEGAL AT EVENTS. Rule R704 D of the 2026-27 game manual allows streaming only through the
 * Driver Station app, and names FTC Dashboard as a prohibited third-party streaming service.
 * Before every event:
 *   1. Disable the Dashboard: run the "Enable/Disable Dashboard" TeleOp on the Driver Station,
 *      or use Disable Dashboard in the Robot Controller menu. Confirm the Robot Controller screen
 *      says "Dashboard: disabled". This is the step that matters.
 *   2. Set ENABLED below to false and redeploy, to mark the build as an event build.
 * Or have it checked with the local robot inspector. Details in DASHBOARD.md.
 */
public final class Dashboard {

    /**
     * Must be false at events. On its own this does NOT turn the Dashboard off: it only stops our
     * code from calling it. See the comment above.
     */
    public static final boolean ENABLED = true;

    private Dashboard() {
        // Not instantiable.
    }

    /**
     * Returns a Telemetry that sends to both the Driver Station and the Dashboard when ENABLED,
     * or the Driver Station telemetry unchanged when not. Use it once at the top of runOpMode():
     * {@code telemetry = Dashboard.wrap(telemetry);}
     */
    public static Telemetry wrap(Telemetry telemetry) {
        if (!ENABLED) {
            return telemetry;
        }
        return new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }

    /** Streams a camera to the Dashboard when ENABLED; does nothing when not. */
    public static void streamCamera(CameraStreamSource source, double maxFps) {
        if (!ENABLED) {
            return;
        }
        FtcDashboard.getInstance().startCameraStream(source, maxFps);
    }
}
