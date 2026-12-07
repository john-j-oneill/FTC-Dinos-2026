package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

/*
 * The team's shared tank-drive base.
 *
 * Any OpMode that moves the robot should go through this class rather than holding its own copy of
 * the drive motors. It keeps in one place the three things that were previously duplicated in every
 * OpMode, and therefore free to drift out of sync:
 *   - the drive motor names used by the Driver Station robot map
 *   - the left/right direction convention, so teleop and auto agree on which way is forward
 *   - the rule that the robot only moves while the OpMode is in its Run phase
 *
 * This class holds behavior only, never tunable values: the hardware names, directions, zero power
 * behavior and maneuver parameters all come from RobotConstants. Tune the robot there.
 *
 * Maneuvers here are time based. That is repeatable enough for a short scoring auto, but the distance
 * travelled still drifts with battery voltage, motor wear and floor surface. If encoders are mapped
 * to the drive wheels later, add distance based methods to this class and the OpModes that call it
 * will not need to change shape.
 */
public class DriveTrain {

    private final LinearOpMode opMode;
    private final DcMotorEx leftDrive;
    private final DcMotorEx rightDrive;

    private final DcMotorEx launch;

    private final DcMotorEx intake;
    /** Reused by every timed maneuver, so no maneuver allocates its own timer. */
    private final ElapsedTime maneuverTimer = new ElapsedTime();

    private double lastLeftPower;
    private double lastRightPower;

    /**
     * Looks up the drive motors and configures them.
     *
     * @param opMode the OpMode that owns this drive base; supplies the hardware map and telemetry,
     *               and is watched so that maneuvers stop when the OpMode stops
     */
    public DriveTrain(LinearOpMode opMode) {
        this.opMode = opMode;

        HardwareMap hardwareMap = opMode.hardwareMap;
        leftDrive = hardwareMap.get(DcMotorEx.class, RobotConstants.LEFT_MOTOR_NAME);
        rightDrive = hardwareMap.get(DcMotorEx.class, RobotConstants.RIGHT_MOTOR_NAME);
        intake = hardwareMap.get(DcMotorEx.class, RobotConstants.INTAKE_MOTOR_NAME);
        launch = hardwareMap.get(DcMotorEx.class, RobotConstants.LAUNCH_MOTOR_NAME);


        leftDrive.setDirection(RobotConstants.LEFT_DIRECTION);
        rightDrive.setDirection(RobotConstants.RIGHT_DIRECTION);
        intake.setDirection(RobotConstants.SPIN_DIRECTION);
        launch.setDirection(RobotConstants.SPIN_DIRECTION);





        // BRAKE shorts the terminals so each maneuver decelerates using the motor's own back-EMF
        // instead of rolling on friction. Configured in RobotConstants.
        leftDrive.setZeroPowerBehavior(RobotConstants.ZERO_POWER_BEHAVIOR);
        rightDrive.setZeroPowerBehavior(RobotConstants.ZERO_POWER_BEHAVIOR);

        intake.setZeroPowerBehavior(RobotConstants.ZERO_POWER_BEHAVIOR);
        launch.setZeroPowerBehavior(RobotConstants.ZERO_POWER_BEHAVIOR);

        // Launch PIDF gains live in LauncherTuning and are applied in SetMechTechSpeed().
        applyLaunchPIDF();
    }

    /**
     * Drives straight for a fixed time, then powers the wheels off.
     *
     * @param power   -1.0 to 1.0; positive drives forward, negative drives backward
     * @param seconds how long to hold that power
     */
    public void driveFor(double power, double seconds) {
        runFor(power, power, seconds);
    }

    /**
     * Spins the robot on the spot for a fixed time, then powers the wheels off.
     *
     * @param power   -1.0 to 1.0; positive spins to the right (clockwise), negative to the left
     * @param seconds how long to hold that power
     */
    public void spinFor(double power, double seconds) {
        runFor(power, -power, seconds);
    }

    /**
     * POV / arcade drive for teleop: blends forward-reverse with turning.
     * Call once per game loop iteration; the wheels keep their power until the next call.
     *
     * @param drive -1.0 to 1.0 forward / reverse stick value
     * @param turn  -1.0 to 1.0 left / right stick value
     */
    public void driveArcade(double drive, double turn) {
        setPower(drive + turn, drive - turn);
    }

    /**
     * Tank drive for teleop: sets each wheel independently.
     *
     * @param leftPower  -1.0 to 1.0 power for the left wheel
     * @param rightPower -1.0 to 1.0 power for the right wheel
     */
    public void tankDrive(double leftPower, double rightPower) {
        setPower(leftPower, rightPower);
    }

    /**
     * Removes power from both wheels. With the default BRAKE behavior the motors decelerate using
     * their own back-EMF instead of freewheeling, so the robot stops at a repeatable spot.
     */
    public void stop() {
        setPower(0.0, 0.0);
    }

    /** Power last commanded to the left wheel, for telemetry. */
    public double getLeftPower() {
        return lastLeftPower;
    }

    /** Power last commanded to the right wheel, for telemetry. */
    public double getRightPower() {
        return lastRightPower;
    }

    /**
     * Holds the given wheel powers for a fixed time, then powers them off.
     * <p>
     * This is the only place timing is handled, so every maneuver inherits the same safety rule: the
     * wheels are only powered while the OpMode is in its Run phase. If the driver presses STOP, or the
     * match clock expires, the maneuver ends immediately instead of running out its remaining time.
     * That matters because LinearOpMode.sleep() is only shorthand for Thread.sleep() and does not
     * notice STOP on its own.
     */
    private void runFor(double leftPower, double rightPower, double seconds) {
        setPower(leftPower, rightPower);
        maneuverTimer.reset();

        while (opMode.opModeIsActive() && maneuverTimer.seconds() < seconds) {
            opMode.telemetry.addData("Maneuver", "%.2f s of %.2f s", maneuverTimer.seconds(), seconds);
            opMode.telemetry.update();
        }

        stop();
    }

    /**
     * Runs the intake for a fixed time with the launcher at the given speed, then stops the intake.
     * The launcher is left running, so autonomous can keep the flywheel at speed the whole time,
     * the same as TeleOp. (The SDK stops every motor when the OpMode ends.)
     *
     * @param launchVelocity launcher speed, ticks per second
     * @param intakePower    intake power while launching
     * @param seconds        how long to run the intake
     */
    public void launchFor(double launchVelocity, double intakePower, double seconds) {
        SetMechTechSpeed(launchVelocity, intakePower);
        maneuverTimer.reset();

        while (opMode.opModeIsActive() && maneuverTimer.seconds() < seconds) {
            opMode.telemetry.addData("Maneuver", "%.2f s of %.2f s", maneuverTimer.seconds(), seconds);
            opMode.telemetry.update();
        }

        SetMechTechSpeed(launchVelocity, 0);
    }

    /** Inches a drive wheel travels per encoder count. */
    private static double inchesPerCount() {
        return (1.0 / RobotConstants.DRIVE_ENCODER_COUNTS_PER_REV)
                * (1.0 / RobotConstants.DRIVE_GEAR_RATIO)
                * RobotConstants.DRIVE_WHEEL_DIAMETER_IN * Math.PI;
    }

    public void runTo(double velocity_inps, double target_distance_in) {
        // Inches of travel per encoder count.
        double enc_wheel_ratio = inchesPerCount();
        double velocity_enc = velocity_inps / enc_wheel_ratio;

        leftDrive.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        rightDrive.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        leftDrive.setVelocity(velocity_enc);
        rightDrive.setVelocity(velocity_enc);

        double actual_distance_in = 0;
        double starting_enc = leftDrive.getCurrentPosition();

        while (opMode.opModeIsActive() && actual_distance_in < target_distance_in) {

            double dist_enc = leftDrive.getCurrentPosition() - starting_enc;
            actual_distance_in = dist_enc * enc_wheel_ratio;
            opMode.telemetry.addData("Maneuver", "%.2f in of %.2f in", actual_distance_in, target_distance_in);
            opMode.telemetry.update();
        }

        leftDrive.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        rightDrive.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        stop();
    }

    /**
     * Spins the robot on the spot, using the encoders, until each wheel has rolled the given
     * distance (one forward, one backward). The encoder-based partner of spinFor().
     * <p>
     * The distance is measured along the floor by each wheel, not in degrees: turning to an angle
     * would also need the distance between the wheels (track width), which we haven't measured.
     * Ends early if the driver presses STOP or the match clock expires.
     *
     * @param velocity_inps      wheel speed in inches per second; positive spins right (clockwise)
     * @param wheel_distance_in  how far each wheel rolls, in inches
     */
    public void spinTo(double velocity_inps, double wheel_distance_in) {
        double enc_wheel_ratio = inchesPerCount();
        double velocity_enc = velocity_inps / enc_wheel_ratio;

        leftDrive.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        rightDrive.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        // Same convention as spinFor(): left wheel forward, right wheel backward spins right.
        leftDrive.setVelocity(velocity_enc);
        rightDrive.setVelocity(-velocity_enc);

        double startLeft = leftDrive.getCurrentPosition();
        double startRight = rightDrive.getCurrentPosition();
        double rolled_in = 0;

        while (opMode.opModeIsActive() && rolled_in < wheel_distance_in) {
            // Average of how far each wheel has rolled, ignoring direction.
            double leftCounts = Math.abs(leftDrive.getCurrentPosition() - startLeft);
            double rightCounts = Math.abs(rightDrive.getCurrentPosition() - startRight);
            rolled_in = (leftCounts + rightCounts) / 2.0 * enc_wheel_ratio;
            opMode.telemetry.addData("Maneuver", "spin %.2f in of %.2f in", rolled_in, wheel_distance_in);
            opMode.telemetry.update();
        }

        leftDrive.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        rightDrive.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        stop();
    }

    /** Sends powers to the wheels, clamped to the legal -1.0 to 1.0 range. */
    private void setPower(double leftPower, double rightPower) {
        lastLeftPower = Range.clip(leftPower, -1.0, 1.0);
        lastRightPower = Range.clip(rightPower, -1.0, 1.0);
        leftDrive.setPower(lastLeftPower);
        rightDrive.setPower(lastRightPower);
    }


    public void SetMechTechSpeed (double LaunchPower,double IntakePower){
        applyLaunchPIDF();
        //launch.setPower(LaunchPower);
        launch.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        launch.setVelocity(LaunchPower);

        intake.setPower(IntakePower);
    }

    // Gains last sent to the motor, so they are only re-sent when LauncherTuning changes.
    private double appliedP = Double.NaN, appliedI, appliedD, appliedF;

    /**
     * Sends LauncherTuning's PIDF gains to the launch motor if they changed since last time.
     * Called every loop through SetMechTechSpeed(), so Dashboard edits apply immediately, while
     * skipping the hardware write when nothing changed.
     */
    private void applyLaunchPIDF() {
        double p = LauncherTuning.P, i = LauncherTuning.I, d = LauncherTuning.D, f = LauncherTuning.F;
        if (p == appliedP && i == appliedI && d == appliedD && f == appliedF) {
            return;
        }
        launch.setVelocityPIDFCoefficients(p, i, d, f);
        appliedP = p;
        appliedI = i;
        appliedD = d;
        appliedF = f;
    }

    public double GetLaunchSpeed(){
        return launch.getVelocity();
    }

    public double GetLaunchCurrent(){
        return launch.getCurrent(CurrentUnit.AMPS);
    }

    public double GetIntakeCurrent(){
        return intake.getCurrent(CurrentUnit.AMPS);
    }
}











