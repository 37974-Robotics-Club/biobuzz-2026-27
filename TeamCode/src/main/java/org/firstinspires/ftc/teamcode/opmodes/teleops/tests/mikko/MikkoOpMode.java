package org.firstinspires.ftc.teamcode.opmodes.teleops.tests.mikko;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp (group ="tests")
public class MikkoOpMode extends OpMode{
    int i=0;



    @Override
    public void init() {
        telemetry.addData("hello", "world");
    }

    @Override
    public void loop() {
        i=i+1;
        telemetry.addData("hello", "world "+i);


    }
}