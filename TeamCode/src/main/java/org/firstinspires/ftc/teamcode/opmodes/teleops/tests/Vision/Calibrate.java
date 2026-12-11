package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;


import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

@TeleOp(group = "tests")
public class Calibrate extends OpMode{

    private Limelight3A limelight;
    private IMU imu;

    @Override
    public void init(){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0); // should be set to apriltags
        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);
        imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));
    }

    @Override
    public void start(){
        limelight.start();
    }

    @Override
    public void loop(){
        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        limelight.updateRobotOrientation(orientation.getYaw());
        LLResult  llresult = limelight.getLatestResult();
        if (llresult != null && llresult.isValid()){
            telemetry.addData("Limelight is online", null);
            Pose3D botpose = llresult.getBotpose(); //add MT2 for better accuracy but requires more setup

            double tx = llresult.getTx();

            telemetry.addData("tx", tx);

            // left or right
            if (tx < 0.1) {
                telemetry.addData("LEFT",null);
            } else if (tx > 0.1) {
                telemetry.addData("RIGHT",null);
            } else {
                telemetry.addData("CENTERED", null);
            }
        }
        else{
            telemetry.addData("Limelight is blind", null);
        }

    }
}
