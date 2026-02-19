package pdcerl.reinforcementlearning.multiobjective;

import pdcerl.model.Point;
import pdcerl.model.StudyMap;
import pdcerl.model.Unit;
import pdcerl.resources.Function;
import pdcerl.resources.IConstant;
import pdcerl.resources.Resource;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

// -----------------------------------------------------------------------------
// Pareto Q-Learning for Connected Multi-objective Irregular Spatial Cluster Detection
// -----------------------------------------------------------------------------

public class ParetoQLearningCN implements IConstant {

    public StudyMap studyMap;
    public Unit unit;

    public List<Q> qSet;
    public List<List<Q>> qSetList;
    public List<Q> nd;
    public List<Q> target;

    private final double[][] r1; // scan statistics values [states, actions]
    private final double[][] r2; // penalty function values [states, actions]

    private List<Integer> states;

    public int episodes;
    public int steps;
    public double gamma;
    public double epsilon;
    public double currentEpsilon;

    public int numberStates;

    public int penaltyFunction;
    public boolean verbose;

    public int count;
    public double runTime;

    public ParetoQLearningCN(StudyMap studyMap, Unit unit, int episodes, int steps, double gamma, double epsilon,
                             int penaltyFunction, boolean verbose) {

        this.studyMap = studyMap;
        this.unit = unit;
        this.episodes = episodes;
        this.steps = steps;
        this.gamma = gamma;
        this.epsilon = epsilon;
        this.currentEpsilon = IConstant.MAX_EPSILON;

        this.numberStates = this.studyMap.getTotalUnits();

        this.r1 = new double[this.steps + 1][IConstant.NUMBER_ACTIONS];
        this.r2 = new double[this.steps + 1][IConstant.NUMBER_ACTIONS];

        this.penaltyFunction = penaltyFunction;
        this.verbose = verbose;
        this.count = 0;

        this.initStates(-1);
    }

    public int initStates(int sign) {

        if (sign < 0) {

            this.states = new ArrayList<>();

            for (int i = 0; i < this.steps + 1; i++) {
                this.states.add(this.studyMap.getMapOfUnitsShortestDistanceByUnit().get(this.unit.getId()).get(i));
            }

            return -1;

        } else {
            return this.states.get(sign);
        }
    }

    public void training() {

        long startTime = System.currentTimeMillis();

        this.initQSet();

        for (int episode = 0; episode < this.episodes; episode++) {

            int state = this.returnNextState(0);

            for (int step = 0; step < this.steps; step++) {

                int action = this.actionSelectionMethod(state, step);

                int nstate = this.takeActionObserveNewStateReward(action, step);

                this.updateND(action, nstate, step);

                this.updateQSet();

                state = nstate;

            }

            if (this.verbose) {
                System.out.println("Episode: " + (episode + 1) + ", qSet: " + this.qSet.size() + ", HVI: "
                        + Resource.calculateHyperVolumeIndicator(this.qSet));
            }

        }

        this.setRunTime((double) (System.currentTimeMillis() - startTime) / 1000.0);

        if (this.verbose) {
            Resource.printSolutions(this.qSet);
            System.out.println("Runtime Training: " + this.getRunTime() + " seconds.");
        }

    }

    public void initQSet() {

        this.qSet = new LinkedList<>();


        for (int i = 0; i < this.steps; i++) {

            Q q = new Q(this.getSteps(), IConstant.NUMBER_ACTIONS);

            for (int j = 0; j <= i ; j++) {

                q.getEnvironment().getVertices().add(this.states.get(j));

                this.updateObjectivesEnvironment(q);

                q.getQ1()[j][IConstant.ACTION_ONE] = this.gamma * q.getEnvironment().getScanStatisticsValue();
                q.getQ2()[j][IConstant.ACTION_ONE] = this.gamma * q.getEnvironment().getPenaltyFunctionValue();

            }

            this.qSet.add(q);

        }

    }

    public int returnNextState(int sign) {
        return initStates(sign);
    }


    public void updateObjectivesEnvironment(Q q) {

        q.getEnvironment().setScanStatisticsValue(
                Function.scanStatisticsEvaluation(this.studyMap, q.getEnvironment().getVertices()));

        q.getEnvironment().setPenaltyFunctionValue(
                Function.penaltyFunctionEvaluation(this.studyMap, q.getEnvironment().getVertices(), this.penaltyFunction));

    }

    public int actionSelectionMethod(int state, int step) {

        this.qSetList = new ArrayList<>();

        List<Double> evaluations = new ArrayList<>(IConstant.NUMBER_ACTIONS);

        for (int action = 0; action < IConstant.NUMBER_ACTIONS; action++) {

            List<Q> qSet = Resource.defineNDQSet(this.defineQSet(state, action, step));
            Double evaluation = Resource.calculateHyperVolumeIndicator(qSet);

            this.qSetList.add(qSet);
            evaluations.add(evaluation);
        }

        return this.epsilonGreedyActionSelectionMethod(evaluations);
    }


    public List<Q> defineQSet(int state, int action, int step) {

        List<Q> qSet = new LinkedList<>();
        boolean check = false;

        if (this.qSet.isEmpty()) {

            Q qX = new Q(this.getSteps(), IConstant.NUMBER_ACTIONS);

            if (action == IConstant.ACTION_ONE) {
                qX.getEnvironment().getVertices().add(state);
                qX.getQ1()[step][IConstant.ACTION_ZERO] = 0.0;
                qX.getQ2()[step][IConstant.ACTION_ZERO] = 0.0;
                check = true;
            }

            if (check) {

                this.setCount(this.count + 1);

                this.updateObjectivesEnvironment(qX);

                if (Resource.checkEnvironmentValidity(qX.getEnvironment())) {
                    qX.setNewQ(true);
                    qSet.add(qX);
                }

            }

        } else {

            for (Q qX : this.qSet) {

                qSet.add(qX);

                Q qY = new Q(this.getSteps(), IConstant.NUMBER_ACTIONS);
                qY.copy(qX);

                check = false;

                if (action == IConstant.ACTION_ONE) {

                    if (!qY.getEnvironment().getVertices().contains(state)) {

                        qY.getEnvironment().getVertices().add(state);

                        if (!Resource.checkConnectionByDFS(this.studyMap, qY.getEnvironment().getVertices())) {
                            qY.getEnvironment().getVertices().remove((Integer) state);

                        } else {
                            qY.getQ1()[step][IConstant.ACTION_ZERO] = 0.0;
                            qY.getQ2()[step][IConstant.ACTION_ZERO] = 0.0;
                            check = true;
                        }

                    }

                } else {

                    if (qY.getEnvironment().getVertices().contains(state)) {

                        qY.getEnvironment().getVertices().remove((Integer) state);

                        if (!Resource.checkConnectionByDFS(this.studyMap, qY.getEnvironment().getVertices())) {
                            qY.getEnvironment().getVertices().add(state);

                        } else {
                            qY.getQ1()[step][IConstant.ACTION_ONE] = 0.0;
                            qY.getQ2()[step][IConstant.ACTION_ONE] = 0.0;
                            check = true;
                        }

                    }

                }

                if (check) {

                    this.setCount(this.count + 1);

                    this.updateObjectivesEnvironment(qY);

                    if (Resource.checkEnvironmentValidity(qY.getEnvironment()) &&
                            !qY.getEnvironment().getVertices().isEmpty()) {
                        if (Resource.checkQNotInQSetList(qSet, qY)) {
                            qY.setNewQ(true);
                            qSet.add(qY);
                        }
                    }

                }

            }

        }

        return qSet;
    }

    public int epsilonGreedyActionSelectionMethod(List<Double> evaluations) {

        Random random = new Random();

        int action;

        if (random.nextDouble() < this.currentEpsilon) {
            action = random.nextInt(2);
        } else {
            action = (evaluations.get(IConstant.ACTION_ZERO) >= evaluations.get(IConstant.ACTION_ONE))
                    ? IConstant.ACTION_ZERO
                    : IConstant.ACTION_ONE;
        }

        if ((this.currentEpsilon * IConstant.EPSILON_DECAY_PQL) > this.epsilon) {
            this.currentEpsilon *= IConstant.EPSILON_DECAY_PQL;
        } else {
            this.currentEpsilon = this.epsilon;
        }

        return action;
    }

    public int takeActionObserveNewStateReward(int action, int step) {

        this.qSet.clear();

        List<Q> sourceQSet = (action == IConstant.ACTION_ZERO)
                ? this.qSetList.get(IConstant.ACTION_ZERO)
                : this.qSetList.get(IConstant.ACTION_ONE);

        this.qSet.addAll(sourceQSet);

        this.qSetList.clear();

        double r1 = 0.0;
        double r2 = 0.0;
        double nsa = 0.0;

        for (Q qX : this.qSet) {
            if (qX.isNewQ()) {
                r1 += qX.getEnvironment().getScanStatisticsValue();
                r2 += qX.getEnvironment().getPenaltyFunctionValue();
                nsa++;
            }
        }

        if (nsa != 0) {
            this.r1[step][action] += (r1 - this.r1[step][action]) / nsa;
            this.r2[step][action] += (r2 - this.r2[step][action]) / nsa;
        }

        for (Q qX : this.qSet) {
            if (qX.isNewQ()) {
                qX.getQ1()[step][action] = this.r1[step][action];
                qX.getQ2()[step][action] = this.r2[step][action];
            }
            qX.setNewQ(false);
        }

        return this.returnNextState(step + 1);

    }


    public void updateND(int action, int nstate, int step) {

        List<Q> qSet1 = this.defineQSet(nstate, IConstant.ACTION_ONE, step + 1);
        this.updateQValues(qSet1, step, action, step + 1, IConstant.ACTION_ONE);

        List<Q> qSet2 = this.defineQSet(nstate, IConstant.ACTION_ZERO, step + 1);
        this.updateQValues(qSet2, step, action, step + 1, IConstant.ACTION_ZERO);

        this.nd = Resource.defineNDQSet(this.unionQSets(qSet1, qSet2));

    }

    private void updateQValues(List<Q> qSet, int state, int action, int nstate, int targetAction) {

        double r1 = 0.0;
        double r2 = 0.0;
        double nsa = 0.0;

        for (Q qX : qSet) {
            if (qX.isNewQ()) {
                r1 += qX.getEnvironment().getScanStatisticsValue();
                r2 += qX.getEnvironment().getPenaltyFunctionValue();
                nsa += 1.0;
            }
        }

        if (nsa != 0.0) {

            for (Q qX : qSet) {
                if (qX.isNewQ()) {
                    qX.getQ1()[nstate][targetAction] = this.r1[state][action] + this.gamma * r1 / nsa;
                    qX.getQ2()[nstate][targetAction] = this.r2[state][action] + this.gamma * r2 / nsa;
                }

            }

        }

    }

    public List<Q> unionQSets(List<Q> qSet1, List<Q> qSet2) {

        List<Q> qSet = new LinkedList<>(qSet1);

        for (Q qY : qSet2) {

            if (Resource.checkQNotInQSetList(qSet, qY)) {
                Q qX = new Q(this.getSteps(), IConstant.NUMBER_ACTIONS);
                qX.copy(qY);
                qSet.add(qX);
            }

        }

        return qSet;
    }

    public void updateQSet() {

        this.qSet.clear();

        for (Q qX : this.nd) {

            qX.setNewQ(false);
            this.qSet.add(qX);

        }

        this.nd.clear();

    }

    public void test() {

        this.target = new LinkedList<>();

        for (Q q : this.getQSet()) {

            Q qX = new Q(this.getSteps(), ParetoQLearningCN.NUMBER_ACTIONS);

            int state;

            for (int step = 0; step <= this.steps; step++) {

                state = this.returnNextState(step);

                Point point1 = new Point(q.getQ1()[step][IConstant.ACTION_ONE],
                        q.getQ2()[step][IConstant.ACTION_ONE]);

                Point point2 = new Point(q.getQ1()[step][IConstant.ACTION_ZERO],
                        q.getQ2()[step][IConstant.ACTION_ZERO]);

                if (Function.checkDominanceRelationship(point1, point2, this.penaltyFunction)) {
                    qX.getEnvironment().getVertices().add(state);
                }

            }

            this.updateObjectivesEnvironment(qX);

            this.target.add(qX);
        }

    }

    public void executeTrainingTest() {
        this.training();
        this.test();
    }

    public int getSteps() {
        return steps + 1;
    }

    public List<Q> getTarget() {
        return target;
    }

    public List<Q> getQSet() {
        return qSet;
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

}
