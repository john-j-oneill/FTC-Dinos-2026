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
 * NOT LEGAL AT EVENTS (rule R704 D). Before every event, disable the Dashboard: run the
 * "Enable/Disable Dashboard" TeleOp on the Driver Station, or use Disable Dashboard in the Robot
 * Controller menu, and confirm the Robot Controller screen says "Dashboard: disabled".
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

    /** Streams a camera to the Dashboard (ignored by the library while it is disabled). */
    public static void streamCamera(CameraStreamSource source, double maxFps) {
        FtcDashboard.getInstance().startCameraStream(source, maxFps);
    }
}
