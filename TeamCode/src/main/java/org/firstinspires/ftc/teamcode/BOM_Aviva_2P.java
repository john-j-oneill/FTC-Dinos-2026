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
 *   B                toggle intake forward / off
 *   Left bumper      reverse intake while held (works even when the intake is toggled off)
 *
 * The launcher flywheel runs the whole match; holding speed costs very little battery.
 * The intake starts forward, so if the operator never touches B the robot behaves
 * exactly like BOM_Aviva does.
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

        boolean intakeOn = true;
        // Remember last loop's button state so one press flips the toggle once,
        // instead of flipping it every loop while the button is held.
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
            if (gamepad2.b && !lastB) {
                intakeOn = !intakeOn;
            }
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
            double intake;
            if (gamepad2.left_bumper) {
                intake = -1;  // reverse, e.g. to clear a jam
            } else if (intakeOn) {
                intake = 1.0; // forward
            } else {
                intake = 0;   // off
            }

            driveTrain.SetMechTechSpeed(launch, intake);

            telemetry.addData("Status", "Run Time: %s", runtime);
            telemetry.addData("Intake", gamepad2.left_bumper ? "REVERSE" : (intakeOn ? "FORWARD" : "OFF  (gamepad2 B)"));
            telemetry.addData("Motors", "left (%.2f), right (%.2f)", driveTrain.getLeftPower(), driveTrain.getRightPower());
            telemetry.addData("Mech", "launch (%.2f), intake  (%.2f)", launch, intake);
            telemetry.addData("Vel", "launch (%.2f) ticks per second", driveTrain.GetLaunchSpeed());
            telemetry.addData("Amps", "launch (%.2f), intake (%.2f)", driveTrain.GetLaunchCurrent(), driveTrain.GetIntakeCurrent());
            telemetry.update();
        }

        driveTrain.SetMechTechSpeed(0, 0);
        driveTrain.stop();
    }
}
