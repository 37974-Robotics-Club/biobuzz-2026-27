
package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Shooter;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;


@TeleOp(group = "tests")
public class TurretGearboxTest extends LinearOpMode {



    @Override
    public void runOpMode() {

        ServoImplEx pollenTurret = hardwareMap.get(ServoImplEx.class, "pollenTurret");

        pollenTurret.setPwmRange(new PwmControl.PwmRange(500, 2500));

        waitForStart();

        while (opModeIsActive()) {

            pollenTurret.setPosition(0.5 + (gamepad1.left_stick_x * 0.5));

            telemetry.addData("commanded position", pollenTurret.getPosition());
            telemetry.update();
        }
    }
}
