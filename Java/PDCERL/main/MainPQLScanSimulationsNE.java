package pdcerl.main;

import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.multiobjective.PQLScan;
import pdcerl.resources.ReadFile;
import pdcerl.resources.Resource;
import pdcerl.resources.WriterFile;

import java.util.Locale;

public class MainPQLScanSimulationsNE {

    private static final int episodes = 10;
    private static final int steps = 49;

    private static final double gamma = 0.8551;;
    private static final double epsilon = 0.2903;
    private static final int penaltyFunction = 1;


    public static void executeNullHypothesisSimulations(StudyMap studyMap, String fileCases, int numberSimulations, String cluster) {

        System.out.println("Null Hypothesis Simulations");

        WriterFile writerFile = new WriterFile();
        writerFile.createWriterFile("Simulations_" + cluster);

        WriterFile writerFile2 = new WriterFile();
        writerFile2.createWriterFile("NumberSolutions_" + cluster);

        for(int simulation = 0; simulation < numberSimulations; simulation++) {

            if (simulation % 1000 == 0)
                System.out.println("Simulation: " + (simulation + 1));

            StudyMap studyMapH0 = Resource.loadFileCases(studyMap, fileCases, simulation);

            PQLScan pQLScan = new PQLScan(studyMapH0, episodes, steps, gamma, epsilon,penaltyFunction, false);
            pQLScan.execute();

            writerFile.printWriterFile(pQLScan.getQSet(), pQLScan.getRunTime());
            writerFile2.printWriterFile(pQLScan.getCount());

        }

        writerFile.closeWriterFile();
        writerFile2.closeWriterFile();

    }

    public static void executeAlternativeHypothesisSimulations(StudyMap studyMap, String fileCases, int numberSimulations, String cluster) {

        System.out.println("-------------------------------------------------------");
        System.out.println("Alternative Hypothesis Simulations: " + fileCases);

        WriterFile writerFile = new WriterFile();
        writerFile.createWriterFile("Simulations_" + cluster);

        WriterFile writerFile2 = new WriterFile();
        writerFile2.createWriterFile("NumberSolutions_" + cluster);

        for(int simulation = 0; simulation < numberSimulations; simulation++) {

            if (simulation % 1000 == 0)
                System.out.println("Simulation: " + (simulation + 1));

            StudyMap studyMapH1 = Resource.loadFileCases(studyMap, fileCases, simulation);

            PQLScan pQLScan = new PQLScan(studyMapH1, episodes, steps, gamma, epsilon,penaltyFunction, false);
            pQLScan.execute();

            writerFile.printWriterFile(pQLScan.getQSet(), pQLScan.getRunTime());
            writerFile2.printWriterFile(pQLScan.getCount());

        }

        writerFile.closeWriterFile();
        writerFile2.closeWriterFile();

    }

    public static void main (String [] args) {

        System.out.println("PQL Scan Artificial Clusters NE Map Simulations");
        Locale.setDefault(Locale.US);

        String prefix = "data/";

        ReadFile manageFile = new ReadFile(prefix + "Map_NE.txt");
        StudyMap studyMap = manageFile.generateStudyMap();
        studyMap.setCases(600);

        int numberSimulationsH0 = 10000;
        int numberSimulationsH1 = 5000;

        String cluster = "NE_H0.txt";
        String fileCases = prefix + cluster;
        executeNullHypothesisSimulations(studyMap, fileCases, numberSimulationsH0, cluster);

        // Alternative Hypothesis Simulations: Cluster A.
        cluster = "NE_A.txt";
        fileCases = prefix + cluster;
        // int [] clusterA = {2, 4, 18, 19, 20, 69, 70, 71, 76, 234, 236, 240, 244, 245};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster B.
        cluster = "NE_B.txt";
        fileCases = prefix + cluster;
        // int [] clusterB = {98, 108, 111, 115, 117, 118, 133, 137, 139, 141, 142, 144, 153, 154, 155, 157};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster C.
        cluster = "NE_C.txt";
        fileCases = prefix + cluster;
        // int [] clusterC = {103, 120, 125, 129, 134, 135, 156};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster D.
        cluster = "NE_D.txt";
        fileCases = prefix + cluster;
        // int [] clusterD = {34, 39, 170, 173, 176, 177, 180, 181, 195, 200, 208, 209, 214, 219, 226};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster E.
        cluster = "NE_E.txt";
        fileCases = prefix + cluster;
        // int [] clusterE = {34, 39, 101, 151, 167, 170, 173, 176, 177, 180, 181, 195, 199, 200, 206, 208, 209, 214, 219, 225, 226};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster F.
        cluster = "NE_F.txt";
        fileCases = prefix + cluster;
        // int [] clusterF = {1, 4, 5, 6, 13, 15, 16, 17, 22, 23, 24, 25, 53, 55, 57, 58, 62, 64, 65, 66, 74, 229, 231};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster BOS.
        cluster = "NE_BOS.txt";
        fileCases = prefix + cluster;
        // int [] clusterBOS = {13, 15, 17, 19, 21, 23, 24, 25, 26, 230};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster NYC.
         cluster = "NE_NYC.txt";
         fileCases = prefix + cluster;
        // int [] clusterNYC = {1, 5, 78, 79, 83, 85, 88, 89, 90, 91, 92, 96, 100, 121, 127, 128, 138, 140, 149, 157};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);

        // Alternative Hypothesis Simulations: Cluster WAS.
        cluster = "NE_WAS.txt";
        fileCases = prefix + cluster;
        // int [] clusterWAS = {9, 28, 29, 30, 31, 33, 35, 37, 40, 42, 43, 46, 48};
        executeAlternativeHypothesisSimulations(studyMap, fileCases, numberSimulationsH1, cluster);
        
    }

}
