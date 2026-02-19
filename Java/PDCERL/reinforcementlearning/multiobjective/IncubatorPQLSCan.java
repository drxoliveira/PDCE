package pdcerl.reinforcementlearning.multiobjective;

public class IncubatorPQLSCan {

    private PQLScan pqlScan;
    private double average;

    private double gamma;
    private double epsilon;

    private double velocityGamma;
    private double velocityEpsilon;

    public IncubatorPQLSCan() {

    }

    public IncubatorPQLSCan(PQLScan pqlScan, double gamma, double epsilon) {

        this.pqlScan = pqlScan;
        this.gamma   = gamma;
        this.epsilon = epsilon;

    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }

    public PQLScan getPQLScan() {
        return pqlScan;
    }

    public void setPQLScan(PQLScan pqlScan) {
        this.pqlScan = pqlScan;
    }

    public double getGamma() {
        return gamma;
    }

    public void setGamma(double gamma) {
        this.gamma = gamma;
        this.pqlScan.setGamma(gamma);
    }

    public double getEpsilon() {
        return epsilon;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
        this.pqlScan.setEpsilon(epsilon);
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
                "gamma= %.4f; epsilon= %.4f; average= %.10f",
        gamma, epsilon, average
        );

    }

}

