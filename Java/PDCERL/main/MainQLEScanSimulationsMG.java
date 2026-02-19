package pdcerl.main;

import pdcerl.model.Solution;
import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.singleobjective.QLEScan;
import pdcerl.resources.ReadFile;
import pdcerl.resources.Resource;
import pdcerl.resources.WriterFile;

import java.util.Locale;

public class MainQLEScanSimulationsMGChagas {

    public static void main (String [] args) {

        System.out.println("QLE Scan for Irregular Spatial Cluster Detection");
        Locale.setDefault(Locale.US);

        int numberSimulationsH0 = 999;

        String prefix = "../data/";
        ReadFile manageFile = new ReadFile(prefix + "MAP_MG_CHAGAS.txt");
        StudyMap studyMap = manageFile.generateStudyMap();

        int episodes = 1000;
        int steps = 171;

        double alpha = 0.8697;
        double gamma = 0.5101;
        double epsilon = 0.0178;

        System.out.println("Simulation H1");

        QLEScan qLEScan = new QLEScan(studyMap, episodes, steps, alpha, gamma, epsilon, false);
        qLEScan.execute();

        Solution solution = qLEScan.returnBestEnvironment();
        System.out.println(solution);

        WriterFile writerFile = new WriterFile();
        writerFile.createWriterFile("MAP_MG_CHAGAS_SIMULATIONS.txt");

        writerFile.printWriterFile(solution.getVertices());
        writerFile.printWriterFile(solution.getScanStatisticsValue());
        writerFile.printWriterFile(qLEScan.getRunTime());

        String fileCases = prefix + "MAP_MG_CHAGAS_H0_999.txt";

        for (int i = 0; i < numberSimulationsH0; i++) {

            System.out.println("Simulation H0: " + (i + 1));

            StudyMap studyMapH0 = Resource.loadFileCases(studyMap, fileCases, i);

            qLEScan = new QLEScan(studyMapH0, episodes, steps, alpha, gamma, epsilon, false);
            qLEScan.execute();

            solution = qLEScan.returnBestEnvironment();

            writerFile.printWriterFile(solution.getVertices());
            writerFile.printWriterFile(solution.getScanStatisticsValue());
            writerFile.printWriterFile(qLEScan.getRunTime());

        }

        writerFile.closeWriterFile();
    }

}
