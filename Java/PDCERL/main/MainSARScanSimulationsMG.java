package pdcerl.main;

import pdcerl.model.Solution;
import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.singleobjective.SARScan;
import pdcerl.resources.ReadFile;
import pdcerl.resources.Resource;
import pdcerl.resources.WriterFile;

import java.util.Locale;

public class MainSARScanSimulationsMGChagas {

    public static void main (String [] args) {

        System.out.println("SAR Scan for Irregular Spatial Cluster Detection");
        Locale.setDefault(Locale.US);

        int numberSimulationsH0 = 999;

        String prefix = "../data/";
        ReadFile manageFile = new ReadFile(prefix + "MAP_MG_CHAGAS.txt");
        StudyMap studyMap = manageFile.generateStudyMap();

        int episodes = 1000;
        int steps = 171;

        double alpha = 0.9683;
        double gamma = 0.4994;
        double epsilon = 0.0106;

        System.out.println("Simulation H1");

        SARScan sARScan = new SARScan(studyMap, episodes, steps, alpha, gamma, epsilon, false);
        sARScan.execute();

        Solution solution = sARScan.returnBestEnvironment();
        System.out.println(solution);

        WriterFile writerFile = new WriterFile();
        writerFile.createWriterFile("MAP_MG_CHAGAS_SIMULATIONS.txt");

        writerFile.printWriterFile(solution.getVertices());
        writerFile.printWriterFile(solution.getScanStatisticsValue());
        writerFile.printWriterFile(sARScan.getRunTime());

        String fileCases = prefix + "MAP_MG_CHAGAS_H0_999.txt";

        for (int i = 0; i < numberSimulationsH0; i++) {

            System.out.println("Simulation H0: " + (i + 1));

            StudyMap studyMapH0 = Resource.loadFileCases(studyMap, fileCases, i);

            sARScan = new SARScan(studyMapH0, episodes, steps, alpha, gamma, epsilon, false);
            sARScan.execute();

            solution = sARScan.returnBestEnvironment();

            writerFile.printWriterFile(solution.getVertices());
            writerFile.printWriterFile(solution.getScanStatisticsValue());
            writerFile.printWriterFile(sARScan.getRunTime());

        }

        writerFile.closeWriterFile();
    }

}
