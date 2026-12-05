package org.firstinspires.ftc.teamcode.mechanisms;


import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

//state machines are life.
public class Intake {

    private DcMotorEx intakeMotor;
    private Servo intakeDrop;
    private Servo stinger;

    public double intakeTargetPower = 0;


    public double intakeDownPosition = 0.5;
    public double intakeUpPosition = 0;

    public double stingerDownPosition = 0.5;
    public double stingerUpPosition = 0;


    public enum IntakeState {
        UP,
        DOWN_IDLE,
        INTAKE,
        OUTTAKE,
        FLOWER_INTAKE
    }

    private IntakeState currentState = IntakeState.UP;

    public Intake(DcMotorEx intake, Servo intakeDrop, Servo stinger) {
        this.intakeMotor = intake;
        this.intakeDrop = intakeDrop;
        this.stinger = stinger;
        this.intakeMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        currentState = IntakeState.UP;
        intakeDrop.setPosition(intakeUpPosition);
        stinger.setPosition(stingerUpPosition);
    }

    public void setState (IntakeState state) {
        if (currentState == state) return;
        currentState = state;
        switch (currentState) {
            case UP:
                intakeTargetPower = 0;
                intakeDrop.setPosition(intakeUpPosition);
                stinger.setPosition(stingerUpPosition);
                break;

            case DOWN_IDLE:
                intakeDrop.setPosition(intakeDownPosition);
                stinger.setPosition(stingerUpPosition);
                if (intakeDrop.getPosition() == intakeDownPosition) {
                    intakeTargetPower = 0;
                }
                break;

            case INTAKE:
                intakeDrop.setPosition(intakeDownPosition);
                stinger.setPosition(stingerUpPosition);
                if (intakeDrop.getPosition() == intakeDownPosition) {
                    intakeTargetPower = 0.8;
                }
                break;

            case OUTTAKE:
                intakeDrop.setPosition(intakeDownPosition);
                stinger.setPosition(stingerUpPosition);
                if (intakeDrop.getPosition() == intakeDownPosition) {
                    intakeTargetPower = -0.8;
                }
                break;

            case FLOWER_INTAKE:
                intakeDrop.setPosition(intakeDownPosition);
                stinger.setPosition(stingerDownPosition);
                if (intakeDrop.getPosition() == intakeDownPosition &&
                    stinger.getPosition() == stingerDownPosition) {
                    intakeTargetPower = 0.8;
                }
                break;
        }
    }

    public void setManualIntakePower(double intakeManualPower) {
        intakeMotor.setPower(intakeManualPower);
    }

    public void update() {
        if (currentState == IntakeState.UP) {
            intakeMotor.setPower(0);
            return;
        }

        intakeMotor.setPower(intakeTargetPower);
    }


    public IntakeState getState() {
        return currentState;
    }
}
