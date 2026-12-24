package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Drive;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(group = "tests")
public class Pedro_FieldCentric extends LinearOpMode {

    private Follower follower;

    @Override
    public void runOpMode() throws InterruptedException {

        follower = Constants.create(hardwareMap);

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {

            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    gamepad1.left_stick_x,
                    gamepad1.right_stick_x,
                    follower.pose().heading()
            );
            ManualDrive.driveOrHold(follower, powers);

            if (gamepad1.cross) {
                follower.setHeading(90);
                follower.setX(0);
                follower.setY(0);
            }

            follower.update();

            telemetry.addData("Pose", follower.pose());
            telemetry.addData("Robot X", follower.pose().x());
            telemetry.addData("Robot Y", follower.pose().y());
            telemetry.addData("Robot Heading", Math.toDegrees(follower.pose().heading()));
            telemetry.update();

        }
    }
}