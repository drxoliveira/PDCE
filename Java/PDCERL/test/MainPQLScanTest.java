package pdcerl.test;

import pdcerl.model.StudyMap;

import pdcerl.reinforcementlearning.multiobjective.PQLScan;
import pdcerl.resources.ReadFile;
import pdcerl.resources.Resource;

import java.util.Locale;

public class MainPQLScanTest {

    public static void main (String [] args) {

        System.out.println("PQL Scan for Irregular Spatial Cluster Detection");
        Locale.setDefault(Locale.US);

        ReadFile manageFile = new ReadFile("../data/");
        StudyMap studyMap = manageFile.generateStudyMap();

        int episodes = 10;
        int steps = 0;

        double gamma = 0;
        double epsilon = 0;
        int penalty = 1;

        boolean verbose = false;

       PQLScan pQLScan = new PQLScan(studyMap, episodes, steps, gamma, epsilon, penalty, verbose);
       pQLScan.execute();

       Resource.printSolutions(pQLScan.getQSet());
       System.out.printf("HyperVolume Indicator: %.4f \n", pQLScan.getHVI());
       System.out.println("Count: " + pQLScan.getCount());
       System.out.printf("Runtime: %.4f seconds.", pQLScan.getRunTime());      

    }

}
