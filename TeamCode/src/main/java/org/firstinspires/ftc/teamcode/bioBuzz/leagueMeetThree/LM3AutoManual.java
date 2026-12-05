package org.firstinspires.ftc.teamcode.bioBuzz.leagueMeetThree;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.*;

@Autonomous (name = "Shoot and Get Off Wall")
public class LM3AutoManual extends LinearOpMode {
    private final Intake intake = new Intake();
    private final Shooter shooter = new Shooter();
    private final Transfer transfer = new Transfer();
    private final Flicker flicker = new Flicker();
    private final FlowerIntake flowerIntake = new FlowerIntake();
    private final Drivetrain robot = new Drivetrain();

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);
        intake.init(hardwareMap);
        shooter.init(hardwareMap);
        transfer.init(hardwareMap);
        waitForStart();

        shooter.setVelocity(1075);
        sleep(500);
        transfer.setPower(1);
        intake.setPower(1);
        sleep(500);
        shooter.setVelocity(0);
        transfer.setPower(0);
        intake.setPower(0);
        robot.setWheelPowers(-1, -1, -1, -1);
        sleep(50);
        robot.setWheelPowers(0, 0,0, 0);
    }
}
