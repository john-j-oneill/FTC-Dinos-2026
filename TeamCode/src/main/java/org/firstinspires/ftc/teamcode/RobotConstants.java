package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/*
 * Every tunable number for the robot, in one file.
 *
 * Hardware names, motor directions, maneuver powers, and autonomous timings all live here so that
 * tuning the robot means editing one file rather than hunting through the OpModes. DriveTrain reads
 * its configuration from here, and the OpModes read their maneuver parameters from here.
 *
 * Nothing in this file should be logic or state - only constants. If a value needs to change at
 * runtime, it belongs in DriveTrain, not here.
 */
public final class RobotConstants {

    private RobotConstants() {
        // Not instantiable: this class is only a namespace for the robot's constants.
    }

    // --------------------------------------------------------------------------------------------
    // Hardware map names - must match the names configured in the Robot Controller app
    // --------------------------------------------------------------------------------------------

    public static final String LEFT_MOTOR_NAME = "left_drive";
    public static final String RIGHT_MOTOR_NAME = "right_drive";
    public static final String INTAKE_MOTOR_NAME = "intake";
    public static final String LAUNCH_MOTOR_NAME = "launch";
    public static final String FLOWER_PICKER_SERVO_NAME = "FlowerPicker";
    public static final String FEED_SERVO_NAME = "Feed";

    // --------------------------------------------------------------------------------------------
    // Drive base configuration
    // --------------------------------------------------------------------------------------------

    /**
     * The direction convention for this robot, established by driving BOM_Aviva: positive power on
     * both motors drives the robot forward.
     * <p>
     * If the robot ever starts driving backwards, flip BOTH values here. Never flip a direction
     * inside an OpMode - that is how auto and teleop end up disagreeing on which way is forward.
     */
    public static final DcMotorSimple.Direction LEFT_DIRECTION = DcMotorSimple.Direction.FORWARD;
    public static final DcMotorSimple.Direction RIGHT_DIRECTION = DcMotorSimple.Direction.REVERSE;
    public static final DcMotorSimple.Direction SPIN_DIRECTION = DcMotorSimple.Direction.FORWARD;

    /**
     * What the drive motors do when power is removed.
     * <p>
     * BRAKE shorts the motor terminals. The spinning motor then acts as a generator: its back-EMF
     * drives a current through the windings, and that current produces a torque opposing the motion.
     * The torque is proportional to speed, so it fades out as the motor slows and no current flows
     * at all once the robot is stationary.
     * <p>
     * BRAKE is chosen because that deceleration comes from the motor's own constants rather than from
     * floor friction and bearing wear, so how far the robot rolls after power is cut is more
     * repeatable from match to match. FLOAT leaves the terminals open and the robot freewheels.
     * <p>
     * Two things BRAKE does not do. It cannot hold position against a push, because zero speed means
     * zero braking torque - it resists motion, not position. And braking from full speed produces a
     * brief high current spike, which is the robot's kinetic energy being dissipated in its own
     * windings rather than anything drawn from the battery.
     * <p>
     * Switch to DcMotor.ZeroPowerBehavior.FLOAT if teleop feels too jerky as the stick returns
     * through center. Note that the SDK enum is UNKNOWN / BRAKE / FLOAT - there is no COAST value,
     * despite that being the common name for it elsewhere in FTC. UNKNOWN cannot be passed to
     * setZeroPowerBehavior().
     */
    public static final DcMotor.ZeroPowerBehavior ZERO_POWER_BEHAVIOR = DcMotor.ZeroPowerBehavior.BRAKE;

    // --------------------------------------------------------------------------------------------
    // Drive geometry - physical facts about the drive base, used to turn encoder counts into inches
    // --------------------------------------------------------------------------------------------

    /** Encoder counts per revolution of the bare motor shaft (before the gearbox). */
    public static final double DRIVE_ENCODER_COUNTS_PER_REV = 28;

    /** Gearbox reduction between motor and wheel (20 means 20:1). */
    public static final double DRIVE_GEAR_RATIO = 20;

    /** Drive wheel diameter, in inches. */
    public static final double DRIVE_WHEEL_DIAMETER_IN = 3.625;

    // --------------------------------------------------------------------------------------------
    // Mechanisms - servo positions and intake power
    // --------------------------------------------------------------------------------------------

    /** Flower picker servo position when raised (driver D-pad up). */
    public static final double FLOWER_PICKER_UP = 0.55;

    /** Flower picker servo position when lowered (driver D-pad down). */
    public static final double FLOWER_PICKER_DOWN = 0.167;

    /** Flower picker servo position at INIT. Not the same as UP or DOWN. */
    public static final double FLOWER_PICKER_START = 0.5;

    // The feed servo acts like a continuous-rotation servo: 1.0 and 0.0 run it either way, 0.5 stops.
    /** Feed servo: push the ball into the launcher (operator A). */
    public static final double FEED_SERVO_PUSH = 1.0;
    /** Feed servo: run in reverse (operator X). */
    public static final double FEED_SERVO_REVERSE = 0.0;
    /** Feed servo: stopped. Also its position at INIT. */
    public static final double FEED_SERVO_STOP = 0.5;

    /** Intake motor power when running. Reverse (operator left bumper) is the negative of this. */
    public static final double INTAKE_POWER = 1.0;

    // --------------------------------------------------------------------------------------------
    // Maneuver powers - shared by autonomous legs
    // --------------------------------------------------------------------------------------------

    /** Power for straight-line driving. Lower is slower, but more repeatable. */
    public static final double DRIVE_POWER = 0.5;

    /** Power for spinning on the spot. */
    public static final double TURN_POWER = 0.5;

    // --------------------------------------------------------------------------------------------
    // Autonomous paths - the values to re-measure against the field before trusting them
    // --------------------------------------------------------------------------------------------

    /**
     * Corner_Start: drive speed (DriveTrain.runTo), in inches per second.
     * <p>
     * 1.5 is what Corner_Start ran at the Dec 2 League Meet. It is very slow: 12 inches takes about
     * 8 seconds. Raise it once someone has checked the robot still stops accurately.
     */
    public static final double AUTO_DRIVE_SPEED_IPS = 1.5;

    // Wall_Start path. Assumes the robot starts touching the alliance-side wall, facing the HIVE.
    // Field facts (TU12 manual, section 9): tiles are 24 in; the HIVE is in the middle of the field,
    // and its near edge is roughly 47 in from the alliance wall. An 18 in robot starting at the wall
    // has about 29 in of clear floor in front of it before reaching the HIVE.

    /**
     * Wall_Start: drive speed, in inches per second. About a fifth of the drive's top speed
     * (roughly 57 in/s for a 300 rpm wheel of 3.625 in), so the wheels shouldn't slip and the robot
     * stops close to where it's told. Raise it once the distances are dialed in.
     */
    public static final double WALL_DRIVE_SPEED_IPS = 12;

    /** Corner_Start: distance to drive out of the start zone, in inches. */
    public static final double CORNER_DRIVE_INCHES = 12;

    /**
     * Wall_Start: distance to drive away from the wall before launching, in inches.
     * <p>
     * Any distance earns LEAVE (no longer touching the wall). Must stay well under ~29 in or the
     * robot reaches the HIVE. The right value is wherever the launcher scores from, which only a
     * test on the field can tell. 15 is a starting guess.
     */
    public static final double WALL_AWAY_FROM_WALL_INCHES = 15;

    /** Wall_Start: how long to run the launcher and intake to fire the pre-load, in seconds. */
    public static final double WALL_LAUNCH_SECONDS = 3;

    /** Wall_Start: wheel speed while spinning, in inches per second. Slower than driving, since
     *  spins slip more. */
    public static final double WALL_TURN_SPEED_IPS = 8;

    /**
     * Wall_Start: how far each wheel rolls during the spin right after launching, in inches.
     * <p>
     * A quarter turn (90 degrees) needs each wheel to roll pi x track width / 4, where track
     * width is the distance between the two drive wheels. 11 in is a quarter turn for a track
     * width of about 14 in, which fits an 18 in robot. Measure the track width to check it, then
     * fine-tune on the field until the robot ends up facing the right way.
     */
    public static final double WALL_SPIN_WHEEL_INCHES = 11;

    /**
     * Wall_Start: distance to drive after the spin, in inches.
     * <p>
     * After a right turn the robot drives parallel to the alliance wall, clear of the HIVE.
     * 14 in is a starting guess (a bit over half a tile); set it to wherever the robot should end
     * up.
     */
    public static final double WALL_FINAL_DRIVE_INCHES = 14;
}
