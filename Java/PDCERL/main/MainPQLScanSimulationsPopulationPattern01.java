package pdcerl.main;

import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.multiobjective.PQLScan;
import pdcerl.resources.ReadFile;
import pdcerl.resources.Resource;
import pdcerl.resources.WriterFile;

import java.util.Locale;

public class MainPQLScanSimulationsPopulationPattern01 {

    private static final int episodes = 10;
    private static final int steps = 18;

    private static final double gamma = 0;
    private static final double epsilon = 0;
    private static final int penaltyFunction = 1;

    public static void executeNullHypothesisSimulations(StudyMap studyMap, String fileCases, int numberSimulations, String cluster) {

        System.out.println("Null Hypothesis Simulations");

        WriterFile writerFile1 = new WriterFile();
        writerFile1.createWriterFile("Simulations_" + cluster);

        WriterFile writerFile2 = new WriterFile();
        writerFile2.createWriterFile("NumberSolutions_" + cluster);

        for(int simulation = 0; simulation < numberSimulations; simulation++) {

           if (simulation % 1000 == 0) {
                System.out.println("Simulation: " + (simulation + 1));
           }

            StudyMap studyMapH0 = Resource.loadFileCases(studyMap, fileCases, simulation);

            PQLScan pQLScan = new PQLScan(studyMapH0, episodes, steps, gamma, epsilon,penaltyFunction, false);
            pQLScan.execute();

            writerFile1.printWriterFile(pQLScan.getQSet(), pQLScan.getRunTime());
            writerFile2.printWriterFile(pQLScan.getCount());

        }

        writerFile1.closeWriterFile();
        writerFile2.closeWriterFile();

    }

    public static void executeAlternativeHypothesisSimulations(StudyMap studyMap, String fileCases, int numberSimulations, String cluster) {

        System.out.println("-------------------------------------------------------");
        System.out.println("Alternative Hypothesis Simulations: " + fileCases);

        WriterFile writerFile1 = new WriterFile();
        writerFile1.createWriterFile("Simulations_" + cluster);

        WriterFile writerFile2 = new WriterFile();
        writerFile2.createWriterFile("NumberSolutions_" + cluster);

        for(int simulation = 0; simulation < numberSimulations; simulation++) {

            if (simulation % 1000 == 0) {
                System.out.println("Simulation: " + (simulation + 1));
            }

            StudyMap studyMapH1 = Resource.loadFileCases(studyMap, fileCases, simulation);

            PQLScan pQLScan = new PQLScan(studyMapH1, episodes, steps, gamma, epsilon,penaltyFunction, false);
            pQLScan.execute();

            writerFile1.printWriterFile(pQLScan.getQSet(), pQLScan.getRunTime());
            writerFile2.printWriterFile(pQLScan.getCount());

        }

        writerFile1.closeWriterFile();
        writerFile2.closeWriterFile();

    }

    public static void main (String [] args) {

        System.out.println("PQL Scan Artificial Clusters Population Pattern 01 Simulations");
        Locale.setDefault(Locale.US);

        String prefix = "../data/";

        ReadFile manageFile = new ReadFile(prefix + "Map_Model02.txt");
        StudyMap studyMap = manageFile.generateStudyMap();
        studyMap.setCases(900);

        int numberSimulationsH0 = 10000;
        int numberSimulationsH1 = 5000;

        // Null Hypothesis Simulations.
        String cluster = "Null_Hypothesis_Model02.txt";
        String fileCases = prefix + cluster;
        executeNullHypothesisSimulations(studyMap, fileCases, numberSimulationsH0, cluster);

        // Alternative Hypothesis Simulations: Cluster A.
        cluster = "Cluster_A_Model02.txt";
        fileCases = prefix + cluster;
        // int [] clusterA = {28, 33, 34, 40, 45, 46, 52};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster B.
        cluster = "Cluster_B_Model02.txt";
        fileCases = prefix + cluster;
        // int [] clusterB = {16, 21, 22, 28, 33, 34, 40, 45, 46, 52};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster C.
        cluster = "Cluster_C_Model02.txt";
        fileCases = prefix + cluster;
        // int [] clusterC = {16, 28, 40, 52, 64, 76};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster D.
        cluster = "Cluster_D_Model02.txt";
        fileCases = prefix + cluster;
        // int [] clusterD = {23, 29, 34, 40, 45, 51};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster E.
        cluster = "Cluster_E_Model02.txt";
        fileCases = prefix + cluster;
        // int [] clusterE = {21, 23, 28, 29, 34, 40, 41, 45, 47};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster F.
        cluster = "Cluster_F_Model02.txt";
        fileCases = prefix + cluster;
        // int [] clusterF = {28, 29, 34, 35, 40, 42, 52};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster G.
        cluster = "Cluster_G_Model02.txt";
        fileCases = prefix + cluster;
        // int [] clusterG = {28, 33, 35, 40, 41, 45, 47, 53};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster H.
        cluster = "Cluster_H_Model02.txt";
        fileCases = prefix + cluster;
        // int [] clusterH = {27, 30, 33, 35, 39, 42, 45, 47};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

    }

}
