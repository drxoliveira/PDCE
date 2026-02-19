package pdcerl.test;

import pdcerl.model.Solution;
import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.singleobjective.SARSA;
import pdcerl.reinforcementlearning.singleobjective.SARScan;
import pdcerl.resources.ReadFile;

import java.util.Locale;

public class MainSARScanTest {

    public static void main (String [] args) {

        System.out.println("SAR Scan for Irregular Spatial Cluster Detection");
        Locale.setDefault(Locale.US);

        ReadFile manageFile = new ReadFile("../data/...");
        StudyMap studyMap = manageFile.generateStudyMap();

        int episodes = 1000;
        int steps = 0;

        double alpha = 0;
        double gamma = 0;
        double epsilon = 0;

        SARScan sARScan = new SARScan(studyMap, episodes, steps, alpha, gamma, epsilon, false);
        sARScan.execute();

        Solution solution = sARScan.returnBestEnvironment();
        System.out.println(solution);   

    }

}
