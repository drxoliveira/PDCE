package mhpdce.resources;

import mhpdce.model.Point;
import mhpdce.model.Solution;
import mhpdce.model.StudyMap;
import mhpdce.model.Unit;
import org.apache.commons.math3.stat.descriptive.rank.Percentile;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Resource {

    public static StudyMap loadFileCases(StudyMap studyMapX, String fileCases, int simulation) {

        StudyMap studyMapY = new StudyMap();
        studyMapY.copy(studyMapX);

        try {

            FileReader fileReader = new FileReader(fileCases);
            BufferedReader bufferedReader = new BufferedReader(fileReader);

            String [] stringArrayTemp = new String[studyMapY.getTotalUnits()];

            int i = 0;
            while (i <= simulation) {
                stringArrayTemp = bufferedReader.readLine().split(" ");
                i++;
            }
            int totalCases = 0;
            for (int j = 0; j < stringArrayTemp.length; j++) {
                int cases = Integer.parseInt(stringArrayTemp[j]);
                studyMapY.getUnits().get(j).setCases(cases);
                totalCases += cases;
            }
            studyMapY.setCases(totalCases);

            fileReader.close();
            bufferedReader.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        List<Double> unitsScanStatisticsEvaluation = new ArrayList<>();

        for (Unit unit: studyMapY.getUnits()) {
            List<Integer> vertices = new LinkedList<>();
            vertices.add(unit.getId());
            unitsScanStatisticsEvaluation.add(Function.scanStatisticsEvaluation(studyMapY, vertices));
        }
        studyMapY.setUnitsScanStatisticsEvaluation(unitsScanStatisticsEvaluation);

        return studyMapY;
    }

    public static double [] calculatePowerDetection(List<Solution> solutionListH0, List<Solution> solutionListH1,
                                                 double p) {

        int numberSimulationsH0 = solutionListH0.size();
        int numberSimulationsH1 = solutionListH1.size();

        double [] valuesH0 = new double [numberSimulationsH0];
        double [] valuesH1 = new double [numberSimulationsH1];

        for (int i = 0; i < numberSimulationsH0; i++) {
            valuesH0[i] = solutionListH0.get(i).getScanStatisticsValue();
        }

        for (int i = 0; i < numberSimulationsH1; i++) {
            valuesH1[i] = solutionListH1.get(i).getScanStatisticsValue();
        }

        Percentile percentile = new Percentile();
        double criticalValue = percentile.evaluate(valuesH0, p);

        double [] power = new double[numberSimulationsH1];

        for (int i = 0; i < numberSimulationsH1; i++) {
            if (valuesH1[i] > criticalValue) {
                power[i] = 1.0;
            }
        }

        return power;

    }

    public static List<Solution> returnSignificantSolutions (List<Solution> solutionListH0, List<Solution> solutionListH1,
                                                             double p) {

        int numberSimulationsH0 = solutionListH0.size();
        int numberSimulationsH1 = solutionListH1.size();

        double [] valuesH0 = new double [numberSimulationsH0];
        double [] valuesH1 = new double [numberSimulationsH1];

        for (int i = 0; i < numberSimulationsH0; i++) {
            valuesH0[i] = solutionListH0.get(i).getScanStatisticsValue();
        }

        for (int i = 0; i < numberSimulationsH1; i++) {
            valuesH1[i] = solutionListH1.get(i).getScanStatisticsValue();
        }

        Percentile percentile = new Percentile();
        double criticalValue = percentile.evaluate(valuesH0, p);

        List<Solution> solutionList = new LinkedList<>();

        for (int i = 0; i < numberSimulationsH1; i++) {
            if (valuesH1[i] > criticalValue) {
                Solution solution = new Solution();
                solution.copy(solutionListH1.get(i));
                solutionList.add(solution);
            }
        }

        return solutionList;
    }

    public static double [] calculatePrecision(StudyMap studyMap, List<Solution> solutionListH0,
                                               List<Solution> solutionListH1, int [] cluster, double p) {

        List<Solution> solutionList = Resource.returnSignificantSolutions(solutionListH0, solutionListH1, p);

        double [] precision = new double[solutionList.size()];

        int index = 0;
        for (Solution solution: solutionList) {

            double populationDetectedCluster = 0.0;
            for (Integer u: solution.getVertices())
                populationDetectedCluster += studyMap.getUnits().get(u).getPopulation();

            List<Integer> intersection = new LinkedList<>();

            for (Integer u: solution.getVertices())
                for (int v : cluster)
                    if (u == (v - 1))
                        intersection.add(u);

            double populationIntersection = 0.0;
            for (Integer u: intersection)
                populationIntersection += studyMap.getUnits().get(u).getPopulation();

            precision[index++] = populationIntersection/populationDetectedCluster;
        }

        return precision;
    }

    public static double [] calculateRecall (StudyMap studyMap, List<Solution> solutionListH0,
                                            List<Solution> solutionListH1, int [] cluster, double p) {

        List<Solution> solutionList = Resource.returnSignificantSolutions(solutionListH0, solutionListH1, p);

        double [] recall = new double[solutionList.size()];

        double populationRealCluster = 0.0;
        for (int v : cluster)
            populationRealCluster += studyMap.getUnits().get(v -1).getPopulation();


        int index = 0;
        for (Solution solution: solutionList) {

            List<Integer> intersection = new LinkedList<>();

            for (Integer u: solution.getVertices())
                for (int v : cluster)
                    if (u == (v - 1))
                        intersection.add(u);

            double populationIntersection = 0.0;
            for (Integer u: intersection)
                populationIntersection += studyMap.getUnits().get(u).getPopulation();

            recall[index++] = populationIntersection/populationRealCluster;
        }

        return recall;
    }

    public static double [] calculateAccuracy (StudyMap studyMap, List<Solution> solutionListH0,
                                                List<Solution> solutionListH1, int [] cluster, double p) {

        List<Solution> solutionList = Resource.returnSignificantSolutions(solutionListH0, solutionListH1, p);

        double [] accuracy = new double[solutionList.size()];

        int index = 0;
        for(Solution solution: solutionList) {

            Set<Integer> intersection1 = new HashSet<>();
            for (Integer u : solution.getVertices()) {
                for (int v : cluster) {
                    if (u == (v - 1)) {
                        intersection1.add(u);
                    }
                }
            }

            Set<Integer> notRealCluster = new HashSet<>();
            for (Unit unit : studyMap.getUnits()) {
                if (Arrays.stream(cluster).noneMatch(v -> unit.getId() == (v - 1))) {
                    notRealCluster.add(unit.getId());
                }
            }

            Set<Integer> notDetectedCluster = new HashSet<>();
            for (Unit unit : studyMap.getUnits()) {
                if (!solution.getVertices().contains(unit.getId())) {
                    notDetectedCluster.add(unit.getId());
                }
            }

            List<Integer> intersection2 = new LinkedList<>();

            for (Integer u: notRealCluster) {
                if (notDetectedCluster.contains(u)) {
                    intersection2.add(u);
                }
            }

            Set<Integer> union = new HashSet<>(intersection1);
            union.addAll(intersection2);

            double population = union.stream()
                    .mapToDouble(u -> studyMap.getUnits().get(u).getPopulation())
                    .sum();

            accuracy[index++] = population / studyMap.getPopulation();

        }

        return accuracy;
    }

    public static double [] calculateFScore (StudyMap studyMap, List<Solution> solutionListH0,
                                                List<Solution> solutionListH1, int [] cluster, double p) {

        List<Solution> solutionList = Resource.returnSignificantSolutions(solutionListH0, solutionListH1, p);

        double [] fScore = new double[solutionList.size()];

        double populationRealCluster = 0.0;
        for (int v : cluster)
            populationRealCluster += studyMap.getUnits().get(v -1).getPopulation();

        int index = 0;
        for (Solution solution: solutionList) {

            double populationDetectedCluster = 0.0;
            for (Integer u: solution.getVertices())
                populationDetectedCluster += studyMap.getUnits().get(u).getPopulation();

            List<Integer> intersection = new LinkedList<>();

            for (Integer u: solution.getVertices()) {
                for (int v : cluster)
                    if (u == (v - 1))
                        intersection.add(u);
            }

            double populationIntersection = 0.0;
            for (Integer u: intersection)
                populationIntersection += studyMap.getUnits().get(u).getPopulation();

            double recall = populationIntersection / populationRealCluster;
            double precision = populationIntersection / populationDetectedCluster;

            if (precision + recall != 0.0)
                fScore[index++] = 2.0 * ((precision * recall) / (precision + recall));
            else
                fScore[index++] = 0.0;
        }

        return fScore;
    }

    public static void dfs (StudyMap studyMap, List<Integer> vertices, Map<Integer, Integer> visited, int v) {

        visited.put(v, 1);

        for (Integer u : studyMap.getMapOfAdjacentUnitsByUnit().get(v))
            if (vertices.contains(u))
                if (visited.get(u) == -1)
                    dfs(studyMap, vertices, visited, u);

    }

    public static boolean checkConnectionByDFS (StudyMap studyMap, List<Integer> vertices) {

        Map<Integer, Integer> visited = new HashMap<>();

        if (!vertices.isEmpty()) {
            vertices.forEach((v) -> visited.put(v, -1));
            dfs(studyMap, vertices, visited, vertices.get(0));
        } else {
            return false;
        }

        boolean check = true;

        for (Integer v : vertices)
            if (visited.get(v) == -1) {
                check = false;
                break;
            }

        return check;
    }

    public static List<Integer> getRandomSample(int max, int size) {

        List<Integer> range = new ArrayList<>();
        for (int i = 0; i < max; i++) {
            range.add(i);
        }

        List<Integer> result = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < size; i++) {
            int randomIndex = random.nextInt(range.size());
            result.add(range.get(randomIndex));
            range.remove(randomIndex);
        }

        return result;
    }

    public static void printSolutions (List<Solution> solutions) {

        System.out.println(solutions.size());

        for (Solution solution: solutions) {
            Collections.sort(solution.getVertices());
            System.out.println(solution.getVertices().toString());
        }

        for (Solution solution: solutions)
            System.out.print(String.format("%.4f; %.4f%n", solution.getScanStatisticsValue(),
                    Math.abs(solution.getPenaltyFunctionValue())).replace(',', '.'));
    }

    public static boolean checkSolutionNotInList (List<Solution> solutions, Solution solution1) {

        boolean check = true;

        double x1 = solution1.getScanStatisticsValue();
        double y1 = solution1.getPenaltyFunctionValue();

        for (Solution solution2: solutions) {

            double x2 = solution2.getScanStatisticsValue();
            double y2 = solution2.getPenaltyFunctionValue();

            if (Double.compare(x1, x2) == 0 && Double.compare(y1, y2) == 0) {

                check = false;

                for(Integer v: solution1.getVertices()) {
                    if (!solution2.getVertices().contains(v)) {
                        check = true;
                        break;
                    }
                }

                for(Integer v: solution2.getVertices()) {
                    if (!solution1.getVertices().contains(v)) {
                        check = true;
                        break;
                    }
                }
            }

        }

        return check;

    }

    public static List<Integer> intersectionList(List<Integer> verticesX, List<Integer> verticesY) {

        List<Integer> list = new ArrayList<>();

        for (Integer x : verticesX)
            if (verticesY.contains(x))
                list.add(x);

        return list;

    }

    public static boolean checkDominanceRelationship (Solution solutionX, Solution solutionY) {

        return (solutionX.getScanStatisticsValue() > solutionY.getScanStatisticsValue() &&
                solutionX.getPenaltyFunctionValue() >= solutionY.getPenaltyFunctionValue()) ||
                (solutionX.getScanStatisticsValue() >= solutionY.getScanStatisticsValue() &&
                        solutionX.getPenaltyFunctionValue() > solutionY.getPenaltyFunctionValue()) ;
    }

    public static boolean checkSolutionConstraints(Solution solution, int sMax) {

        if (solution.getVertices().isEmpty()) return false;

        return solution.getVertices().size() <= sMax;

    }

    public static List<Solution> getNonDominatedSolutions (StudyMap studyMap,  List<Solution> solutionList, int penaltyFunction) {

        List<Solution> archive = new ArrayList<>();

        List<Solution> solutions = new ArrayList<>();

        for (Solution solutionX: solutionList) {

                Solution solutionY = new Solution();
                solutionY.copy(solutionX);
                solutionY.setPenaltyFunctionValue(Function.penaltyFunctionEvaluation(
                        studyMap, solutionY.getVertices(), penaltyFunction));
                solutions.add(solutionY);

        }

        List<Solution> solutionsSorted = new ArrayList<>(solutions.stream().sorted(
                (obj1, obj2) -> Double.compare(obj2.getScanStatisticsValue(),
                        obj1.getScanStatisticsValue())).toList());

        double bMax = Double.NEGATIVE_INFINITY;

        for (Solution solutionX: solutionsSorted) {
            if (solutionX.getPenaltyFunctionValue() > bMax) {

                Solution solutionY = new Solution();
                solutionY.copy(solutionX);

                archive.add(solutionY);
                bMax = solutionY.getPenaltyFunctionValue();
            }
        }

        return  archive;

    }

}
