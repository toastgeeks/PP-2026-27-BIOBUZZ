package org.firstinspires.ftc.teamcode.bioBuzz.leagueMeetFour;

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Drivetrain;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Intake;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Shooter;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Transfer;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Flicker;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.FlowerIntake;

@TeleOp(name = "LM4 Robot Centric")
public class LM4RobotCentric extends OpMode {

    private final Drivetrain robot = new Drivetrain();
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

        // Clamp so it stays in a valid range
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

        /*
        // Flicker
        if (gamepad2.x) {
            flicker.setPosition(0.4);
        } else {
            flicker.setPosition(0.0);
        }
         */

        telemetry.update();
    }
}