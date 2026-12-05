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

    public double stingerDownPosition = 1;
    public double stingerUpPosition = 0.5;


    public enum IntakeState {
        IDLE,
        INTAKE,
        OUTTAKE
    }

    private IntakeState currentState = IntakeState.IDLE;

    public Intake(DcMotorEx intake, Servo stinger) {
        this.intakeMotor = intake;
        this.stinger = stinger;
        this.intakeMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        currentState = IntakeState.IDLE;
        stinger.setPosition(stingerUpPosition);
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

    public void setManualIntakePower(double intakeManualPowerUseConfig) {
        intakeMotor.setPower(intakeManualPowerUseConfig);
    }

    public void setStingerPosition(double targetStingerPosition) {
        stinger.setPosition(targetStingerPosition);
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
}
