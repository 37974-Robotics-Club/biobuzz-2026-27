package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Servos;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp(group = "tests")
public class SimpleAxonAnalog extends LinearOpMode {

    CRServo pollenTurret;
    AnalogInput pollenTurretFeedback;

    private static final double MIN_VOLTAGE = 0.05;
    private static final double MAX_VOLTAGE = 3.25;

    private double limitTurretPower(double requestedPower) {
        double voltage = pollenTurretFeedback.getVoltage();
        if (requestedPower > 0 && voltage >= MAX_VOLTAGE) { //up limit
            return 0;
        }
        if (requestedPower < 0 && voltage <= MIN_VOLTAGE) { //low limit
            return 0;
        }
        return requestedPower;
    }

    @Override
    public void runOpMode() {

        pollenTurret = hardwareMap.get(CRServo.class, "pollenTurret");
        pollenTurretFeedback = hardwareMap.get(AnalogInput.class, "pollenTurretFeedback");

        waitForStart();

        while (opModeIsActive()) {

            pollenTurret.setPower(limitTurretPower(gamepad1.left_stick_x));

            if (pollenTurretFeedback.getVoltage() >= 2.25) gamepad1.rumble(100);

            telemetry.addData("Power", pollenTurret.getPower());
            telemetry.addData("Voltage", pollenTurretFeedback.getVoltage());
            telemetry.addLine();
            telemetry.addData("Controls", "LS X");
            telemetry.update();
        }
    }
}