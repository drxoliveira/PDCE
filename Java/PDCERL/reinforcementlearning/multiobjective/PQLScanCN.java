package pdcerl.reinforcementlearning.multiobjective;

import pdcerl.model.StudyMap;
import pdcerl.model.Unit;
import pdcerl.resources.Resource;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

// -----------------------------------------------------------------------------
// PQL Scan for Connected Multi-objective Irregular Spatial Cluster Detection
// -----------------------------------------------------------------------------

public class PQLScanCN {

    private final StudyMap studyMap;
    public int episodes;
    public int steps;
    public double gamma;
    public double epsilon;
    public int penaltyFunction;
    public boolean verbose;
    private List<Q> qSet;
    public int count;
    public double hvi;
    private double runTime;

    public PQLScanCN(StudyMap studyMap, int episodes, int steps, double gamma, double epsilon, int penaltyFunction,
                     boolean verbose) {

        this.studyMap = studyMap;
        this.episodes = episodes;
        this.steps = steps;
        this.gamma = gamma;
        this.epsilon = epsilon;
        this.penaltyFunction = penaltyFunction;
        this.verbose = verbose;
        this.count = 0;
        this.hvi = 0.0;

        this.qSet = new LinkedList<>();
    }

    public void execute () {

        List<ParetoQLearningCN> paretoQLearningCNList = new ArrayList<>();

        for (Unit unit: studyMap.getUnits()) {

            ParetoQLearningCN paretoQLearningCN = new ParetoQLearningCN (studyMap, unit, episodes, steps, gamma, epsilon,
                    penaltyFunction, verbose);
            paretoQLearningCNList.add(paretoQLearningCN);

        }

        long startTime = System.currentTimeMillis();

        paretoQLearningCNList.parallelStream().forEach(ParetoQLearningCN::executeTrainingTest);

        this.setQSet(this.returnNonDominatedSet(paretoQLearningCNList));

        this.setRunTime((double)(System.currentTimeMillis() -startTime) / 1000.0);

        this.setHVI(Resource.calculateHyperVolumeIndicator(this.getQSet()));

        for (ParetoQLearningCN paretoQLearningCN: paretoQLearningCNList) {
            this.setCount(this.getCount() + paretoQLearningCN.getCount());
        }

    }

    private List<Q> returnNonDominatedSet(List<ParetoQLearningCN> paretoQLearningCNList) {

        List<Q> qList = new LinkedList<>();

        for (ParetoQLearningCN paretoQLearningCN: paretoQLearningCNList) {

            for (Q qX: paretoQLearningCN.getTarget()) {

               if (Resource.checkQNotInQSetList(qList, qX)) {
                    qList.add(qX);
               }

            }

        }

        return Resource.defineNDQSet(qList);
    }

    public List<Q> getQSet() {
        return qSet;
    }

    public void setQSet(List<Q> qSet) {
        this.qSet = qSet;
    }

    public double getHVI() {
        return hvi;
    }

    public void setHVI(double hvi) {
        this.hvi = hvi;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getCount() {
        return count;
    }

    public double getRunTime() {
        return runTime;
    }

    public void setRunTime(double runTime) {
        this.runTime = runTime;
    }

    public double getGamma() {
        return gamma;
    }

    public void setGamma(double gamma) {
        this.gamma = gamma;
    }

    public double getEpsilon() {
        return epsilon;
    }

    public void setEpsilon(double epsilon) {
        this.epsilon = epsilon;
    }
    
}
