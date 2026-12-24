package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.GlobalConstants;

//state machines are life... but not always
public class Intake {

    private final DcMotorEx intakeMotor;
    private final Servo stinger;
    private final CRServo intakeDrop;

    private final ElapsedTime dropTimer = new ElapsedTime();
    private boolean isDropping = false;

    public double intakeTargetPower = 0;



    public Intake(DcMotorEx intake, Servo stinger, CRServo intakeDrop) {
        this.intakeMotor = intake;
        this.stinger = stinger;
        this.intakeDrop = intakeDrop;
        this.intakeMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        stinger.setPosition(GlobalConstants.stingerUpPosition);
        intakeDrop.setPower(0);
    }


    public void setManualIntakePower(double intakeManualPowerOVERRIDESTATEMACHINE) {
        intakeMotor.setPower(intakeManualPowerOVERRIDESTATEMACHINE);
    }

    public void stop() {
        intakeMotor.setPower(0);
    }

    public void in() {
        intakeMotor.setPower(0.8);
    }

    public void out() {
        intakeMotor.setPower(-0.8);
    }

    public void slowIn() {
        intakeMotor.setPower(0.3);
    }


    //STINGER
    public void setStingerPosition(double targetStingerPositionUseConfig) {
        stinger.setPosition(targetStingerPositionUseConfig);
    }

    public void dropIntake() {
        dropIntake(GlobalConstants.INTAKE_DROP_POWER, GlobalConstants.INTAKE_DROP_TIME_MS);
    }

    public void dropIntake(double power, double durationMs) {
        intakeDrop.setPower(power);
        ElapsedTime timer = new ElapsedTime();
        timer.reset();
        while (timer.milliseconds() < durationMs) {
            // wait for elapsed time before returning
        }
        intakeDrop.setPower(0);
    }

    public void raiseIntake() {
        raiseIntake(GlobalConstants.INTAKE_DROP_POWER, GlobalConstants.INTAKE_DROP_TIME_MS);
    }

    public void raiseIntake(double power, double durationMs) {
        intakeDrop.setPower(-power);
        ElapsedTime timer = new ElapsedTime();
        timer.reset();
        while (timer.milliseconds() < durationMs) {
            // wait for elapsed time before returning
        }
        intakeDrop.setPower(0);
    }

    public void startDropIntake(double power) {
        intakeDrop.setPower(power);
        dropTimer.reset();
        isDropping = true;
    }

    public void stopIntakeDrop() {
        intakeDrop.setPower(0);
        isDropping = false;
    }
}
