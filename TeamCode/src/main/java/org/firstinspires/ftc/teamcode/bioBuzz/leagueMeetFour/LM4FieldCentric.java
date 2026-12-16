package org.firstinspires.ftc.teamcode.bioBuzz.leagueMeetFour;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.*;
import org.firstinspires.ftc.teamcode.pedro.Constants;


@TeleOp(name = "LM4 Field Centric")
public class LM4FieldCentric extends OpMode {

    private final Intake intake = new Intake();
    private final Shooter shooter = new Shooter();
    private final Transfer transfer = new Transfer();
    private final Flicker flicker = new Flicker();
    private final FlowerIntake flowerIntake = new FlowerIntake();

    private double shooterPower = 1075.0;

    private boolean lastDpadUp = false;
    private boolean lastDpadDown = false;

    private Follower follower;
    private GoBildaPinpointDriver pinpoint;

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
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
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

        // Intake
        if (gamepad2.right_trigger > 0.1) {
            intake.setPower(1);
        } else if (gamepad2.left_trigger > 0.1) {
            intake.setPower(-1);
        } else {
            intake.setPower(0);
        }


        // Flower Intake
        if (gamepad1.dpad_up) {
            flowerIntake.setPosition(0.65); // Raises the flower intake (45 degrees) when gamepad1 dpad up is pressed
        } else if (gamepad1.dpad_down) {
            flowerIntake.setPosition(0.31); // Lowers the flower intake (5 degrees) when gamepad1 dpad down is pressed
        }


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

        if (gamepad2.b) {
            shooter.setVelocity(shooterPower);
        } else if (gamepad2.a) {
            shooter.setVelocity(-shooterPower);
        } else {
            shooter.setVelocity(0);
        }
        telemetry.addData("Shooter Power", shooterPower);
        telemetry.addData("Current Shooter Velocity", shooter.getVelocity());

        // Transfer
        if (gamepad2.right_bumper) {
            transfer.setPower(0.75);
        } else if (gamepad2.left_bumper) {
            transfer.setPower(-0.75);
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