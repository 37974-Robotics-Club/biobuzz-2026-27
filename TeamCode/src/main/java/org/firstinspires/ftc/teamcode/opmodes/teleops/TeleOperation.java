package org.firstinspires.ftc.teamcode.opmodes.teleops;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Pusher;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;
import org.firstinspires.ftc.teamcode.robot.Config;
import org.firstinspires.ftc.teamcode.robot.Robot;

@TeleOp
public class TeleOperation extends LinearOpMode {

    boolean stingerActive = false;
    private TelemetryManager panelsTelemetry;


    @Override
    public void runOpMode() {

        Robot robot = new Robot(hardwareMap);

        Intake intake = robot.intake;
        Pusher pusher = robot.pusher;
        Shooter pollenShooter = robot.pollenShooter;

        boolean wasShooterReady = false;
        boolean isShooterReady = pollenShooter.isReady();

        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        telemetry.addData("Drive, Strafe", "P1 left stick");
        telemetry.addData("Turn", "P1 right stick x");
        telemetry.addData("Robot-centric drive", "P1 d-pads");
        telemetry.addData("Slow mode", "P1 left bumper");
        telemetry.addLine();
        telemetry.addData("Intake", "P1 right bumper, P2 right trigger");
        telemetry.addData("Outtake", "P1 left bumper, P2 left trigger");
        telemetry.addData("Run shooter", "P2 Cross");
        telemetry.addData("Pusher Up", "P2 triangle + shooter at target speed");
        telemetry.addData("Pusher Down", "P2 circle");
        telemetry.addData("Turret (in theory)", "P2 left stick x");
        telemetry.addData("Hood", "P2 left stick y");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            //DRIVETRAIN
            double slowModeMultiplier;
            if (gamepad1.left_bumper) {
                slowModeMultiplier = 0.45;
            } else {
                slowModeMultiplier = 1.0;
            }
            double dpadDrive = 0.0;
            double dpadStrafe = 0.0;
            if (gamepad1.dpad_up) dpadDrive += 1.0;
            if (gamepad1.dpad_down) dpadDrive -= 1.0;
            if (gamepad1.dpad_right) dpadStrafe += 1.0;
            if (gamepad1.dpad_left) dpadStrafe -= 1.0;
            if (dpadDrive != 0 || dpadStrafe != 0) {
                robot.drivetrain.robotCentricDrive(dpadStrafe * slowModeMultiplier,
                        dpadDrive * slowModeMultiplier,
                        gamepad1.right_stick_x * slowModeMultiplier);
            } else {
                robot.drivetrain.fieldCentricDrive(gamepad1.left_stick_x * slowModeMultiplier,
                        -gamepad1.left_stick_y * slowModeMultiplier,
                        gamepad1.right_stick_x * slowModeMultiplier);
            }
            if (gamepad1.shareWasPressed()) {
                robot.hardware.imu.resetYaw();
            }

            //INTAKE
            if (gamepad1.right_trigger > 0.25 || gamepad2.right_trigger > 0.25) {
                intake.setState(Intake.IntakeState.INTAKE);
            } else if (gamepad1.left_trigger > 0.25 || gamepad2.left_trigger > 0.25) {
                intake.setState(Intake.IntakeState.OUTTAKE);
            } else {
                intake.setState(Intake.IntakeState.IDLE);
            }

            //STINGER
            if (gamepad2.dpadRightWasPressed()) {
                stingerActive = !stingerActive;
            }
            if (stingerActive) {
                intake.setStingerPosition(Config.stingerDownPosition);
            } else {
                intake.setStingerPosition(Config.stingerUpPosition);
            }

            //SHOOTER
            if (gamepad2.cross) {
                pollenShooter.setTargetVelocity(2600);
            } else {
                pollenShooter.setTargetVelocity(0);
            }
            boolean PSisReady = pollenShooter.isReady();

            //PUSHER
            if (gamepad2.right_bumper && PSisReady) {
                pusher.setState(Pusher.PusherState.FEEDING);
            } else if (gamepad2.left_bumper) {
                pusher.setState(Pusher.PusherState.REVERSE);
            } else {
                pusher.setState(Pusher.PusherState.IDLE);
            }

            //HOOD
            if (-gamepad2.left_stick_y < -0.2) {
                pollenShooter.hoodDown();
            } else if (-gamepad2.left_stick_y > 0.2) {
                pollenShooter.hoodUp();
            }

            //TURRET
//            if (gamepad2.left_stick_x > 0.2) {
//                pollenShooter.turretRight();
//            } else if (gamepad2.left_stick_x < -0.2) {
//                pollenShooter.turretLeft();
//            }

            //RUMBLE
            boolean shooterJustBecameReady = isShooterReady && !wasShooterReady;
            if (shooterJustBecameReady) {
                gamepad2.rumbleBlips(2);
            }
            wasShooterReady = isShooterReady;


            intake.update();

            panelsTelemetry.addData("Hood Position", pollenShooter.getHoodPosition());
            panelsTelemetry.addData("Vel", pollenShooter.getCurrentVelocity());
            panelsTelemetry.addData("RPM", pollenShooter.getFlywheelRPM());
            panelsTelemetry.update(telemetry);

        }
    }
}