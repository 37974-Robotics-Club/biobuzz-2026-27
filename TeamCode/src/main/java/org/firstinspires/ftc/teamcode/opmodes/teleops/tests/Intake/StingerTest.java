package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Intake;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.robot.GlobalConstants;

@TeleOp(group = "tests")
public class StingerTest extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {

        Intake intake = new Intake(hardwareMap.get(DcMotorEx.class, "intake"),
                hardwareMap.get(Servo.class, "stinger"),
                hardwareMap.get(CRServo.class, "intakeDrop"));

        intake.setStingerPosition(GlobalConstants.stingerUpPosition);

        waitForStart();

        if (isStopRequested()) return;


        while (opModeIsActive()) {

            intake.setStingerPosition(GlobalConstants.stingerDownPosition);


        }
    }
}