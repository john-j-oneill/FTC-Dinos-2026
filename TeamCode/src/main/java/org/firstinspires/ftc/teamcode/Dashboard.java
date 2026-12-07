package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.stream.CameraStreamSource;

/*
 * The only place in TeamCode that talks to FTC Dashboard. OpModes call Dashboard.wrap() and
 * Dashboard.streamCamera() instead of FtcDashboard directly, so the Dashboard can be taken out
 * of the build later by changing just this class (plus the @Config on tuning classes).
 *
 * While practicing, open http://192.168.43.1:8080/dash on a laptop joined to the robot's Wi-Fi.
 *
 * NOT LEGAL AT EVENTS (rule R704 D). Before every event, INIT the "Enable/Disable Dashboard"
 * TeleOp on the Driver Station: it says whether the Dashboard is enabled. Press Start only if it
 * is enabled (Start toggles it); otherwise press Stop.
 * While disabled, the library itself drops everything these methods send, so no code change is
 * needed. Details in DASHBOARD.md.
 */
public final class Dashboard {

    private Dashboard() {
        // Not instantiable.
    }

    /**
     * Returns a Telemetry that sends to both the Driver Station and the Dashboard. Use it once at
     * the top of runOpMode(): {@code telemetry = Dashboard.wrap(telemetry);}
     */
    public static Telemetry wrap(Telemetry telemetry) {
        return new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }

    /** True if FTC Dashboard is running and enabled, which is not legal at events. */
    public static boolean isEnabled() {
        FtcDashboard dashboard = FtcDashboard.getInstance();
        return dashboard != null && dashboard.isEnabled();
    }

    /**
     * Adds a line saying whether the Dashboard is enabled. Call it in every OpMode's init
     * telemetry, so the drive team sees the state on the Driver Station before every match.
     */
    public static void addStatusLine(Telemetry telemetry) {
        if (isEnabled()) {
            telemetry.addLine("!!! DASHBOARD ENABLED - NOT LEGAL AT EVENTS !!!");
            telemetry.addLine("Fix: INIT the Enable/Disable Dashboard TeleOp, press Start.");
        } else {
            telemetry.addLine("Dashboard: disabled (OK for events)");
        }
    }

    /** Streams a camera to the Dashboard (ignored by the library while it is disabled). */
    public static void streamCamera(CameraStreamSource source, double maxFps) {
        FtcDashboard.getInstance().startCameraStream(source, maxFps);
    }
}
