
package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Limelight;
import org.firstinspires.ftc.teamcode.mechanisms.Pusher;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;
import org.firstinspires.ftc.teamcode.robot.Robot;

@TeleOp
public class TeleopLimelight extends LinearOpMode {

    private Limelight limelight;
    public static boolean snap_to_center = false;

    @Override
    public void runOpMode() {

        Robot robot = new Robot(hardwareMap);

        Intake intake = robot.intake;
        Pusher pusher = robot.pusher;
        Shooter pollenShooter = robot.pollenShooter;

        limelight = new Limelight(robot.hardware.limelight);
        limelight.pipelineSwitch(0); // red alliance

        boolean PSwasReady = false;
        boolean wasShooterReady = false;
        boolean isShooterReady = pollenShooter.isReady();
        boolean autoaim_allowed = true;

        int autoaim_proportional = 30; // higher numbers are less aggressive
        double derivative = 2.5; // implementation of derivative is questionable at best for now

        waitForStart();

        limelight.start();

        while (opModeIsActive()) {

            double shooterRPM = Math.abs(pollenShooter.getCurrentVelocity()) * 60 / 28;

            // DRIVETRAIN
            double slowModeMultiplier;

            if (gamepad1.left_bumper) {
                slowModeMultiplier = 0.45;
            } else if (gamepad1.right_bumper) {
                slowModeMultiplier = 1;
            } else {
                slowModeMultiplier = 0.7;
            }

            double dpadDrive = 0.0;
            double dpadStrafe = 0.0;

            if (gamepad1.dpad_up) dpadDrive += 1.0;
            if (gamepad1.dpad_down) dpadDrive -= 1.0;
            if (gamepad1.dpad_right) dpadStrafe += 1.0;
            if (gamepad1.dpad_left) dpadStrafe -= 1.0;

            if (dpadDrive != 0 || dpadStrafe != 0) {
                robot.drivetrain.robotCentricDrive(
                        dpadStrafe * slowModeMultiplier,
                        dpadDrive * slowModeMultiplier,
                        gamepad1.right_stick_x * slowModeMultiplier
                );
            } else {
                robot.drivetrain.fieldCentricDrive(
                        gamepad1.left_stick_x * slowModeMultiplier,
                        -gamepad1.left_stick_y * slowModeMultiplier,
                        gamepad1.right_stick_x * slowModeMultiplier
                );
            }

            if (gamepad1.shareWasPressed()) {
                robot.hardware.imu.resetYaw();
            }

            // INTAKE
            if (gamepad1.right_trigger > 0.25 || gamepad2.right_trigger > 0.25) {
                intake.setState(Intake.IntakeState.INTAKE);
            } else if (gamepad1.left_trigger > 0.25 || gamepad2.left_trigger > 0.25) {
                intake.setState(Intake.IntakeState.OUTTAKE);
            } else {
                intake.setState(Intake.IntakeState.IDLE);
            }

            intake.update();

            // SHOOTER
            if (gamepad2.cross) {
                pollenShooter.setTargetVelocity(2500);
            } else {
                pollenShooter.setTargetVelocity(0);
            }

            boolean PSisReady = pollenShooter.isReady();

            // PUSHER
            if (gamepad2.right_bumper) {
                pusher.setState(Pusher.PusherState.FEEDING);
            } else if (gamepad2.left_bumper) {
                pusher.setState(Pusher.PusherState.REVERSE);
            } else {
                pusher.setState(Pusher.PusherState.IDLE);
            }

            // LIMELIGHT
            Limelight.TargetData target = limelight.update(robot.hardware.imu.getRobotYawPitchRollAngles().getYaw(),
                    autoaim_allowed
            );

            double tx = target.tx;
            double cm = target.distanceCm;

            if (target.valid) {
                pollenShooter.setHoodFromDistance(cm);
            }

            // TURRET
            if (gamepad2.dpad_up) {
                autoaim_allowed = true;
            } else if (gamepad2.dpad_down) {
                autoaim_allowed = false;
            }
            snap_to_center = pollenShooter.updateTurretAim(
                    tx,
                    gamepad2.right_stick_x,
                    snap_to_center,
                    autoaim_proportional,
                    derivative
            );
            telemetry.addData("Voltage", pollenShooter.getVoltage());

            // RUMBLE
            boolean shooterJustBecameReady = isShooterReady && !wasShooterReady;
            if (shooterJustBecameReady) {
                gamepad2.rumbleBlips(2);
            }
            wasShooterReady = isShooterReady;


            telemetry.addData("Heading",robot.hardware.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
            telemetry.addData("Drive, Strafe", "P1 left stick");
            telemetry.addData("Turn", "P1 right stick x");
            telemetry.addData("Robot-centric drive", "P1 d-pads");
            telemetry.addData("Slow mode", "P1 left bumper");
            telemetry.addLine();
            telemetry.addData("Hood Position", pollenShooter.getHoodPosition());
            telemetry.addData("Vel", pollenShooter.getCurrentVelocity());
            telemetry.addData("RPM", shooterRPM);
            telemetry.addLine();
            telemetry.addData("PSisReady", PSisReady);
            telemetry.addLine();
            telemetry.addData("Intake", "P1 right bumper, P2 right trigger");
            telemetry.addData("Outtake", "P1 left bumper, P2 left trigger");
            telemetry.addData("Run shooter", "P2 Cross");
            telemetry.addData("Pusher Up", "P2 triangle + shooter at target speed");
            telemetry.addData("Pusher Down", "P2 circle");
            telemetry.addData("Turret (in theory)", "P2 left stick x");
            telemetry.addData("Hood", "P2 left stick y");
            telemetry.update();
        }
    }
}
