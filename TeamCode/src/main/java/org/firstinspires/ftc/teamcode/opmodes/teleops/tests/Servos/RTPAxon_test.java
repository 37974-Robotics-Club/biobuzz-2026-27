package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.Servos;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;

import org.firstinspires.ftc.teamcode.robot.controllers.RTPAxon;

@TeleOp(group = "tests")
public class RTPAxon_test extends OpMode {
    private RTPAxon axon;
    private boolean lastAState = false;

    @Override
    public void init() {
        CRServo pollenTurret = hardwareMap.get(CRServo.class, "pollenTurret");
        AnalogInput pollenTurretFeedback = hardwareMap.get(AnalogInput.class, "pollenTurretFeedback");

        axon = new RTPAxon(pollenTurret, pollenTurretFeedback);
        axon.setMaxPower(0.4);
        //axon.setDirection(RTPAxon.Direction.REVERSE);
        axon.setPidCoeffs(0.001, 0.0000, 0);

        axon.setRtp(true);
    }

    @Override
    public void loop() {
        axon.update();

        boolean currentAState = gamepad1.a;
        if (currentAState && !lastAState) {
            axon.setTargetRotation(90);
        }
        lastAState = currentAState;

        telemetry.addData("Servo Position", axon.getCurrentAngle());
        telemetry.addData("Total Rotation", axon.getTotalRotation());
        telemetry.addData("Target Rotation", axon.getTargetRotation());
        telemetry.update();
    }
}