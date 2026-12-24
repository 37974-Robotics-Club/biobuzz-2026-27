package org.firstinspires.ftc.teamcode.opmodes.autons;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.robot.GlobalConstants;
import org.firstinspires.ftc.teamcode.robot.Robot;

@Autonomous(name = "RUN IF NO OTHER AUTO")
public class IntakeDrop extends LinearOpMode {

    @Override
    public void runOpMode() {

        Robot robot = new Robot(hardwareMap);
        Intake intake = robot.intake;

        intake.stop();
        intake.setStingerPosition(GlobalConstants.stingerUpPosition);

        waitForStart();

        if (isStopRequested()) {
            return;
        }

        intake.stop();
        intake.dropIntake();
        sleep(400);
    }
}