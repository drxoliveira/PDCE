package pdcerl.test;

import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.multiobjective.PQLScanCN;
import pdcerl.reinforcementlearning.multiobjective.ParetoQLearningCN;
import pdcerl.resources.ReadFile;
import pdcerl.resources.Resource;

import java.util.Locale;

public class MainPQLScanCNTest {

    public static void main (String [] args) {

        System.out.println("PQL Scan for Connected Irregular Spatial Cluster Detection");
        Locale.setDefault(Locale.US);

        ReadFile manageFile = new ReadFile("../data/...");
        StudyMap studyMap = manageFile.generateStudyMap();

        int episodes = 10;
        int steps = 0;

        double gamma = 0;
        double epsilon = 0;
        int penaltyFunction = 1;

       PQLScanCN pqlScanCN = new PQLScanCN(studyMap, episodes, steps, gamma, epsilon,penaltyFunction, false);
       pqlScanCN.execute();

       Resource.printSolutions(pqlScanCN.getQSet());
       System.out.printf("HyperVolume Indicator: %.4f \n", pqlScanCN.getHVI());
       System.out.println("Count: " + pqlScanCN.getCount());
       System.out.printf("Runtime: %.4f seconds.", pqlScanCN.getRunTime());

    }

}
