package org.firstinspires.ftc.teamcode.mechanisms;


import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.robot.Config;

//state machines are life.
public class Intake {

    private final DcMotorEx intakeMotor;
    private final Servo stinger;
    private final Servo intakeDrop;

    public double intakeTargetPower = 0;


    public enum IntakeState {
        IDLE,
        INTAKE,
        OUTTAKE
    }

    private IntakeState currentState = IntakeState.IDLE;

    public Intake(DcMotorEx intake, Servo stinger, Servo intakeDrop) {
        this.intakeMotor = intake;
        this.stinger = stinger;
        this.intakeDrop = intakeDrop;
        this.intakeMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        currentState = IntakeState.IDLE;
        stinger.setPosition(Config.stingerUpPosition);
        intakeDrop.setPosition(Config.INTAKE_UP_RETURN);
    }

    public void setState (IntakeState state) {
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

    public void stingerUp() {
        setStingerPosition(Config.stingerUpPosition);
    }

    public void stingerDown() {
        setStingerPosition(Config.stingerDownPosition);
    }

    public double getStingerPosition() {
        return stinger.getPosition();
    }

    public void dropIntake() {
        intakeDrop.setPosition(Config.INTAKE_DOWN);
    }

    public void raiseIntake() {
        intakeDrop.setPosition(Config.INTAKE_UP_RETURN);
    }

    public double getIntakeDropPosition() {
        return intakeDrop.getPosition();
    }

}
