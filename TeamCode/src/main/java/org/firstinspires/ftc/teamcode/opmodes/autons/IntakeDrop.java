package org.firstinspires.ftc.teamcode.opmodes.autons.timebased;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.robot.Config;
import org.firstinspires.ftc.teamcode.robot.Robot;

@Autonomous(name = "RUN IF NO OTHER AUTO", group = "no pedro")
public class IntakeDrop extends LinearOpMode {

    @Override
    public void runOpMode() {

        Robot robot = new Robot(hardwareMap);
        Intake intake = robot.intake;

        intake.setState(Intake.IntakeState.IDLE);
        intake.setStingerPosition(Config.stingerUpPosition);

        waitForStart();

        if (isStopRequested()) {
            return;
        }

        intake.setState(Intake.IntakeState.IDLE);
        intake.setStingerPosition(Config.stingerIntakeDrop);
        sleep(400);
        intake.setStingerPosition(Config.stingerUpPosition);
    }
}