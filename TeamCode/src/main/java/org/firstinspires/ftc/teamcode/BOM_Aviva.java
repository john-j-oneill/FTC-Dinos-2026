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
 *   D-pad            adjustable numbers (see AdjustableNumbers):
 *                      INIT: right = next number, up/down = adjust, left = reset to 0
 *                      match: up/down = adjust launch speed
 *                    Adjustments made in AUTO INIT carry into TeleOp.
 *   A / X            feed servo forward / back (centered when neither is held)
 *   Right trigger    launch speed from 80 below to 120 above the set speed (LauncherTuning)
 *                    (set speed = LauncherTuning.DEFAULT_VELOCITY, 1180, plus the D-pad adjustment)
 *   B                toggle intake forward / off
 *   Left bumper      reverse intake while held (works even when the intake is toggled off)
 *   Y                stop the launcher while held; it spins back up on release
 *                    (for the spin-up test when tuning, or clearing a jam)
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

    @Override
    public void runOpMode() {
        // Also sends telemetry to FTC Dashboard (dropped by the library while it is disabled).
        telemetry = Dashboard.wrap(telemetry);

        driveTrain = new DriveTrain(this);

        FlowerPicker = hardwareMap.get(Servo.class, RobotConstants.FLOWER_PICKER_SERVO_NAME);
        Feed = hardwareMap.get(Servo.class, RobotConstants.FEED_SERVO_NAME);

        FlowerPicker.setPosition(RobotConstants.FLOWER_PICKER_START);
        Feed.setPosition(RobotConstants.FEED_SERVO_STOP);

        boolean intakeOn = true;
        // Remember last loop's button state so one press flips the toggle once,
        // instead of flipping it every loop while the button is held.
        boolean lastB = false;

        // Show the operator's adjustable numbers and the pre-match checks (both controllers,
        // battery, Dashboard) until START.
        InitInfo.waitForStart(this, 2);
        runtime.reset();

        while (opModeIsActive()) {

            // ---------------- Driver (gamepad1) ----------------
            if (gamepad1.dpad_up) {
                FlowerPicker.setPosition(RobotConstants.FLOWER_PICKER_UP);
            } else if (gamepad1.dpad_down) {
                FlowerPicker.setPosition(RobotConstants.FLOWER_PICKER_DOWN);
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
                Feed.setPosition(RobotConstants.FEED_SERVO_PUSH);
            } else if (gamepad2.x) {
                Feed.setPosition(RobotConstants.FEED_SERVO_REVERSE);
            } else {
                Feed.setPosition(RobotConstants.FEED_SERVO_STOP);
            }

            AdjustableNumbers.update(gamepad2, false);
            double setSpeed = AdjustableNumbers.LAUNCH_SPEED.value(); // ticks per second
            double launch = setSpeed;
            if (gamepad2.right_trigger > LauncherTuning.TRIGGER_DEADZONE) {
                // 1100-1300 at the default 1180; the range follows the set speed.
                double range = LauncherTuning.TRIGGER_BELOW + LauncherTuning.TRIGGER_ABOVE;
                launch = setSpeed - LauncherTuning.TRIGGER_BELOW + gamepad2.right_trigger * range;
            }
            boolean launcherHeld = gamepad2.y;
            if (launcherHeld) {
                launch = 0; // stopped while Y is held; spins back up on release
            }
            double intake;
            if (gamepad2.left_bumper) {
                intake = -RobotConstants.INTAKE_POWER; // reverse, e.g. to clear a jam
            } else if (intakeOn) {
                intake = RobotConstants.INTAKE_POWER;  // forward
            } else {
                intake = 0;   // off
            }

            driveTrain.SetMechTechSpeed(launch, intake);

            telemetry.addData("Status", "Run Time: %s", runtime);
            if (launcherHeld) {
                telemetry.addLine("Launcher: STOPPED (release gamepad2 Y to spin up)");
            }
            telemetry.addData("Intake", gamepad2.left_bumper ? "REVERSE" : (intakeOn ? "FORWARD" : "OFF  (gamepad2 B)"));
            telemetry.addData("Motors", "left (%.2f), right (%.2f)", driveTrain.getLeftPower(), driveTrain.getRightPower());
            telemetry.addData("Mech", "launch (%.2f), intake  (%.2f)", launch, intake);
            AdjustableNumbers.addTelemetry(telemetry);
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
}
