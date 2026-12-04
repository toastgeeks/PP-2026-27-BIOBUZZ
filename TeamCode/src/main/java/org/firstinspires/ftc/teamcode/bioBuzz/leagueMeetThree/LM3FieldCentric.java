package org.firstinspires.ftc.teamcode.bioBuzz.leagueMeetThree;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.*;
import org.firstinspires.ftc.teamcode.pedro.Constants;


@TeleOp(name = "LM2 Field Centric")
public class LM3FieldCentric extends OpMode {

    private final Intake intake = new Intake();
    private final Shooter shooter = new Shooter();
    private final Transfer transfer = new Transfer();
    private final Flicker flicker = new Flicker();
    private final FlowerIntake flowerIntake = new FlowerIntake();

    private boolean shooterOn = false;
    private double shooterPower = 1125.0;

    private boolean lastDpadUp = false;
    private boolean lastDpadDown = false;
    private double lastNonZeroPower = 0.0;
    private boolean lastAButton = false;

    private Follower follower;

    // Heading (radians) the robot has when facing away from the driver
    private static final double FORWARD_HEADING = Math.toRadians(90);


    @Override
    // I could use telemetry.addLine(""); to give instructions on what buttons do
    public void init() {
        intake.init(hardwareMap);
        shooter.init(hardwareMap);
        transfer.init(hardwareMap);
        flicker.init(hardwareMap);
        flowerIntake.init(hardwareMap);
        follower = Constants.create(hardwareMap);
    }

    @Override
    public void start() {
        // Init the robot facing forward (away from the driver). This tells Pedro that's 90 degrees,
        // the same "forward" the relocalise corner pose and the autos use.
        follower.setHeading(FORWARD_HEADING);
    }

    @Override
    public void loop() {

        // Drivetrain: send exactly one drive command per loop, or the motors fight each other
        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x, // negated: Pedro turn is CCW positive, so stick right turns right
                follower.pose().heading(),
                -FORWARD_HEADING // stick forward = drive away from the driver (field 90 degrees)
        );


        follower.manual(powers);

        // relocalise button
        if (gamepad1.x) {
            Pose cornerPose = new Pose(10.5, 10.5, FORWARD_HEADING); // robot facing forward in the corner
            // On the fly Pose creation, we don't recommend this for Autonomous. Only accepts radians for heading
            follower.setPose(cornerPose); // overrides our pose
        }

        follower.update();

        Pose robotPose = follower.pose(); // returns a Pose object

        telemetry.addData("Robot X", robotPose.x());
        telemetry.addData("Robot Y", robotPose.y());
        telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
        // Math.toDegrees() is a built-in java method

        // Intake
        intake.setPower(gamepad2.right_trigger - gamepad2.left_trigger);


        // Flower Intake
        if (gamepad1.dpad_up) {
            flowerIntake.setPosition(0.65); // Raises the flower intake (45 degrees) when gamepad1 dpad up is pressed
        } else if (gamepad1.dpad_down) {
            flowerIntake.setPosition(0.31); // Lowers the flower intake (5 degrees) when gamepad1 dpad down is pressed
        }


        // Turn shooter off
        if (gamepad2.b) {
            shooterOn = false;
        }


        // Resume shooter at last non-zero power
        boolean aButton = gamepad2.a;
        if (aButton && !lastAButton) {
            shooterOn = true;
            shooterPower = lastNonZeroPower;
        }
        lastAButton = aButton;

        // Adjust shooter power — one increment per press, not per loop
        boolean dpadUp = gamepad2.dpad_up;
        boolean dpadDown = gamepad2.dpad_down;

        if (dpadUp && !lastDpadUp) {
            shooterPower += 25.0;
            telemetry.addData("Shooter Power", shooterPower);
        } else if (dpadDown && !lastDpadDown) {
            shooterPower -= 25.0;
            telemetry.addData("Shooter Power", shooterPower);
        }
        lastDpadUp = dpadUp;
        lastDpadDown = dpadDown;

        // Make sure the shooter can't go above 1300
        shooterPower = Math.max(0.0, Math.min(1300.0, shooterPower));

        // Remember the last power that wasn't zero

        if (shooterPower > 0.0) {
            lastNonZeroPower = shooterPower;
        }
        shooter.setVelocity(shooterOn ? shooterPower : 0.0);
        telemetry.addData("Shooter Power", shooterPower);
        telemetry.addData("Current Shooter Velocity", shooter.getVelocity());

        // Transfer
        if (gamepad2.right_bumper) {
            transfer.setPower(1.0);
        } else if (gamepad2.left_bumper) {
            transfer.setPower(-1.0);
        } else {
            transfer.setPower(0.0);
        }

        /* (Not Currently in Use)
        // Flicker
        if (gamepad2.x) {
            setFlickerPosition(0.4);
        } else {
            setFlickerPosition(0.0);
        }
         */

        telemetry.update();
    }
}