package mhpdce.method;

import mhpdce.model.Solution;
import mhpdce.model.StudyMap;
import mhpdce.model.Unit;
import mhpdce.resources.Function;
import mhpdce.resources.Resource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class EllipticScan {

    private final StudyMap studyMap;

    private final double [] eccentricity;
    private final int [] numberAngles;

    private final double windowSize;

    private List<Solution> solutionList;
    private final Solution bestSolution;

    private double [][]  angles;

    private final boolean verbose;
    private double runTime;

    public record Pair(int index, double value) implements Comparable<Pair> {

        @Override
            public int compareTo(Pair other) {
                return Double.compare(this.value, other.value);
            }

        }

     public EllipticScan(StudyMap studyMap, double [] eccentricity,  int [] numberAngles, double windowSize,
                         boolean verbose) {

         this.studyMap = studyMap;
         this.eccentricity = eccentricity;
         this.numberAngles = numberAngles;
         this.windowSize = windowSize;
         this.verbose = verbose;
         this.bestSolution = new Solution();
         this.solutionList = new ArrayList<>();
     }

    public void execute() {

        long startTime = System.currentTimeMillis();

        this.generateAngles();

        this.generateEllipticWindowSolution();

        this.setRunTime((double)(System.currentTimeMillis() - startTime)/ 1000.0);

        if (verbose) {
            System.out.println(this.bestSolution);
            System.out.println("Runtime: " + this.getRunTime() + " seconds");
        }

    }

    private void generateAngles() {

         int e = this.eccentricity.length;
         int a = Arrays.stream(this.numberAngles).max().getAsInt();

        this.angles = new double[e][a];

        for (int i = 0; i < e; i++ ) {
            for (int j = 0; j < this.numberAngles[i]; j++)
                this.angles[i][j] = (Math.PI * j) / this.numberAngles[i];
        }

    }

    private void generateEllipticWindowSolution() {

        List<Unit> units = this.studyMap.getUnits();
        int totalUnits = this.studyMap.getTotalUnits();
        double sizeWindow = Math.round(totalUnits * this.windowSize);

        double centerX = 0.0;
        double centerY = 0.0;
        for (Unit unit : units) {
            centerX += unit.getCentroid().getX();
            centerY += unit.getCentroid().getY();
        }
        centerX /= totalUnits;
        centerY /= totalUnits;

        double[] coordinateX = new double[totalUnits];
        double[] coordinateY = new double[totalUnits];

        for (int i = 0; i < this.eccentricity.length; i++) {
            double ecc = this.eccentricity[i];
            for (int j = 0; j < this.numberAngles[i]; j++) {

                double angle = this.angles[i][j];
                double cosAngle = Math.cos(angle);
                double sinAngle = Math.sin(angle);

                for (int k = 0; k < totalUnits; k++) {
                    double cx = units.get(k).getCentroid().getX();
                    double cy = units.get(k).getCentroid().getY();
                    double dx = cx - centerX;
                    double dy = cy - centerY;

                    double rotatedX = centerX + cosAngle * dx + sinAngle * dy;
                    double rotatedY = centerY - sinAngle * dx + cosAngle * dy;

                    coordinateX[k] = centerX + (rotatedX - centerX) * ecc;
                    coordinateY[k] = rotatedY;
                }


                for (int l = 0; l < totalUnits; l++) {

                    Pair[] distancePairs = new Pair[totalUnits];

                    for (int m = 0; m < totalUnits; m++) {
                        double dx = coordinateX[l] - coordinateX[m];
                        double dy = coordinateY[l] - coordinateY[m];

                        double distance = (l == m) ? 0.0 : Math.sqrt(dx * dx + dy * dy);
                        distancePairs[m] = new Pair(m, distance);
                    }

                    Arrays.sort(distancePairs);

                    for (int m = 0; m < sizeWindow; m++) {

                        List<Integer> vertices = new LinkedList<>();

                        for (int n = 0; n <=m; n++ ) {
                            int neighborIndex = distancePairs[n].index();
                            vertices.add(neighborIndex);
                        }

                        Solution solution = new Solution();
                        solution.setVertices(vertices);

                        double scanVal = Function.scanStatisticsEvaluation(this.studyMap, vertices);
                        solution.setScanStatisticsValue(scanVal);

                        if (bestSolution.getScanStatisticsValue() < scanVal) {
                            bestSolution.copy(solution);
                        }

                        this.solutionList.add(solution);

                    }

                }

                this.solutionList = Resource.getNonDominatedSolutions(studyMap, solutionList, 1);
            }
        }
    }

    public List<Solution> getSolutionList() {
        return solutionList;
    }


    public Solution getBestSolution() {
        return bestSolution;
    }


    public double getRunTime() {
        return runTime;
    }

    public void setRunTime(double runTime) {
        this.runTime = runTime;
    }
}
