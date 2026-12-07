package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Servo;

/*
 * Autonomous OpMode: drive away from the wall, launch the pre-load, then turn and drive toward the
 * LOADING ZONE to PARK.
 *
 * All driving goes through DriveTrain, which is shared with BOM_Aviva, so this OpMode uses the same
 * motor names and the same left/right direction convention as teleop. Distances, speeds and times
 * come from RobotConstants; the launch speed is AdjustableNumbers.LAUNCH_SPEED, the same speed
 * TeleOp uses, including any operator adjustment made during this auto's INIT. The launcher runs
 * from START to the end of auto, like TeleOp, so it is already at speed when the launch step comes.
 *
 * Every move is encoder based: drives use DriveTrain.runTo, the spin uses DriveTrain.spinTo.
 * Only the launch step is timed.
 *
 * NOT YET RUN ON THE ROBOT. The drive and spin distances are estimates; measure them on the field.
 */
@Autonomous(name = "Wall_Start", group = "Aviva")
public class Wall_Start extends LinearOpMode {

    private DriveTrain driveTrain;
    private Servo Feed;

    @Override
    public void runOpMode() {
        // Looks up the drive motors and applies the shared direction and braking configuration.
        driveTrain = new DriveTrain(this);

        // Feed servo pushes the pre-load into the launcher, like the operator's A button in TeleOp.
        Feed = hardwareMap.get(Servo.class, RobotConstants.FEED_SERVO_NAME);
        Feed.setPosition(RobotConstants.FEED_SERVO_STOP);

        // Show adjustable numbers and pre-match checks (battery, Dashboard) until START.
        InitInfo.waitForStart(this, 0);

        // Each maneuver powers the wheels off when it finishes, and ends early if the driver presses
        // STOP or the match clock expires.

        // Spin the launcher up now and keep it at speed for the whole auto, like TeleOp does, so
        // it is ready by the time we launch. The intake stays off until the launch step.
        double launchVelocity = AdjustableNumbers.LAUNCH_SPEED.value();
        driveTrain.SetMechTechSpeed(launchVelocity, 0);

        // Drive away from the wall.
        telemetry.addLine("Driving away from the wall");
        telemetry.update();
        driveTrain.runTo(RobotConstants.WALL_DRIVE_SPEED_IPS, RobotConstants.WALL_AWAY_FROM_WALL_INCHES);

        // Launch the pre-load: run the feed servo and the intake while the launcher keeps spinning.
        telemetry.addLine("Launching");
        telemetry.update();
        Feed.setPosition(RobotConstants.FEED_SERVO_PUSH);
        driveTrain.launchFor(launchVelocity, RobotConstants.INTAKE_POWER,
                RobotConstants.WALL_LAUNCH_SECONDS);
        Feed.setPosition(RobotConstants.FEED_SERVO_STOP);

        // Spin right to point toward the LOADING ZONE.
        telemetry.addLine("Spinning right");
        telemetry.update();
        driveTrain.spinTo(RobotConstants.WALL_TURN_SPEED_IPS, RobotConstants.WALL_SPIN_WHEEL_INCHES);

        // Drive toward the LOADING ZONE to PARK.
        telemetry.addLine("Driving toward the loading zone");
        telemetry.update();
        driveTrain.runTo(RobotConstants.WALL_DRIVE_SPEED_IPS, RobotConstants.WALL_FINAL_DRIVE_INCHES);

        // Complete - DriveTrain has already braked both wheels to a stop.
        telemetry.addLine("Complete");
        telemetry.update();
    }
}
