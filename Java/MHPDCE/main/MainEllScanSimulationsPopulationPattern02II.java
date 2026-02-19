package mhpdce.main;

import mhpdce.method.EllipticScan;
import mhpdce.model.StudyMap;
import mhpdce.resources.ReadFile;
import mhpdce.resources.Resource;
import mhpdce.resources.WriterFile;


import java.util.Locale;

public class MainEllScanSimulationsPopulationPattern02II {

    public static void executeNullHypothesisSimulations(StudyMap studyMap, String fileCases, int numberSimulations, String cluster) {

        System.out.println("Null Hypothesis Simulations");

        double [] eccentricity = {1.0, 1.5, 2.0, 3.0, 4.0};
        int [] numberAngles = {1, 4, 6, 9, 12};
        double windowSize = 0.20;
        boolean verbose = false;

        int penaltyFunction = 1;

        WriterFile writerFile = new WriterFile();
        writerFile.createWriterFile("Simulations_" + cluster);


        for(int simulation = 0; simulation < numberSimulations; simulation++) {

            if (simulation % 1000 == 0) {
                System.out.println("Simulation: " + (simulation + 1));
            }

            StudyMap studyMapH0 = Resource.loadFileCases(studyMap, fileCases, simulation);

            EllipticScan ellipticScan = new EllipticScan(studyMapH0, eccentricity, numberAngles, windowSize, verbose);
            ellipticScan.execute();

            writerFile.printWriterFile(ellipticScan.getSolutionList(), ellipticScan.getRunTime());

        }

        writerFile.closeWriterFile();

    }

    public static void executeAlternativeHypothesisSimulations(StudyMap studyMap, String fileCases, int numberSimulations, String cluster) {

        System.out.println("-------------------------------------------------------");
        System.out.println("Alternative Hypothesis Simulations: " + fileCases);

        double [] eccentricity = {1.0, 1.5, 2.0, 3.0, 4.0};
        int [] numberAngles = {1, 4, 6, 9, 12};
        double windowSize = 0.20;
        boolean verbose = false;

        int penaltyFunction = 1;


        WriterFile writerFile = new WriterFile();
        writerFile.createWriterFile("Simulations_" + cluster);


        for(int simulation = 0; simulation < numberSimulations; simulation++) {

            if (simulation % 1000 == 0) {
                System.out.println("Simulation: " + (simulation + 1));
            }

            StudyMap studyMapH1 = Resource.loadFileCases(studyMap, fileCases, simulation);

            EllipticScan ellipticScan = new EllipticScan(studyMapH1, eccentricity, numberAngles, windowSize, verbose);
            ellipticScan.execute();

            writerFile.printWriterFile(ellipticScan.getSolutionList(), ellipticScan.getRunTime());

        }

        writerFile.closeWriterFile();

    }

    public static void main (String [] args) {

        System.out.println("NSGAII Scan Artificial Clusters Population Pattern 02 Simulations");
        Locale.setDefault(Locale.US);

        String prefix = "../data/";

        ReadFile manageFile = new ReadFile(prefix + "Map_Model04.txt");
        StudyMap studyMap = manageFile.generateStudyMap();
        studyMap.setCases(900);

        int numberSimulationsH0 = 10000;
        int numberSimulationsH1 = 5000;

        // Null Hypothesis Simulations.
        String cluster = "Null_Hypothesis_Model04.txt";
        String fileCases = prefix + cluster;
        executeNullHypothesisSimulations(studyMap, fileCases, numberSimulationsH0, cluster);

        // Alternative Hypothesis Simulations: Cluster A.
        cluster = "Cluster_A_Model04.txt";
        fileCases = prefix + cluster;
        // int [] clusterA = {28, 33, 34, 40, 45, 46, 52};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster B.
        cluster = "Cluster_B_Model04.txt";
        fileCases = prefix + cluster;
        // int [] clusterB = {16, 21, 22, 28, 33, 34, 40, 45, 46, 52};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster C.
        cluster = "Cluster_C_Model04.txt";
        fileCases = prefix + cluster;
        // int [] clusterC = {16, 28, 40, 52, 64, 76};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster D.
        cluster = "Cluster_D_Model04.txt";
        fileCases = prefix + cluster;
        // int [] clusterD = {23, 29, 34, 40, 45, 51};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster E.
        cluster = "Cluster_E_Model04.txt";
        fileCases = prefix + cluster;
        // int [] clusterE = {21, 23, 28, 29, 34, 40, 41, 45, 47};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster F.
        cluster = "Cluster_F_Model04.txt";
        fileCases = prefix + cluster;
        // int [] clusterF = {28, 29, 34, 35, 40, 42, 52};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster G.
        cluster = "Cluster_G_Model04.txt";
        fileCases = prefix + cluster;
        // int [] clusterG = {28, 33, 35, 40, 41, 45, 47, 53};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster H.
        cluster = "Cluster_H_Model04.txt";
        fileCases = prefix + cluster;
        // int [] clusterH = {27, 30, 33, 35, 39, 42, 45, 47};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

    }

}
