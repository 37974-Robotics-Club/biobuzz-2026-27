package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Servos;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;

@TeleOp(group = "tests")
public class turretServoTestOneToOne extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {

        ServoImplEx pollenTurret = hardwareMap.get(ServoImplEx.class, "pollenTurret");
        pollenTurret.setPwmRange(new PwmControl.PwmRange(500, 2500));

        waitForStart();

        while (opModeIsActive()) {

            if (gamepad1.circle) {
                pollenTurret.setPosition(1);
            } else if (gamepad1.cross){
                pollenTurret.setPosition(0);
            } else {
                pollenTurret.setPosition(0.5);
            }

            telemetry.addData("Position", pollenTurret.getPosition());
            telemetry.update();
        }
    }
}