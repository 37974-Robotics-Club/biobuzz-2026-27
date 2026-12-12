package org.firstinspires.ftc.teamcode.opmodes.teleops;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.MakeTheShooterGreatAgain;
import org.firstinspires.ftc.teamcode.mechanisms.Pusher;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;
import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.controllers.MovingAverageFilter;

@TeleOp
public class Teleop_Blue extends LinearOpMode {

    private Limelight3A limelight;
    private IMU imu;
    public static boolean snap_to_center = false;

    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap);

        Intake intake = robot.intake;
        Pusher pusher = robot.pusher;
        Shooter pollenShooter = robot.pollenShooter;

        MovingAverageFilter filter = new MovingAverageFilter(10);

        MakeTheShooterGreatAgain greaterShooter = new MakeTheShooterGreatAgain();

        boolean PSwasReady = false;
        boolean wasShooterReady = false;
        boolean isShooterReady = pollenShooter.isReady();
        boolean autoaim_allowed = true;
        int autoaim_proportional = 30; //higher numbers are less aggressive
        double derivative = 2.5; //implemintation of derivitave is questionable at best for now

        //this should go somewhere else
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(1); // blue alliance

        waitForStart();

        limelight.start();

        while (opModeIsActive()) {

            double shooterRPM = Math.abs(pollenShooter.getCurrentVelocity()) * 60 / 28;

            //DRIVETRAIN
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
            } else if (gamepad2.right_trigger > 0.25 && gamepad2.crossWasPressed()) {
                intake.setState(Intake.IntakeState.SLOW);
            } else {
                intake.setState(Intake.IntakeState.IDLE);
            }


            //PUSHER
            if (gamepad2.right_bumper) {
                pusher.setState(Pusher.PusherState.FEEDING);
            } else if (gamepad2.left_bumper) {
                pusher.setState(Pusher.PusherState.REVERSE);
            } else {
                pusher.setState(Pusher.PusherState.IDLE);
            }

            //LIMELIGHT
            YawPitchRollAngles orientation = robot.hardware.imu.getRobotYawPitchRollAngles();
            robot.hardware.limelight.updateRobotOrientation(orientation.getYaw());
            LLResult  llresult = robot.hardware.limelight.getLatestResult();
            double turretAdjustment = 0;
            double tx = 0;
            double cm = -1;
            if (llresult != null && llresult.isValid() && autoaim_allowed){
                telemetry.addData("Limelight is online", null);
                Pose3D botpose = llresult.getBotpose(); //add MT2 for better accuracy but requires more setup
                double ta = llresult.getTa();
                if (ta > 0) {
                    cm = 91.5/Math.sqrt(ta); //calibrated with the table thing
                    filter.update(cm);
                    cm = filter.get();
                    double[] hoodAndVelocity = greaterShooter.prepareToShoot(cm);

                    pollenShooter.setHoodPosition(hoodAndVelocity[0]);
                    if (gamepad2.cross) {
                        pollenShooter.setTargetVelocity(hoodAndVelocity[1]);
                    } else {
                        pollenShooter.setTargetVelocity(0);
                    }


                }

                tx = llresult.getTx();
                telemetry.addData("tx", llresult.getTx());
                telemetry.addData("ty", llresult.getTy());
                telemetry.addData("ta", llresult.getTa());
                telemetry.addData("cm", cm);
                gamepad1.rumbleBlips(2); //mikko gets rumble
                gamepad2.rumbleBlips(2);
            } else if (! autoaim_allowed) {
                telemetry.addData("Autoaim disabled", null);
                if (gamepad2.cross) {
                    pollenShooter.setTargetVelocity(2500);
                } else {
                    pollenShooter.setTargetVelocity(0);
                }
                if (gamepad2.left_stick_y > 0.2) {
                    pollenShooter.hoodDown();
                } else if (gamepad2.left_stick_y < -0.2) {
                    pollenShooter.hoodUp();
                }
            }
            else {
                telemetry.addData("Limelight is blind", null);

                if (gamepad2.left_stick_y > 0.2) {
                    pollenShooter.hoodDown();
                } else if (gamepad2.left_stick_y < -0.2) {
                    pollenShooter.hoodUp();
                }

                if (gamepad2.cross) {
                    pollenShooter.setTargetVelocity(2500);
                } else {
                    pollenShooter.setTargetVelocity(0);
                }
            }

            //SHOOTER
//            double targetVelocity = 2500 + 15 * Math.max(0, cm - 160);
//            if (gamepad2.cross) {
//                pollenShooter.setTargetVelocity(targetVelocity);
//            } else {
//                pollenShooter.setTargetVelocity(0);
//            }


            boolean PSisReady = pollenShooter.isReady();
            if (gamepad2.dpad_down && pollenShooter.getCurrentVelocity() <= 10) {
                pollenShooter.setTargetVelocity(-50);
            }

            //TURRET
            if (gamepad2.dpad_up){
                autoaim_allowed = true;
            } else if (gamepad2.dpad_down) {
                autoaim_allowed = false;
            }

            if (gamepad2.right_stick_x > 0.2 || gamepad2.right_stick_x < -0.2){
                //player 2 is influencing the turret
                pollenShooter.turretPower(gamepad2.right_stick_x / 5);
            } else {
                if (! snap_to_center) {
                    //full autoaim, if autoaim is off tx will just be 0
                    if (tx < -3) {
                        turretAdjustment = tx / autoaim_proportional;
                    } else if (tx > 3) {
                        turretAdjustment = tx / autoaim_proportional;
                    }
                    //temu version of the derivative variable for testing
//                    if (Math.abs(tx) < 7) {
//                        turretAdjustment /= derivative;
//                    }

                    if (turretAdjustment > 0.1) {
                        turretAdjustment = 0.1;
                    } else if (turretAdjustment < -0.1) {
                        turretAdjustment = -0.1;
                    }
                } else { //go to 1.65v
                    double voltage = pollenShooter.getVoltage();
                    if (voltage < 1.3) {
                        turretAdjustment = 0.3;
                    } else if (voltage > 2) {
                        turretAdjustment = -0.3;
                    } else {
                        snap_to_center = false;
                    }

                }

                pollenShooter.turretPower(turretAdjustment);
            }


            telemetry.addData("Voltage",pollenShooter.getVoltage());

            //RUMBLE (trigger on transition to ready state)
            boolean shooterJustBecameReady = isShooterReady && !wasShooterReady;
            if (shooterJustBecameReady) {
                gamepad2.rumbleBlips(2);
            }
            wasShooterReady = isShooterReady;

            intake.update();

            telemetry.addData("Heading", robot.hardware.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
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