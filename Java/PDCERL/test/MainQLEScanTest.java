package pdcerl.test;

import pdcerl.model.Solution;
import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.singleobjective.QLEScan;
import pdcerl.reinforcementlearning.singleobjective.QLearning;
import pdcerl.resources.ReadFile;
import java.util.Locale;

public class MainQLEScanTest {

    public static void main (String [] args) {

        System.out.println("QLE Scan for Irregular Spatial Cluster Detection");
        Locale.setDefault(Locale.US);

        ReadFile manageFile = new ReadFile("../data/...");
        StudyMap studyMap = manageFile.generateStudyMap();

        int episodes = 1000;
        int steps = 0;

        double alpha = 0;
        double gamma = 0;
        double epsilon = 0;

        QLEScan qLEScan = new QLEScan(studyMap, episodes, steps, alpha, gamma, epsilon, false);
        qLEScan.execute();

        Solution solution = qLEScan.returnBestEnvironment();
        System.out.println(solution);

    }

}
