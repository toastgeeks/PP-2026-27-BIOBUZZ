package org.firstinspires.ftc.teamcode.bioBuzz.leagueMeetThree;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Drivetrain;

@Autonomous(name = "Park Only Auto", group = "Autonomous")
public class ParkOnlyAuto extends LinearOpMode {

    private Drivetrain robot = new Drivetrain();

    @Override
    public void runOpMode() {

        robot.init(hardwareMap);

        // Waits here until the driver presses PLAY
        waitForStart();

        if (opModeIsActive()) {

            // Drive forward at full power (y = 1, x = 0, r = 0)
            robot.drive(1.0, 0.0, 0.0);

            sleep(75); // run for  second

            // Strafe left at full power (y = 0, x = -1, r = 0)
            robot.drive(0.0, -1.0, 0.0);

            sleep(250); // run for 1 quarter second

            // Stop all drive motors
            robot.drive(0.0, 0.0, 0.0);
        }
    }
}