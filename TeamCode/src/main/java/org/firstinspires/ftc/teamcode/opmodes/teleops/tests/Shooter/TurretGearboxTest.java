
package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Shooter;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;


@TeleOp(group = "tests")
public class TurretGearboxTest extends LinearOpMode {



    @Override
    public void runOpMode() {

        Servo pollenTurret = hardwareMap.get(Servo.class, "pollenTurret");

        waitForStart();

        while (opModeIsActive()) {

            pollenTurret.setPosition(0.5 + (gamepad1.left_stick_x * 0.5));

            telemetry.addData("commanded position", pollenTurret.getPosition());
            telemetry.update();
        }
    }
}
