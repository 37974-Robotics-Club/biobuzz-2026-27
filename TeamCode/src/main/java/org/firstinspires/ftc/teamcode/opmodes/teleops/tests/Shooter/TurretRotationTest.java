
package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Shooter;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp(group = "tests")
public class TurretRotationTest extends LinearOpMode {

    //stolen from online btw

    private static final double MAX_VOLTAGE = 3.3;
    private static final double TURRET_DEGREES_PER_CYCLE = 180.0;

    private static final double TEST_POWER = 0.15;

    @Override
    public void runOpMode() {

        CRServo turret = hardwareMap.get(CRServo.class, "pollenTurret");
        AnalogInput feedback = hardwareMap.get(AnalogInput.class, "pollenTurretFeedback");

        double previousVoltage = feedback.getVoltage();

        double accumulatedVoltage = 0;
        int wrapCount = 0;

        double minVoltage = previousVoltage;
        double maxVoltage = previousVoltage;

        telemetry.addLine("Turret Rotation Characterization");
        telemetry.addLine("Left stick Y: Rotate turret");
        telemetry.addLine("Release stick: Stop");
        telemetry.addLine("B: Emergency stop");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            double voltage = feedback.getVoltage();

            double delta = voltage - previousVoltage;

            // volt wrap
            if (delta < -MAX_VOLTAGE / 2) {
                delta += MAX_VOLTAGE;
                wrapCount++;
            } else if (delta > MAX_VOLTAGE / 2) {
                delta -= MAX_VOLTAGE;
                wrapCount--;
            }

            accumulatedVoltage += delta;
            previousVoltage = voltage;

            double turretDegrees =
                    accumulatedVoltage / MAX_VOLTAGE * TURRET_DEGREES_PER_CYCLE;

            minVoltage = Math.min(minVoltage, voltage);
            maxVoltage = Math.max(maxVoltage, voltage);

            double power = -gamepad1.left_stick_y * TEST_POWER;

            if (gamepad1.b) {
                power = 0;
            }

            turret.setPower(power);

            telemetry.addLine("=== FEEDBACK ===");
            telemetry.addData("Voltage", "%.4f V", voltage);
            telemetry.addData("Voltage Delta", "%.5f", delta);
            telemetry.addData("Min Voltage", "%.4f V", minVoltage);
            telemetry.addData("Max Voltage", "%.4f V", maxVoltage);

            telemetry.addLine("=== ROTATION ===");
            telemetry.addData("Estimated Turret Angle", "%.2f deg", turretDegrees);
            telemetry.addData("Accumulated Voltage", "%.4f", accumulatedVoltage);
            telemetry.addData("Wrap Count", wrapCount);

            telemetry.addLine("=== CONTROL ===");
            telemetry.addData("Motor Power", "%.2f", power);

            telemetry.update();

        }

        turret.setPower(0);
    }
}
