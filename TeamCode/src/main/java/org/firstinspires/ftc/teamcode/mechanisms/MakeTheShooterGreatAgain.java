package org.firstinspires.ftc.teamcode.mechanisms;

public class MakeTheShooterGreatAgain {
    private double[] distanceLookUp = new double[] {110, 118, 130, 140, 150, 160, 170};
    private double[] hoodAngleLookUp = new double[] {0.25, 0.25, 0.3, 0.45, 0.6, 0.65, 0.8};
    private double[] velLookUp = new double[] {2400, 2400, 2400, 2400, 2400, 2400, 2550};

    /**
     *
     * @param actualDistance
     * @return first value is hood, second value is velocity
     */
    public double[] prepareToShoot(double actualDistance) {
        int i = 0;
        while(i< distanceLookUp.length && distanceLookUp[i+1] < actualDistance) i++;
        // t is the distance between the two points to enable interpolation
        if (i < distanceLookUp.length +1) {
            double t = (actualDistance - distanceLookUp[i]) / (distanceLookUp[i + 1] - distanceLookUp[i]);
            // h is for calculated hood angle
            double h = hoodAngleLookUp[i] + t * (hoodAngleLookUp[i + 1] - hoodAngleLookUp[i]);
            // v is for calculated flywheel velocity
            double v = velLookUp[i] + t * (velLookUp[i + 1] - velLookUp[i]);
            return new double[] {h, v};
        }
        return new  double[] {0.9, 2500};
    }
 }
