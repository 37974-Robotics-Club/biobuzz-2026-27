package org.firstinspires.ftc.teamcode.mechanisms;

public class MakeTheShooterGreatAgain {
    private double[] distanceLookUp = new double[]{110, 118, 130, 140, 150, 160, 170};
    private double[] hoodAngleLookUp = new double[]{0.25, 0.25, 0.3, 0.45, 0.6, 0.65, 0.8};
    private double[] velLookUp = new double[]{2400, 2400, 2400, 2400, 2400, 2400, 2550};

    /**
     *
     * @param actualDistance
     * @return first value is hood, second value is velocity
     */
    public double[] prepareToShoot(double actualDistance) {
        if (distanceLookUp == null || distanceLookUp.length == 0) {
            return new double[]{0.8, 2500};
        }

        if (actualDistance <= distanceLookUp[0]) {
            return new double[]{hoodAngleLookUp[0], velLookUp[0]};
        }

        int lastIndex = distanceLookUp.length - 1;
        if (actualDistance >= distanceLookUp[lastIndex]) {
            return new double[]{hoodAngleLookUp[lastIndex], velLookUp[lastIndex]};
        }

        int i = 0;
        while (i < lastIndex && distanceLookUp[i + 1] < actualDistance) {
            i++;
        }

        double span = distanceLookUp[i + 1] - distanceLookUp[i];
        double t = (span == 0.0) ? 0.0 : (actualDistance - distanceLookUp[i]) / span;

        double h = hoodAngleLookUp[i] + t * (hoodAngleLookUp[i + 1] - hoodAngleLookUp[i]);
        double v = velLookUp[i] + t * (velLookUp[i + 1] - velLookUp[i]);
        return new double[]{h, v};
    }
}