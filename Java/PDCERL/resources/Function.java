package pdcerl.resources;

import pdcerl.model.Point;
import pdcerl.model.StudyMap;
import pdcerl.model.Unit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Function implements IConstant{

    public static double euclideanDistance(Point a, Point b) {
        return Math.sqrt((a.getX() -b.getX()) * (a.getX() -b.getX()) + (a.getY() -b.getY()) * (a.getY() -b.getY()));
    }

    public static double logarithmLikelihoodRatio(double P, double C, double pz, double cz) {
        if (cz > ((C/P) * pz)) {
            return cz*Math.log(cz/(pz*C/P))+(C-cz)* Math.log((C-cz)/(C-(pz*C/P)));
        } else {
            return IConstant.PENALTY_VALUE;
        }
    }

    public static double scanStatisticsEvaluation(StudyMap studyMap, List<Integer> zone) {

        double pz = 0d;
        double cz = 0d;

        for (Integer unit : zone) {
            pz = studyMap.getUnits().get(unit).getPopulation() + pz;
            cz = studyMap.getUnits().get(unit).getCases() + cz;
        }

        return Function.logarithmLikelihoodRatio(studyMap.getPopulation(), studyMap.getCases(), pz, cz);
    }

    public static double average (double [] values) {
        return Arrays.stream(values).average().orElse(0.0);
    }

    public static double standardDeviation (double [] values) {
        double average = Function.average(values);
        return Math.sqrt(Arrays.stream(values)
                .map(runTime -> Math.pow(runTime - average, 2))
                .average().orElse(0.0));
    }

    public static double standardError (double [] values) {
        return standardDeviation(values)/Math.sqrt(values.length);
    }

    public static double penaltyFunctionEvaluation(StudyMap studyMap, List<Integer> zone, int penaltyFunction) {

        if (penaltyFunction == 1) {
            return Function.dispersionPenalty(studyMap.getUnits(), zone);
        } else if (penaltyFunction == 2){
            return Function.geometricCompactnessPenalty(studyMap, zone);
        } else {
            return Function.graphDepthPenalty(studyMap, zone);
        }

    }

    public static double dispersionPenalty(List<Unit> units, List<Integer> vertices) {

        double max_x = Double.NEGATIVE_INFINITY;
        double min_x = Double.POSITIVE_INFINITY;
        double max_y = Double.NEGATIVE_INFINITY;
        double min_y = Double.POSITIVE_INFINITY;

        for (Integer v : vertices) {
            Point centroid = units.get(v).getCentroid();

            max_x = Math.max(max_x, centroid.getX());
            min_x = Math.min(min_x, centroid.getX());
            max_y = Math.max(max_y, centroid.getY());
            min_y = Math.min(min_y, centroid.getY());
        }

        double d1 = max_x - min_x;
        double d2 = max_y - min_y;

        if (d1 + d2 != 0.0) {
            return -2.0 * (d1 * d2) / (d1 + d2); // Harmonic mean.
        } else {
            return 0.0;
        }
    }

    public static double hyperVolumeIndicator(List<Point> pointsList, Point referencePoint) {

        if (!pointsList.isEmpty()) {

            double dominatedVolume = 0.0;

            double[] minCoordinates = new double[Point.NUMBER_DIMENSIONS];
            Arrays.fill(minCoordinates, Double.POSITIVE_INFINITY);

            for (Point p : pointsList) {
                for (int i = 0; i < Point.NUMBER_DIMENSIONS; i++)
                    minCoordinates[i] = Math.min(minCoordinates[i], p.getCoordinate(i));
            }

            double rectangleVolume = 1.0;
            for (int i = 0; i < Point.NUMBER_DIMENSIONS; i++)
                rectangleVolume *= (referencePoint.getCoordinate(i) - minCoordinates[i]);

            for (Point p : pointsList) {
                double subVolume = 1.0;
                for (int i = 0; i < Point.NUMBER_DIMENSIONS; i++)
                    subVolume *= (p.getCoordinate(i) - minCoordinates[i]);
                dominatedVolume += subVolume;
            }

            return dominatedVolume - rectangleVolume;

        } else {
            return 0.0;
        }
    }

    public static boolean checkDominanceRelationship (Point point1, Point point2, int penaltyFunction) {

        if (penaltyFunction == IConstant.DISPERSION_FUNCTION) {

            return ((point1.getX() > point2.getX()) && (point1.getY() <= point2.getY())) ||
                    ((point1.getX() >= point2.getX()) && (point1.getY() < point2.getY()));        

        } else {

            return ((point1.getX() > point2.getX()) && (point1.getY() >= point2.getY())) ||
                    ((point1.getX() >= point2.getX()) && (point1.getY() > point2.getY()));

        }

    }

}
