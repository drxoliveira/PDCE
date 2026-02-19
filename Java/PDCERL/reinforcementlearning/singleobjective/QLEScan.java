package pdcerl.reinforcementlearning.singleobjective;

import pdcerl.model.Solution;
import pdcerl.model.StudyMap;
import pdcerl.model.Unit;

import java.util.ArrayList;
import java.util.List;

// -----------------------------------------------------------------------------
//  QLE Scan for Irregular Spatial Cluster Detection
// -----------------------------------------------------------------------------

public class QLEScan {

    private final StudyMap studyMap;
    private final int episodes;
    private final int steps;
    private double alpha;
    private double gamma;
    private double epsilon;

    private List<QLearning> qLearningList;

    public boolean verbose;
    private double runTime;

    public QLEScan(StudyMap studyMap, int episodes, int steps, double alpha, double gamma, double epsilon,
                   boolean verbose) {

        this.studyMap = studyMap;
        this.episodes = episodes;
        this.alpha = alpha;
        this.steps = steps;
        this.gamma = gamma;
        this.epsilon = epsilon;
        this.verbose = verbose;
        this.qLearningList = new ArrayList<>();

    }

    public void execute () {

        this.qLearningList = new ArrayList<>();

        for (Unit unit: studyMap.getUnits()) {
            QLearning qLearning = new QLearning(studyMap, unit, episodes, steps, alpha, gamma, epsilon, verbose);
            qLearningList.add(qLearning);
        }

        long startTime = System.currentTimeMillis();
        qLearningList.parallelStream().forEach(QLearning::executeTrainingTest);
        this.setRunTime((double)(System.currentTimeMillis() - startTime)/ 1000.0);

    }

    public int returnIndexBestEnvironment() {

        double maxValue = 0.0;
        int index = 0;
        int indexMaxValue = 0;

        for (QLearning qLearning: this.qLearningList) {

            if (qLearning.getEnvironment().getScanStatisticsValue() > maxValue) {
                maxValue = qLearning.getEnvironment().getScanStatisticsValue();
                indexMaxValue = index;
            }

            index++;
        }

        return indexMaxValue;
    }

    public Solution returnBestEnvironment() {

        double maxValue = 0.0;
        int index = 0;
        int indexMaxValue = 0;

        for (QLearning qLearning: this.qLearningList) {
            if (qLearning.getEnvironment().getScanStatisticsValue() > maxValue) {
                maxValue = qLearning.getEnvironment().getScanStatisticsValue();
                indexMaxValue = index;
            }
            index++;
        }

        Solution solution = new Solution();
        solution.copy(this.qLearningList.get(indexMaxValue).getEnvironment());

        return solution;
    }

    public List<QLearning> getQLearningList() {
        return qLearningList;
    }

    public double getRunTime() {
        return runTime;
    }

    public void setRunTime(double runTime) {
        this.runTime = runTime;
    }

    public void setAlpha(double alpha) {
        this.alpha = alpha;
    }

    public void setGamma(double gamma) {
        this.gamma = gamma;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
    }

    public double getAlpha() {
        return alpha;
    }

    public double getGamma() {
        return gamma;
    }

    public double getEpsilon() {
        return epsilon;
    }

}
