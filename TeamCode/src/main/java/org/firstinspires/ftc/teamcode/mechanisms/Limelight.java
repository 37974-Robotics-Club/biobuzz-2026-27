package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import org.firstinspires.ftc.teamcode.robot.controllers.MovingAverageFilter;

public class Limelight {

    private final Limelight3A limelight;
    private final MovingAverageFilter filter = new MovingAverageFilter(10);

    public Limelight(Limelight3A limelight) {
        this.limelight = limelight;
    }

    public void start() {
        if (limelight != null) {
            limelight.start();
        }
    }

    public void stop() {
        if (limelight != null) {
            limelight.stop();
        }
    }

    public void pipelineSwitch(int index) {
        if (limelight != null) {
            limelight.pipelineSwitch(index);
        }
    }

    public void updateRobotOrientation(double yawDegrees) {
        if (limelight != null) {
            limelight.updateRobotOrientation(yawDegrees);
        }
    }

    public LLResult getLatestResult() {
        if (limelight != null) {
            return limelight.getLatestResult();
        }
        return null;
    }

    public TargetData getTargetData(boolean autoaimAllowed) {
        LLResult result = getLatestResult();
        double tx = 0;
        double cm = -1;
        boolean valid = result != null && result.isValid() && autoaimAllowed;
        if (valid) {
            double ta = result.getTa();
            if (ta > 0) {
                cm = 91.5 / Math.sqrt(ta);
                filter.update(cm);
                cm = filter.get();
            }
            tx = result.getTx();
        }
        return new TargetData(valid, tx, cm, result);
    }

    public static class TargetData {
        public final boolean valid;
        public final double tx;
        public final double distanceCm;
        public final LLResult result;

        public TargetData(boolean valid, double tx, double distanceCm, LLResult result) {
            this.valid = valid;
            this.tx = tx;
            this.distanceCm = distanceCm;
            this.result = result;
        }
    }

    public TargetData update(double yaw, boolean autoaimAllowed) {
        updateRobotOrientation(yaw);
        return getTargetData(autoaimAllowed);
    }
}
