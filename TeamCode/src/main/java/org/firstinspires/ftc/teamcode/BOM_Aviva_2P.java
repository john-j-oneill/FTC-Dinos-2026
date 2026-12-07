package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
 * Two-person version of BOM_Aviva: a driver on gamepad1 and an operator on gamepad2.
 * BOM_Aviva (single driver, everything on gamepad1) is unchanged and still available.
 *
 * Driver (gamepad1):
 *   Left stick Y     drive forward/back
 *   Right stick X    turn
 *   D-pad up/down    flower picker (it changes the robot's perimeter, so the driver owns it)
 *
 * Operator (gamepad2):
 *   A / X            feed servo forward / back (centered when neither is held)
 *   Right trigger    raise launch speed from 1100 up to 1300 ticks/sec (default 1180)
 *   Left bumper      reverse intake while held
 *   Y                toggle launcher on/off
 *   B                toggle intake on/off
 *
 * Launcher and intake both start ON, so if the operator never touches the toggles the
 * robot behaves exactly like BOM_Aviva does.
 */

@TeleOp(name = "BOM_Aviva_2P", group = "Aviva")
public class BOM_Aviva_2P extends LinearOpMode {

    private final ElapsedTime runtime = new ElapsedTime();
    private DriveTrain driveTrain;

    private Servo FlowerPicker;
    private Servo Feed;

    @Override
    public void runOpMode() {
        driveTrain = new DriveTrain(this);

        FlowerPicker = hardwareMap.get(Servo.class, "FlowerPicker");
        Feed = hardwareMap.get(Servo.class, "Feed");

        FlowerPicker.setPosition(0.5);
        Feed.setPosition(0.5);

        boolean launcherOn = true;
        boolean intakeOn = true;
        // Remember last loop's button state so one press flips the toggle once,
        // instead of flipping it every loop while the button is held.
        boolean lastY = false;
        boolean lastB = false;

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        while (opModeIsActive()) {

            // ---------------- Driver (gamepad1) ----------------
            if (gamepad1.dpad_up) {
                FlowerPicker.setPosition(0.55);
            } else if (gamepad1.dpad_down) {
                FlowerPicker.setPosition(0.167);
            }

            double drive = -gamepad1.left_stick_y;
            double turn  =  gamepad1.right_stick_x;
            driveTrain.driveArcade(drive, turn);

            // ---------------- Operator (gamepad2) ----------------
            if (gamepad2.y && !lastY) {
                launcherOn = !launcherOn;
            }
            if (gamepad2.b && !lastB) {
                intakeOn = !intakeOn;
            }
            lastY = gamepad2.y;
            lastB = gamepad2.b;

            if (gamepad2.a) {
                Feed.setPosition(1.0);
            } else if (gamepad2.x) {
                Feed.setPosition(0.0);
            } else {
                Feed.setPosition(0.5);
            }

            double launch = 1180; // ticks per second
            if (gamepad2.right_trigger > 0.1) {
                launch = (gamepad2.right_trigger * 200) + 1100; // ticks per second
            }
            if (!launcherOn) {
                launch = 0;
            }

            double intake = 1.0;
            if (gamepad2.left_bumper) {
                intake = -1; // reverse
            }
            if (!intakeOn) {
                intake = 0;
            }

            driveTrain.SetMechTechSpeed(launch, intake);

            telemetry.addData("Status", "Run Time: %s", runtime);
            telemetry.addData("Launcher", launcherOn ? "ON" : "OFF  (gamepad2 Y)");
            telemetry.addData("Intake", intakeOn ? "ON" : "OFF  (gamepad2 B)");
            telemetry.addData("Motors", "left (%.2f), right (%.2f)", driveTrain.getLeftPower(), driveTrain.getRightPower());
            telemetry.addData("Mech", "launch (%.2f), intake  (%.2f)", launch, intake);
            telemetry.addData("Vel", "launch (%.2f) ticks per second", driveTrain.GetLaunchSpeed());
            telemetry.update();
        }

        driveTrain.SetMechTechSpeed(0, 0);
        driveTrain.stop();
    }
}
