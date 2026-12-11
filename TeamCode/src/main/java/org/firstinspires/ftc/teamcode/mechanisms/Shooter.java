package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.robot.Config;

public class Shooter {
    private DcMotorEx flywheel;
    private Servo hood;
    private CRServo turret;
    private AnalogInput turretFeedback;

    private static final double HOOD_INCREMENT = 0.05;
    private static final long HOOD_INTERVAL_MS = 75;

    private static final double TURRET_INCREMENT = 0.05;
    private static final long TURRET_INTERVAL_MS = 10;

    private static final double TURRET_LEFT_LIMIT = 0;
    private static final double TURRET_RIGHT_LIMIT = 1;

    private long hoodElapsedTime;
    private long turretElapsedTime;

    private double targetHoodPosition = 0;
    private double targetTurretPosition = 0;

    private double targetVelocity = 0;
    public static double kP = 29;
    public static double kI = 0.0;
    public static double kD = 0.001;
    public static double kF = 11.95;

    public enum FlywheelState {
        IDLE, SPINNING, READY, REVERSE
    }
    private FlywheelState state = FlywheelState.IDLE;

    public Shooter(DcMotorEx flywheel, Servo hood, CRServo turret, AnalogInput turretFeedback) {
        this(flywheel, hood, turret, turretFeedback, kP, kI, kD, kF);
    }

    public Shooter(DcMotorEx flywheel, Servo hood, CRServo turret, AnalogInput turretFeedback,
                   double kP, double kI, double kD, double kF) {
        this.flywheel = flywheel;
        this.hood = hood;
        this.turret = turret;
        this.turretFeedback = turretFeedback;

        this.flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        if (kP != 0 || kI != 0 || kD != 0 || kF != 0) {
            setPIDFCoefficients(kP, kI, kD, kF);
        }
        this.setHoodPosition(targetHoodPosition);
    }

    // FLYWHEEL
    public void setPIDFCoefficients(double kP, double kI, double kD, double kF) {
        this.flywheel.setPIDFCoefficients(
                DcMotorEx.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(kP, kI, kD, kF)
        );
    }

    public FlywheelState getState() {
        double currentVelocity = flywheel.getVelocity();
        double velocityError = Math.abs(targetVelocity - currentVelocity);

        if (currentVelocity == 0 && targetVelocity == 0) {
            setState(FlywheelState.IDLE);
            return state;
        }
        if (velocityError <= targetVelocity * 0.10) {
            state = FlywheelState.READY;
            return state;
        }
        if (velocityError > targetVelocity * 0.10) {
            state = FlywheelState.SPINNING;
            return state;
        }
        return state;
    }

    public boolean isReady() {
        return getState() == FlywheelState.READY;
    }

    public double getCurrentVelocity() {
        return flywheel.getVelocity();
    }

    public double getTargetVelocity() {
        return targetVelocity;
    }

    public void setState(FlywheelState state) {
        this.state = state;
    }

    public void setTargetVelocity(double velocity) {
        double newTarget = Math.max(0, velocity);

        if (newTarget == targetVelocity) return;

        targetVelocity = newTarget;
        flywheel.setVelocity(targetVelocity);
    }

    // HOOD
    public void setHoodPosition(double position) {
        targetHoodPosition = Math.max(0.25, Math.min(0.97, position));
        hood.setPosition(targetHoodPosition);
    }

    public void setHoodFromDistance(double distanceCm) {
        double hoodAngle = 0.00969 * distanceCm - 0.883;
        setHoodPosition(hoodAngle);
    }

    public void hoodUp() {
        if (System.currentTimeMillis() - hoodElapsedTime > HOOD_INTERVAL_MS) {
            setHoodPosition(targetHoodPosition + HOOD_INCREMENT);
            hoodElapsedTime = System.currentTimeMillis();
        }
    }

    public void hoodDown() {
        if (System.currentTimeMillis() - hoodElapsedTime > HOOD_INTERVAL_MS) {
            setHoodPosition(targetHoodPosition - HOOD_INCREMENT);
            hoodElapsedTime = System.currentTimeMillis();
        }
    }

    public double getHoodPosition() {
        return hood.getPosition();
    }

    // TURRET
    public void turretPower(double power) {
        double voltage = turretFeedback.getVoltage();
        if (power > 0) {
            if (voltage > 2.7 && voltage < 2.9) {
                turret.setPower(power / 2);
            } else if (voltage < 2.9) {
                turret.setPower(power);
            } else {
                turret.setPower(0);
                try {
                    // TeleopLimelight.snap_to_center = true;
                } catch (Exception e) {
                    // do nothing, don't remove comment
                }
            }
        } else {
            if (voltage > 0.4 && voltage < 0.6) {
                turret.setPower(power / 2);
            } else if (voltage > 0.4) {
                turret.setPower(power);
            } else {
                turret.setPower(0);
                try {
                    // same here
                } catch (Exception e) {
                    // do nothing, don't remove comment
                }
            }
        }
    }

    public boolean updateTurretAim(double tx, double manualInput, boolean snapToCenter, int autoaimProportional, double derivative) {
        double turretAdjustment = 0;
        if (manualInput > 0.2 || manualInput < -0.2) {
            turretPower(manualInput / 5);
        } else {
            if (!snapToCenter) {
                if (tx < -1) {
                    turretAdjustment = tx / autoaimProportional;
                } else if (tx > 1) {
                    turretAdjustment = tx / autoaimProportional;
                }
                if (Math.abs(tx) < 7) {
                    turretAdjustment /= derivative;
                }
            } else {
                double voltage = getVoltage();
                if (voltage < 1.3) {
                    turretAdjustment = 0.3;
                } else if (voltage > 2) {
                    turretAdjustment = -0.3;
                } else {
                    snapToCenter = false;
                }
            }
            turretPower(turretAdjustment);
        }
        return snapToCenter;
    }

    public double getVoltage() {
        return turretFeedback.getVoltage();
    }

    public double getFlywheelRPM() {
        if (flywheel == null) {
            return 0.0;
        }
        return Math.abs(getCurrentVelocity()) * 60 / Config.FLYWHEEL_TPR;
    }
}
