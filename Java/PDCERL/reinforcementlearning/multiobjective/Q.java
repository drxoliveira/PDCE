package pdcerl.reinforcementlearning.multiobjective;

import pdcerl.model.Solution;

public class Q {

    private int numberActions;
    private int numberStates;
    private Solution environment;

    private double[][] q1; // scan statistics values
    private double[][] q2; // penalty values

    private boolean newQ;

    public Q () {
        this.environment = new Solution();
    }

    public Q(int numberStates, int numberActions) {

        this.environment = new Solution();

        this.numberStates = numberStates;
        this.numberActions = numberActions;

        this.q1 = new double[numberStates][numberActions];
        this.q2 = new double[numberStates][numberActions];

        this.newQ = true;

    }

    public int getNumberActions() {
        return numberActions;
    }

    public void setNumberActions(int numberActions) {
        this.numberActions = numberActions;
    }

    public int getNumberStates() {
        return numberStates;
    }

    public void setNumberStates(int numberStates) {
        this.numberStates = numberStates;
    }

    public Solution getEnvironment() {
        return environment;
    }

    public void setEnvironment(Solution environment) {
        this.environment = environment;
    }

    public double[][] getQ1() {
        return q1;
    }

    public void setQ1(double[][] q1) {
        this.q1 = q1;
    }

    public double[][] getQ2() {
        return q2;
    }

    public void setQ2(double[][] q2) {
        this.q2 = q2;
    }

    public boolean isNewQ() {
        return newQ;
    }

    public void setNewQ(boolean newQ) {
        this.newQ = newQ;
    }

    public void copy(Q q) {

        this.numberStates  = q.getNumberStates();
        this.numberActions = q.getNumberActions();

        this.environment.copy(q.getEnvironment());

        for (int i =0; i < this.numberStates; i++ ) {
            for (int j =0; j < this.numberActions; j++ ) {
                this.q1[i][j] = q.getQ1()[i][j];
                this.q2[i][j] = q.getQ2()[i][j];
            }
        }

        this.newQ = q.isNewQ();
    }

}

