package pdcerl.reinforcementlearning.multiobjective;

import pdcerl.model.StudyMap;
import pdcerl.model.Unit;
import pdcerl.resources.Resource;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

// -----------------------------------------------------------------------------
// PQL Scan for Multi-objective Irregular Spatial Cluster Detection
// -----------------------------------------------------------------------------

public class PQLScan {

    private final StudyMap studyMap;
    public int episodes;
    public int steps;
    public double gamma;
    public double epsilon;
    public int penalty;
    public boolean verbose;
    private List<Q> qSet;
    public int count;
    public double hvi;
    private double runTime;

    public PQLScan (StudyMap studyMap, int episodes, int steps, double gamma, double epsilon, int penalty,
                    boolean verbose) {

        this.studyMap = studyMap;
        this.episodes = episodes;
        this.steps = steps;
        this.gamma = gamma;
        this.epsilon = epsilon;
        this.penalty = penalty;
        this.verbose = verbose;
        this.count = 0;
        this.hvi = 0.0;


        this.qSet = new LinkedList<>();
    }

    public void execute () {

        List<ParetoQLearning> paretoQLearningList = new ArrayList<>();

        for (Unit unit: studyMap.getUnits()) {          

            ParetoQLearning paretoQLearning = new ParetoQLearning(studyMap, unit, episodes, steps, gamma, epsilon,
                    penalty, verbose);

            paretoQLearningList.add(paretoQLearning);            

        }

        long startTime = System.currentTimeMillis();

        paretoQLearningList.parallelStream().forEach(ParetoQLearning::executeTrainingTest);

        this.setQSet(this.returnNonDominatedSet(paretoQLearningList));

        this.setRunTime((double)(System.currentTimeMillis() -startTime) / 1000.0);

        this.setHVI(Resource.calculateHyperVolumeIndicator(this.getQSet()));

        for (ParetoQLearning paretoQLearning: paretoQLearningList)
            this.setCount(this.getCount() + paretoQLearning.getCount());

    }

    public void execute (int maxCount) {

        List<ParetoQLearning> paretoQLearningList = new ArrayList<>();

        for (Unit unit: studyMap.getUnits()) {

            ParetoQLearning paretoQLearning = new ParetoQLearning(studyMap, unit, episodes, steps, gamma, epsilon,
                    penalty, verbose);

            paretoQLearningList.add(paretoQLearning);

        }

        long startTime = System.currentTimeMillis();

        paretoQLearningList.parallelStream()
                .forEach(p -> p.executeTrainingTest(maxCount));

        this.setQSet(this.returnNonDominatedSet(paretoQLearningList));

        this.setRunTime((double)(System.currentTimeMillis() -startTime) / 1000.0);

        this.setHVI(Resource.calculateHyperVolumeIndicator(this.getQSet()));

        for (ParetoQLearning paretoQLearning: paretoQLearningList)
            this.setCount(this.getCount() + paretoQLearning.getCount());

    }

    private List<Q> returnNonDominatedSet(List<ParetoQLearning> paretoQLearningList) {

        List<Q> qList = new LinkedList<>();

        for (ParetoQLearning paretoQLearning: paretoQLearningList) {
            for (Q qX: paretoQLearning.getTarget())
               if (Resource.checkQNotInQSetList(qList, qX))
                    qList.add(qX);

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
