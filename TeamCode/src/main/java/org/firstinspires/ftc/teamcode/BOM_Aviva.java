/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
 * Two-person TeleOp: a driver on gamepad1 and an operator on gamepad2.
 *
 * The drive hardware lives in DriveTrain, which is shared with the autonomous OpModes, so
 * teleop and auto always use the same motor names and direction convention.
 *
 * Driver (gamepad1):
 *   Left stick Y     drive forward/back
 *   Right stick X    turn
 *   D-pad up/down    flower picker (it changes the robot's perimeter, so the driver owns it)
 *
 * Operator (gamepad2):
 *   D-pad up/down    raise/lower the launch speed for this match, in INIT or during the match
 *                    (steps of LauncherTuning.ADJUST_STEP; resets every INIT)
 *   A / X            feed servo forward / back (centered when neither is held)
 *   Right trigger    launch speed from 80 below to 120 above the set speed
 *                    (set speed = LauncherTuning.DEFAULT_VELOCITY, 1180, plus the INIT adjustment)
 *   B                toggle intake forward / off
 *   Left bumper      reverse intake while held (works even when the intake is toggled off)
 *
 * The launcher flywheel runs the whole match; holding speed costs very little battery.
 * The intake starts forward.
 */

@TeleOp(name = "BOM_Aviva", group = "Aviva")
public class BOM_Aviva extends LinearOpMode {

    private final ElapsedTime runtime = new ElapsedTime();
    private DriveTrain driveTrain;

    private Servo FlowerPicker;
    private Servo Feed;

    /** Operator's launch speed adjustment for this match (D-pad, INIT or match). Ticks/sec. */
    private double launchAdjust;

    @Override
    public void runOpMode() {
        // Also sends telemetry to FTC Dashboard (dropped by the library while it is disabled).
        telemetry = Dashboard.wrap(telemetry);

        driveTrain = new DriveTrain(this);

        FlowerPicker = hardwareMap.get(Servo.class, "FlowerPicker");
        Feed = hardwareMap.get(Servo.class, "Feed");

        FlowerPicker.setPosition(0.5);
        Feed.setPosition(0.5);

        boolean intakeOn = true;
        // Remember last loop's button state so one press flips the toggle once,
        // instead of flipping it every loop while the button is held.
        boolean lastB = false;

        // Show pre-match checks (both controllers, battery, Dashboard) until START, and let the
        // operator adjust the launch speed for this match. Starts from no adjustment every INIT.
        launchAdjust = 0;
        InitInfo.waitForStart(this, 2, this::adjustLaunchSpeedDuringInit);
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

            adjustLaunchSpeed();
            double setSpeed = LauncherTuning.DEFAULT_VELOCITY + launchAdjust; // ticks per second
            double launch = setSpeed;
            if (gamepad2.right_trigger > 0.1) {
                // Same range as before (1100-1300 at the default 1180), but follows the set speed.
                launch = setSpeed - 80 + (gamepad2.right_trigger * 200); // ticks per second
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
            telemetry.addData("Launch set", "%.0f (%+.0f, gamepad2 D-pad)", setSpeed, launchAdjust);
            double launchVelocity = driveTrain.GetLaunchSpeed();
            telemetry.addData("Vel", "launch (%.2f) ticks per second", launchVelocity);
            // Plain numbers, so FTC Dashboard can graph target against actual while tuning.
            telemetry.addData("launchTarget", launch);
            telemetry.addData("launchVelocity", launchVelocity);
            telemetry.addData("Amps", "launch (%.2f), intake (%.2f)", driveTrain.GetLaunchCurrent(), driveTrain.GetIntakeCurrent());
            telemetry.update();
        }

        driveTrain.SetMechTechSpeed(0, 0);
        driveTrain.stop();
    }

    /** Runs on every INIT refresh: D-pad adjustment, plus a line on the INIT screen. */
    private void adjustLaunchSpeedDuringInit() {
        adjustLaunchSpeed();
        telemetry.addLine(String.format("Launch speed: %.0f ticks/sec (%+.0f)",
                LauncherTuning.DEFAULT_VELOCITY + launchAdjust, launchAdjust));
        telemetry.addLine("    Operator: D-pad up/down to adjust for this match.");
    }

    /** Operator's D-pad nudges this match's launch speed. Called in INIT and every match loop. */
    private void adjustLaunchSpeed() {
        if (gamepad2.dpadUpWasPressed()) {
            launchAdjust += LauncherTuning.ADJUST_STEP;
        }
        if (gamepad2.dpadDownWasPressed()) {
            launchAdjust -= LauncherTuning.ADJUST_STEP;
        }
        double max = LauncherTuning.ADJUST_MAX;
        launchAdjust = Math.max(-max, Math.min(max, launchAdjust));
    }
}
