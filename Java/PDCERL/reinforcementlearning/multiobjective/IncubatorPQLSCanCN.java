package pdcerl.reinforcementlearning.multiobjective;

public class IncubatorPQLSCanCN {

    private PQLScanCN pqlScanCN;
    private double average;

    private double gamma;
    private double epsilon;

    private double velocityGamma;
    private double velocityEpsilon;

    public IncubatorPQLSCanCN() {

    }

    public IncubatorPQLSCanCN(PQLScanCN pqlScanCN, double gamma, double epsilon) {

        this.pqlScanCN = pqlScanCN;
        this.gamma   = gamma;
        this.epsilon = epsilon;

    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }

    public PQLScanCN getPQLScanCN() {
        return pqlScanCN;
    }

    public double getGamma() {
        return gamma;
    }

    public void setGamma(double gamma) {
        this.gamma = gamma;
        this.pqlScanCN.setGamma(gamma);
    }

    public double getEpsilon() {
        return epsilon;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
        this.pqlScanCN.setEpsilon(epsilon);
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

