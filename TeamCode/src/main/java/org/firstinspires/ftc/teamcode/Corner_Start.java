package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/*
 * Autonomous OpMode: drive out of the start zone and score the drive points.
 *
 * All driving goes through DriveTrain, which is shared with BOM_Aviva, so this OpMode uses the same
 * motor names and the same left/right direction convention as teleop. The distance and speed come
 * from RobotConstants along with every other tunable number on the robot.
 *
 * The drive leg is encoder based (DriveTrain.runTo), so it measures distance rather than time.
 */
@Autonomous(name = "Corner_Start", group = "Aviva")
public class Corner_Start extends LinearOpMode {

    private DriveTrain driveTrain;

    @Override
    public void runOpMode() {
        // Looks up the drive motors and applies the shared direction and braking configuration.
        driveTrain = new DriveTrain(this);

        // Show adjustable numbers and pre-match checks (battery, Dashboard) until START.
        InitInfo.waitForStart(this, 0);

        // Each maneuver powers the wheels off when it finishes, and ends early if the driver presses
        // STOP or the match clock expires.

        // Drive forward out of the start zone.
        telemetry.addLine("Driving forward");
        telemetry.update();
        driveTrain.runTo(RobotConstants.AUTO_DRIVE_SPEED_IPS, RobotConstants.CORNER_DRIVE_INCHES);

        // Complete - DriveTrain has already braked both wheels to a stop.
        telemetry.addLine("Complete");
        telemetry.update();
    }
}
