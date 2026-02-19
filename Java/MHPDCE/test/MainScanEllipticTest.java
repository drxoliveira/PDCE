package mhpdce.test;

import mhpdce.method.EllipticScan;
import mhpdce.model.StudyMap;
import mhpdce.resources.ReadFile;
import mhpdce.resources.Resource;

public class MainScanEllipticTest {

    public static void main (String [] args) {

        System.out.println("Elliptic Scan  for Irregular Spatial Cluster Detection.");

        ReadFile manageFile = new ReadFile("../data/");
        StudyMap studyMap = manageFile.generateStudyMap();

        double [] eccentricity = {1.0, 1.5, 2.0, 3.0, 4.0};
        int [] numberAngles = {1, 4, 6, 9, 12};
        double windowSize = 0.20;
        boolean verbose = false;

        EllipticScan ellipticScan = new EllipticScan(studyMap, eccentricity, numberAngles, windowSize, verbose);
        ellipticScan.execute();

        Resource.printSolutions(ellipticScan.getSolutionList());

    }

}
