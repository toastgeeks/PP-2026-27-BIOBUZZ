package org.firstinspires.ftc.teamcode.bioBuzz.leagueMeetThree;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Intake;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Transfer;
import org.firstinspires.ftc.teamcode.bioBuzz.hardwareMap.Shooter;

//@Autonomous(name = "Shoot and Park", group = "Autonomous")
public class LM3AutoPedro extends LinearOpMode {

    private final Intake intake =  new Intake();
    private final Transfer transfer = new Transfer();
    private final Shooter shooter = new Shooter();
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startPosition = poseFactory.of(55.1541, 8.8459, 270);
    private final Pose start_2 = poseFactory.of(11.4736, 118.0546, 90);
    private final Pose start_2Control1 = poseFactory.of(16.8756, 49.8558, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                instant(() -> shooter.setVelocity(1075)),
                waitMs(500),
                instant(() -> intake.setPower(1)),
                instant(() -> transfer.setPower(1)),
                waitMs(750),
                instant(() -> shooter.setVelocity(0)),
                instant(() -> transfer.setPower(0)),
                instant(() -> intake.setPower(0)),
                follow(follower, startToScore())
//                follow(follower, park())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        intake.init(hardwareMap);
        transfer.init(hardwareMap);
        shooter.init(hardwareMap);
        follower = Constants.create(hardwareMap);
        follower.setPose(startPosition);
        follower.update();
        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path startPath() {


        // Faces the direction of travel for the first 85% of the path, then holds exactly 90 degrees
        // (start_2's heading) for the last 15% so field centric TeleOp starts lined up
        return Paths.curve(startPosition, start_2Control1, start_2).heading(
                Interpolator.piecewise()
                        .until(0.85, Interpolator.tangent)
                        .until(1.0, Interpolator.constant(start_2))
        );
    }
    private Path startToScore() {
        return curve(startPosition, start_2Control1, start_2).linear(startPosition, start_2);
    }
    private Path park() {
        return curve(start_2Control1, start_2).linear(start_2Control1, start_2);
    }
}
