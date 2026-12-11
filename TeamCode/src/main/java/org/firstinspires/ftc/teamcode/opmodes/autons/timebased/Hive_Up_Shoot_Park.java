package org.firstinspires.ftc.teamcode.opmodes.autons.timebased;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Pusher;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;
import org.firstinspires.ftc.teamcode.robot.Config;
import org.firstinspires.ftc.teamcode.robot.Robot;

@Autonomous(group = "time")
public class Hive_Up_Shoot_Park extends LinearOpMode {

    @Override
    public void runOpMode() {

        Robot robot = new Robot(hardwareMap);
        Intake intake = robot.intake;
        Shooter pollenShooter = robot.pollenShooter;
        Pusher pusher = robot.pusher;

        intake.setState(Intake.IntakeState.IDLE);
        intake.setStingerPosition(Config.stingerUpPosition);



        waitForStart();

        if (isStopRequested()) {
            return;
        }

        intake.setState(Intake.IntakeState.IDLE);
        intake.setStingerPosition(Config.stingerIntakeDrop); // move stinger to bring intake down with it
        sleep(400);
        intake.setStingerPosition(Config.stingerUpPosition); //brin gsitnger back up
        pollenShooter.setHoodPosition(0.78); // prepare hood
        pollenShooter.setTargetVelocity(2480); //run shooter
        sleep(900); //wait for spin up
        pusher.setPusherPower(0.7); //run pusher
        intake.setManualIntakePower(0.75); //run intake (support pusher)
        sleep(150);
        pusher.setPusherPower(0.7);
        sleep(500);
        pusher.setPusherPower(0.7);
        sleep(5000);
        robot.drivetrain.robotCentricDrive(0, 0, -0.75);
        sleep(200);
        robot.drivetrain.robotCentricDrive(0, 0.75, 0);
        intake.setManualIntakePower(0); //turn off intake
        pusher.setPusherPower(0.7);
        sleep(1500);
        robot.drivetrain.robotCentricDrive(0, 0, 0);
        pollenShooter.setTargetVelocity(0); //turn off shooter
        sleep(500);
        robot.drivetrain.robotCentricDrive(0, 0, 0.75);
        sleep(400);
        robot.drivetrain.robotCentricDrive(0, 0, 0);
        sleep(500);
        robot.drivetrain.robotCentricDrive(0, 0.75, 0);
        sleep(500);
        robot.drivetrain.robotCentricDrive(0, 0, 0);
    }
}