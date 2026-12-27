package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Limelight;
import org.firstinspires.ftc.teamcode.mechanisms.Pusher;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;

public class Robot {

    /**
     * Represents the whole robot by initializing hardware and compiling all mechanisms together
     */
    public final Hardware hardware;
    public final Drivetrain drivetrain;
    public final Shooter pollenShooter;
    public final Shooter nectarShooter;
    public final Pusher pusher;
    public final Intake intake;
    public final Limelight limelight;

    public Robot(HardwareMap hardwareMap) {

        hardware = new Hardware();
        hardware.init(hardwareMap);

        drivetrain = new Drivetrain(
                hardware.frontLeft,
                hardware.frontRight,
                hardware.backLeft,
                hardware.backRight,
                hardware.imu
        );

        pusher = new Pusher(hardware.pusher);

        intake = new Intake(hardware.intake, hardware.stinger, hardware.intakeDrop);

        pollenShooter = new Shooter(
                hardware.pollenFlywheel,
                hardware.pollenHood,
                hardware.pollenTurret
        );

        nectarShooter = new Shooter(
                hardware.nectarFlywheel,
                hardware.nectarHood,
                hardware.nectarTurret
        );

        limelight = new Limelight(hardware.limelight);

    }
}
