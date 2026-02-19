package pdcerl.reinforcementlearning.singleobjective;

public class IncubatorSARSCan {

    private SARScan sarScan;
    private double average;

    private double alpha;
    private double gamma;
    private double epsilon;

    private double velocityAlpha;
    private double velocityGamma;
    private double velocityEpsilon;

    public IncubatorSARSCan() {

    }

    public IncubatorSARSCan(SARScan sarScan, double alpha, double gamma, double epsilon ) {

        this.sarScan = sarScan;
        this.alpha   = alpha;
        this.gamma   = gamma;
        this.epsilon = epsilon;

    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }

    public SARScan getSARScan() {
        return sarScan;
    }

    public void setSARScan(SARScan sarScan) {
        this.sarScan = sarScan;
    }

    public double getAlpha() {
        return alpha;
    }

    public void setAlpha(double alpha) {
        this.alpha = alpha;
        this.sarScan.setAlpha(alpha);
    }

    public double getGamma() {
        return gamma;
    }

    public void setGamma(double gamma) {
        this.gamma = gamma;
        this.sarScan.setGamma(gamma);
    }

    public double getEpsilon() {
        return epsilon;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
        this.sarScan.setEpsilon(epsilon);
    }

    public double getVelocityAlpha() {
        return velocityAlpha;
    }

    public void setVelocityAlpha(double velocityAlpha) {
        this.velocityAlpha = velocityAlpha;
    }

    public double getVelocityGamma() {
        return velocityGamma;
    }

    public void setVelocityGamma(double velocityGamma) {
        this.velocityGamma = velocityGamma;
    }

    public double getVelocityEpsilon() {
        return velocityEpsilon;
    }

    public void setVelocityEpsilon(double velocityEpsilon) {
        this.velocityEpsilon = velocityEpsilon;
    }

    @Override
    public String toString() {

        return String.format(
                "alpha= %.4f; gamma= %.4f; epsilon= %.4f; average= %.10f",
                alpha, gamma, epsilon, average
        );

    }

}

