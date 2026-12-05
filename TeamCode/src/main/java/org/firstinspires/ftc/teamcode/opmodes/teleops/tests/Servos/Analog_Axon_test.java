package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Servos;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp(group = "tests")
public class Analog_Axon_test extends LinearOpMode {

    @Override
    public void runOpMode() {

        CRServo pollenTurret = hardwareMap.get(CRServo.class, "pollenTurret");
        AnalogInput pollenTurretFeedback = hardwareMap.get(AnalogInput.class, "pollenTurretFeedback");


        waitForStart();

        while (opModeIsActive()) {

            double turretPower = gamepad2.left_stick_x;

            pollenTurret.setPower(turretPower);

            telemetry.addData("Turret Input Power", "%.2f", turretPower);
            telemetry.addData("Turret Feedback Voltage", "%.3f V", pollenTurretFeedback.getVoltage());
            telemetry.addLine();
            telemetry.addData("Controls", "P2 Left Stick X to rotate turret");
            telemetry.update();
        }
    }
}