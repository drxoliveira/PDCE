package pdcerl.reinforcementlearning.singleobjective;

import pdcerl.model.Solution;
import pdcerl.model.StudyMap;
import pdcerl.model.Unit;

import java.util.ArrayList;
import java.util.List;

// -----------------------------------------------------------------------------
//  SARScan for Irregular Spatial Cluster Detection
// -----------------------------------------------------------------------------

public class SARScan {

    private final StudyMap studyMap;
    private final int episodes;
    private final int steps;
    private double alpha;
    private double gamma;
    private double epsilon;
    private final boolean verbose;
    private double runTime;

    private List<SARSA> sarsaList;

    public SARScan(StudyMap studyMap,int episodes, int steps, double alpha, double gamma, double epsilon,
                   boolean verbose) {

        this.studyMap = studyMap;
        this.episodes = episodes;
        this.alpha = alpha;
        this.steps = steps;
        this.gamma = gamma;
        this.epsilon = epsilon;
        this.verbose = verbose;
        this.sarsaList = new ArrayList<>();

    }

    public void execute() {

        this.sarsaList = new ArrayList<>();

        for (Unit unit: studyMap.getUnits()) {
            SARSA sarsa = new SARSA(studyMap, unit, episodes, steps, alpha, gamma, epsilon, verbose);
            this.sarsaList.add(sarsa);
        }

        long startTime = System.currentTimeMillis();
        this.sarsaList.parallelStream().forEach(SARSA::executeTrainingTest);
        this.setRunTime((double)(System.currentTimeMillis() - startTime)/ 1000.0);

    }

    public Solution returnBestEnvironment() {

        int index = 0;
        double maxValue = 0;
        int indexMaxValue = 0;

        for (SARSA sarsa : this.sarsaList) {
            if (sarsa.getEnvironment().getScanStatisticsValue() > maxValue) {
                maxValue = sarsa.getEnvironment().getScanStatisticsValue();
                indexMaxValue = index;
            }
            index++;
        }

        Solution solution = new Solution();
        solution.copy(this.sarsaList.get(indexMaxValue).getEnvironment());

        return solution;

    }

    public  int returnIndexBestEnvironment() {

        int index = 0;
        double maxValue = 0;
        int indexMaxValue = 0;

        for (SARSA sarsa: this.sarsaList) {
            if (sarsa.getEnvironment().getScanStatisticsValue() > maxValue) {
                maxValue = sarsa.getEnvironment().getScanStatisticsValue();
                indexMaxValue = index;
            }
            index++;
        }

        return indexMaxValue;
    }

    public List<SARSA> getSarsaList() {
        return sarsaList;
    }

    public double getRunTime() {
        return runTime;
    }

    public void setRunTime(double runTime) {
        this.runTime = runTime;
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

    public void setAlpha(double alpha) {
        this.alpha = alpha;
    }

    public void setGamma(double gamma) {
        this.gamma = gamma;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
    }

}
