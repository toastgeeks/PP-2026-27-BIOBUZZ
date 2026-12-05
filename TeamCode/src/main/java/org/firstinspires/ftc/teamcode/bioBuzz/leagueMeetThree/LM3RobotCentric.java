package org.firstinspires.ftc.teamcode.bioBuzz.leagueMeetThree;

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Drivetrain;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Intake;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Shooter;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Transfer;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Flicker;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.FlowerIntake;

@TeleOp(name = "LM2 Robot Centric")
public class LM3RobotCentric extends OpMode {

    private final Drivetrain robot = new Drivetrain();
    private final Intake intake = new Intake();
    private final Shooter shooter = new Shooter();
    private final Transfer transfer = new Transfer();
    private final Flicker flicker = new Flicker();
    private final FlowerIntake flowerIntake = new FlowerIntake();

    private boolean shooterOn = false;
    private double shooterPower = 1075.0;

    private boolean lastDpadUp = false;
    private boolean lastDpadDown = false;
    private double lastNonZeroPower = 0.0;
    private boolean lastAButton = false;

    private Follower follower;
    private GoBildaPinpointDriver pinpoint;

    // Odometry check: press gamepad1 Y to mark a reference spot, telemetry then shows the change since that mark
    private double refX = 0.0;
    private double refY = 0.0;
    private double refHeading = 0.0;
    private boolean lastYButton = false;


    @Override
    // I could use telemetry.addLine(""); to give instructions on what buttons do
    public void init() {
        robot.init(hardwareMap);
        intake.init(hardwareMap);
        shooter.init(hardwareMap);
        transfer.init(hardwareMap);
        flicker.init(hardwareMap);
        flowerIntake.init(hardwareMap);
        follower = Constants.create(hardwareMap);
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
    }

    @Override
    public void loop() {

        // Drivetrain
        double y = -gamepad1.left_stick_y; // forward/backward (stick is inverted by default)
        double x = gamepad1.left_stick_x;  // strafe
        double r = gamepad1.right_stick_x; // rotation
        robot.drive(y, x, r);

        // Odometry pods: read the Pinpoint directly (the Pedro follower isn't updated in this TeleOp)
        pinpoint.update();
        telemetry.addData("X Pod (forward) ticks", pinpoint.getEncoderX());
        telemetry.addData("Y Pod (strafe) ticks", pinpoint.getEncoderY());
        telemetry.addData("Pinpoint X (in)", pinpoint.getPosX(DistanceUnit.INCH));
        telemetry.addData("Pinpoint Y (in)", pinpoint.getPosY(DistanceUnit.INCH));
        telemetry.addData("Pinpoint Heading (deg)", pinpoint.getHeading(AngleUnit.DEGREES));
        telemetry.addData("Pinpoint Status", pinpoint.getDeviceStatus());

        // Odometry check: press gamepad1 Y to mark this spot, then spin/drive and watch the change.
        // Spin test: X and Y change should stay within ~1", heading change should be a multiple of 360.
        double pinX = pinpoint.getPosX(DistanceUnit.INCH);
        double pinY = pinpoint.getPosY(DistanceUnit.INCH);
        double pinHeading = pinpoint.getHeading(UnnormalizedAngleUnit.DEGREES); // keeps counting past 360
        boolean yButton = gamepad1.y;
        if (yButton && !lastYButton) {
            refX = pinX;
            refY = pinY;
            refHeading = pinHeading;
        }
        lastYButton = yButton;
        telemetry.addLine("--- Odometry check (gamepad1 Y = mark spot) ---");
        telemetry.addData("X change since mark (in)", pinX - refX);
        telemetry.addData("Y change since mark (in)", pinY - refY);
        telemetry.addData("Heading change since mark (deg)", pinHeading - refHeading);
        telemetry.addData("Full turns since mark", (pinHeading - refHeading) / 360.0);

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

        // Clamp so it stays in a valid range
        shooterPower = Math.max(0.0, Math.min(1300.0, shooterPower));

        // Remember the last power that wasn't zero, so "a" has something to restore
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

        /*
        // Flicker
        if (gamepad2.x) {
            flicker.setPosition(0.4);
        } else {
            flicker.setPosition(0.0);
        }
         */
    }
}