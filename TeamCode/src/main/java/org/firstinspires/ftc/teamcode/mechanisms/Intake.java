package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.Config;

//state machines are life.
public class Intake {

    private final DcMotorEx intakeMotor;
    private final Servo stinger;
    private final CRServo intakeDrop;

    private final ElapsedTime dropTimer = new ElapsedTime();
    private boolean isDropping = false;

    public double intakeTargetPower = 0;

    public enum IntakeState {
        IDLE,
        INTAKE,
        OUTTAKE,
        SLOW
    }

    private IntakeState currentState = IntakeState.IDLE;

    public Intake(DcMotorEx intake, Servo stinger, CRServo intakeDrop) {
        this.intakeMotor = intake;
        this.stinger = stinger;
        this.intakeDrop = intakeDrop;
        this.intakeMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        currentState = IntakeState.IDLE;
        stinger.setPosition(Config.stingerUpPosition);
        intakeDrop.setPower(0);
    }

    public void setState(IntakeState state) {
        if (currentState == state) return;
        currentState = state;
        switch (currentState) {
            case IDLE:
                intakeTargetPower = 0;
                break;

            case INTAKE:
                intakeTargetPower = 0.8;
                break;

            case OUTTAKE:
                intakeTargetPower = -0.8;
                break;

            case SLOW:
                intakeTargetPower = 0.5;
                break;
        }
    }

    public void setManualIntakePower(double intakeManualPowerOVERRIDESTATEMACHINE) {
        intakeMotor.setPower(intakeManualPowerOVERRIDESTATEMACHINE);
    }

    public void stop() {
        this.setState(IntakeState.IDLE);
    }

    public void in() {
        this.setState(IntakeState.INTAKE);
    }

    public void out() {
        this.setState(IntakeState.OUTTAKE);
    }

    public void update() {
        if (isDropping && dropTimer.milliseconds() >= Config.INTAKE_DROP_TIME_MS) {
            intakeDrop.setPower(0);
            isDropping = false;
        }

        if (currentState == IntakeState.IDLE) {
            intakeMotor.setPower(0);
            return;
        }

        intakeMotor.setPower(intakeTargetPower);
    }

    public IntakeState getState() {
        return currentState;
    }

    //STINGER
    public void setStingerPosition(double targetStingerPositionUseConfig) {
        stinger.setPosition(targetStingerPositionUseConfig);
    }

    public void dropIntake() {
        dropIntake(Config.INTAKE_DROP_POWER, Config.INTAKE_DROP_TIME_MS);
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
        raiseIntake(Config.INTAKE_DROP_POWER, Config.INTAKE_DROP_TIME_MS);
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
