
package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Servos;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp(group = "tests")
public class servoTest extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {


        CRServo pollenTurret  = hardwareMap.get(CRServo.class, "pollenTurret");


        waitForStart();

        while (opModeIsActive()) {

            if (gamepad1.circle) {
                pollenTurret.setPower(1);
            } else {
                pollenTurret.setPower(0);
            }


            telemetry.update();
        }
    }
}