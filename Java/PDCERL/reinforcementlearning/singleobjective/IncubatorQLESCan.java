package pdcerl.reinforcementlearning.singleobjective;

public class IncubatorQLESCan {

    private QLEScan qLEScan;
    private double average;

    private double alpha;
    private double gamma;
    private double epsilon;

    private double velocityAlpha;
    private double velocityGamma;
    private double velocityEpsilon;

    public IncubatorQLESCan() {

    }

    public IncubatorQLESCan(QLEScan qLEScan, double alpha, double gamma, double epsilon ) {

        this.qLEScan = qLEScan;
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

    public QLEScan getQLEScan() {
        return qLEScan;
    }

    public void setQLEScan(QLEScan qLEScan) {
        this.qLEScan = qLEScan;
    }

    public double getAlpha() {
        return alpha;
    }

    public void setAlpha(double alpha) {
        this.alpha = alpha;
        this.qLEScan.setAlpha(alpha);
    }

    public double getGamma() {
        return gamma;
    }

    public void setGamma(double gamma) {
        this.gamma = gamma;
        this.qLEScan.setGamma(gamma);
    }

    public double getEpsilon() {
        return epsilon;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
        this.qLEScan.setEpsilon(epsilon);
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
