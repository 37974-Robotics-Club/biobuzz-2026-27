package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.teamcode.robot.Robot;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

public class Limelight {

    private final Limelight3A limelight;
    private IMU imu;
    Robot robot = new Robot(hardwareMap);


    //copy pasted functions for all the limelight things
    public Limelight(Limelight3A limelight) {
        this.limelight = limelight;
    }

    public void start() {
        if (limelight != null) {
            limelight.start();
        }
    }

    public void stop() {
        if (limelight != null) {
            limelight.stop();
        }
    }

    public void pipelineSwitch(int pipeLineID) {
        if (limelight != null) {
            limelight.pipelineSwitch(pipeLineID);
        }
    }

    public void updateRobotOrientation(double yawDegrees) {
        if (limelight != null) {
            limelight.updateRobotOrientation(yawDegrees);
        }
    }

    public LLResult getLatestResult() {
        if (limelight != null) {
            return limelight.getLatestResult();
        }
        return null;
    }

    public LLStatus getStatus() {
        if (limelight != null) {
            return limelight.getStatus();
        }
        return null;
    }

    public boolean hasValidTarget() {
        LLResult result = getLatestResult();
        return result != null && result.isValid();
    }

    public double getTx() {
        LLResult result = getLatestResult();
        if (result != null && result.isValid()) {
            return result.getTx();
        }
        return 0.0;
    }

    public double getTy() {
        LLResult result = getLatestResult();
        if (result != null && result.isValid()) {
            return result.getTy();
        }
        return 0.0;
    }

    public double getTa() {
        LLResult result = getLatestResult();
        if (result != null && result.isValid()) {
            return result.getTa();
        }
        return 0.0;
    }

    public double getDistanceCm() {
        LLResult result = getLatestResult();
        if (result != null && result.isValid()) {
            double ta = result.getTa();
            if (ta > 0) {
                return 91.5 / Math.sqrt(ta);
            }
        }
        return -1.0;
    }

    public Limelight3A getLimelight3A() {
        return limelight;
    }
}
