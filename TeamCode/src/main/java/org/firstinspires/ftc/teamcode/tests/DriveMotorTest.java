package org.firstinspires.ftc.teamcode.tests;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Drives field centric with Pedro Pathing, and lets you spin each drivetrain motor on its own.
 *
 * Hold a dpad button to spin one motor forward at TEST_POWER (all other motors stop):
 *   dpad left  -> front left
 *   dpad up    -> front right
 *   dpad right -> back left
 *   dpad down  -> back right
 *
 * Release the dpad to go back to field centric driving:
 *   left stick = translate (field relative), right stick x = turn,
 *   options (or back) = reset heading so the robot's current facing becomes "forward",
 *   X = relocalise: sets the pose to the corner (10.5, 10.5, 90 deg).
 *
 * Every wheel should spin so it would push the robot forward. If one spins backwards,
 * flip its direction in the MecanumConfig in Constants.
 */
@TeleOp(name = "Drive Motor Test", group = "Test")
public class DriveMotorTest extends LinearOpMode {
    public static double TEST_POWER = 0.5;
    public static final Pose CORNER_POSE = new Pose(10.5, 10.5, Math.toRadians(90));

    private DcMotorEx frontLeft, frontRight, backLeft, backRight;

    @Override
    public void runOpMode() throws InterruptedException {
        Follower follower = Constants.create(hardwareMap);
        if (follower == null || !(follower.drivetrain instanceof Mecanum)) {
            telemetry.addLine("ERROR: Constants.create() must return a Follower with a Mecanum drivetrain.");
            telemetry.update();
            waitForStart();
            return;
        }

        // Same motor objects Pedro uses, so the directions set in MecanumConfig already apply.
        MecanumConfig config = ((Mecanum) follower.drivetrain).config;
        frontLeft = hardwareMap.get(DcMotorEx.class, config.frontLeftName.get());
        frontRight = hardwareMap.get(DcMotorEx.class, config.frontRightName.get());
        backLeft = hardwareMap.get(DcMotorEx.class, config.backLeftName.get());
        backRight = hardwareMap.get(DcMotorEx.class, config.backRightName.get());

        follower.setPose(Pose.zero());

        telemetry.addLine("Ready. Dpad: L=FL, U=FR, R=BL, D=BR. Sticks drive field centric. X = relocalise.");
        telemetry.update();
        waitForStart();

        boolean wasTesting = false;

        while (opModeIsActive()) {
            DcMotorEx testMotor = null;
            String testName = "None (driving)";
            if (gamepad1.dpad_left) {
                testMotor = frontLeft;
                testName = "Front Left (" + config.frontLeftName.get() + ")";
            } else if (gamepad1.dpad_up) {
                testMotor = frontRight;
                testName = "Front Right (" + config.frontRightName.get() + ")";
            } else if (gamepad1.dpad_right) {
                testMotor = backLeft;
                testName = "Back Left (" + config.backLeftName.get() + ")";
            } else if (gamepad1.dpad_down) {
                testMotor = backRight;
                testName = "Back Right (" + config.backRightName.get() + ")";
            }

            if (gamepad1.options || gamepad1.back) {
                follower.setHeading(0);
            }

            // Relocalise button (same as LM2FieldCentric): put the robot in the corner and press X.
            if (gamepad1.x) {
                follower.setPose(CORNER_POSE);
            }

            if (testMotor != null) {
                if (!wasTesting) {
                    // Zero through Pedro first so its cached motor powers match the hardware.
                    follower.stop();
                    follower.drivetrain.stop();
                }
                follower.localizer.update();
                setAllPowers(0);
                testMotor.setPower(TEST_POWER);
                wasTesting = true;
            } else {
                if (wasTesting) {
                    setAllPowers(0);
                    wasTesting = false;
                }
                driveFieldCentric(follower);
                follower.update();
            }

            Pose pose = follower.pose();
            telemetry.addData("Testing", testName);
            telemetry.addData("Test Power", TEST_POWER);
            telemetry.addData("FL power / vel", "%.2f / %.0f", frontLeft.getPower(), frontLeft.getVelocity());
            telemetry.addData("FR power / vel", "%.2f / %.0f", frontRight.getPower(), frontRight.getVelocity());
            telemetry.addData("BL power / vel", "%.2f / %.0f", backLeft.getPower(), backLeft.getVelocity());
            telemetry.addData("BR power / vel", "%.2f / %.0f", backRight.getPower(), backRight.getVelocity());
            telemetry.addData("Pose", pose);
            telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
            telemetry.update();
        }

        follower.stop();
        follower.drivetrain.stop();
        setAllPowers(0);
    }

    /** Rotates the field-relative stick input into the robot frame and hands it to Pedro. */
    private void driveFieldCentric(Follower follower) {
        double fieldForward = -gamepad1.left_stick_y; // +x, away from driver
        double fieldLeft = -gamepad1.left_stick_x;    // +y, to the driver's left
        double turn = -gamepad1.right_stick_x;        // CCW positive

        double heading = follower.pose().heading();
        double cos = Math.cos(heading);
        double sin = Math.sin(heading);

        double robotForward = fieldForward * cos + fieldLeft * sin;
        double robotLeft = -fieldForward * sin + fieldLeft * cos;

        follower.manual(robotForward, robotLeft, turn);
    }

    private void setAllPowers(double power) {
        frontLeft.setPower(power);
        frontRight.setPower(power);
        backLeft.setPower(power);
        backRight.setPower(power);
    }
}
