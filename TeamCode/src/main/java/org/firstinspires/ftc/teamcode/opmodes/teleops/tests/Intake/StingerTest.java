package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Intake;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;

@TeleOp(group = "tests")
public class StingerTest extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {

        Intake intake = new Intake(hardwareMap.get(DcMotorEx.class, "intake"),
                hardwareMap.get(Servo.class, "stinger"),
                hardwareMap.get(Servo.class, "intakeDrop"));

        waitForStart();

        if (isStopRequested()) return;


        while (opModeIsActive()) {

//            if (gamepad1.left_bumper) intake.setManualStingerPosition(0.5);
//            if (gamepad1.right_bumper) intake.setManualStingerPosition(1);


        }
    }
}