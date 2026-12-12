package org.firstinspires.ftc.teamcode.opmodes.autons.pedropaths.red;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Pusher;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.Config;
import org.firstinspires.ftc.teamcode.robot.Robot;

@Autonomous(group = "pedro")
public class R_Up_Shoot_Park extends LinearOpMode {

    private Robot robot;
    private Intake intake;
    private Shooter pollenShooter;
    private Pusher pusher;

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55.0227, 8.1912, 270);
    private final Pose shootPrepare = poseFactory.of(42.0487, 18.5167, 240);
    private final Pose parkStart = poseFactory.of(42.0487, 18.5167, 240);
    private final Pose park = poseFactory.of(15.0053, 90.4735, 270);
    private final Pose parkControl1 = poseFactory.of(20.8134, 37.7483, 0);

    private Command lowerIntake() {
        return sequential(
                instant(() -> intake.setState(Intake.IntakeState.IDLE)),
                //instant(() -> intake.setStingerPosition(Config.stingerIntakeDrop)),
                waitMs(400),
                instant(() -> intake.setStingerPosition(Config.stingerUpPosition))
        );
    }

    private Command shoot() {
        return sequential(

                //prepare for shot
                instant(() -> {
                    pollenShooter.setHoodPosition(0.78);
                    pollenShooter.setTargetVelocity(2480);
                }),

                //wait to spin up
                waitMs(900),

                // feed
                instant(() -> {
                    pusher.setPusherPower(0.7);
                    intake.setManualIntakePower(0.75);
                }),

                waitMs(5700),

                // stop all
                instant(() -> {
                    intake.setManualIntakePower(0);
                    pusher.setPusherPower(0);
                    pollenShooter.setTargetVelocity(0);
                })
        );
    }



    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                lowerIntake(),
                follow(follower, shootPrepare()),
                shoot(),
                follow(follower, park())
        );
    }

    @Override
    public void runOpMode() {
        robot = new Robot(hardwareMap);
        intake = robot.intake;
        pollenShooter = robot.pollenShooter;
        pusher = robot.pusher;
        intake.setState(Intake.IntakeState.IDLE);
        intake.setStingerPosition(Config.stingerUpPosition);

        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();


        waitForStart();

        if (isStopRequested()) {
            return;
        }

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

    public Path shootPrepare() {
        return Paths.line(start, shootPrepare).linear(start, shootPrepare);
    }

    public Path park() {
        return Paths.curve(parkStart, parkControl1, park).linear(parkStart, park);
    }
}
