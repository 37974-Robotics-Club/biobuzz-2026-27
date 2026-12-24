package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.robot.GlobalConstants;

public class Drivetrain {

    private final DcMotorEx frontLeft;
    private final DcMotorEx frontRight;
    private final DcMotorEx backLeft;
    private final DcMotorEx backRight;
    private final IMU imu;

    public Drivetrain(DcMotorEx frontLeft, DcMotorEx frontRight, DcMotorEx backLeft, DcMotorEx backRight, IMU imu) {
        this.frontLeft = frontLeft;
        this.frontRight = frontRight;
        this.backLeft = backLeft;
        this.backRight = backRight;
        this.imu = imu;
    }

    public void robotCentricDrive(double strafe, double drive, double turn) {

        double compensatedStrafe = strafe * GlobalConstants.STRAFE_COMPENSATION;

        double denominator = Math.max(Math.abs(drive) + Math.abs(compensatedStrafe) + Math.abs(turn), 1.0);
        double speedLimit = 1.0;

        double frontLeftPower = ((drive + compensatedStrafe + turn) / denominator) * speedLimit;
        double backLeftPower = ((drive - compensatedStrafe + turn) / denominator) * speedLimit;
        double frontRightPower = ((drive - compensatedStrafe - turn) / denominator) * speedLimit;
        double backRightPower = ((drive + compensatedStrafe - turn) / denominator) * speedLimit;

        frontLeft.setPower(frontLeftPower);
        backLeft.setPower(backLeftPower);
        frontRight.setPower(frontRightPower);
        backRight.setPower(backRightPower);
    }

    public void fieldCentricDrive(double strafe, double forward, double rotation) {

        double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        double rotatedX = strafe * Math.cos(-heading) - forward * Math.sin(-heading);
        double rotatedY = strafe * Math.sin(-heading) + forward * Math.cos(-heading);

        robotCentricDrive(rotatedX, rotatedY, rotation);
    }
}