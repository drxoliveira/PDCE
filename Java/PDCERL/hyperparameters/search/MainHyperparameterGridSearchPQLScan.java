package pdcerl.hyperparameters.search;

import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.multiobjective.PQLScan;
import pdcerl.resources.ReadFile;

import java.util.Locale;

public class MainHyperparameterGridSearchPQLScan {

    public static void main (String [] args) {

        System.out.println("Hyperparameter Search PQL Scan");
        Locale.setDefault(Locale.US);

        ReadFile manageFile = new ReadFile("../data/...");
        StudyMap studyMap = manageFile.generateStudyMap();

        int episodes = 10;
        int steps = 0;
        int penaltyFunction = 1;

        double [] gammaArray   = {0.0001, 0.0500, 0.1000, 0.1500, 0.2000, 0.2500, 0.3000, 0.3500, 0.4000, 0.4500, 0.5000,
                0.5500, 0.6000, 0.6500, 0.7000, 0.7500, 0.8000, 0.8500, 0.9000, 0.9500, 1.0000};

        double [] epsilonArray = {0.0001,  0.0025,  0.0050,  0.0075, 0.0100, 0.0125, 0.0150, 0.0175, 0.0200, 0.0225,
                                  0.0250, 0.0275, 0.0300, 0.0325, 0.0350, 0.0375, 0.0400, 0.0425, 0.0450, 0.0475, 0.0500,
                                  0.0525, 0.0550, 0.0575, 0.0600, 0.0625, 0.0650, 0.0675, 0.0700, 0.0725, 0.0750, 0.0775,
                                  0.0800, 0.0825, 0.0850, 0.0875, 0.0900, 0.0925, 0.0950, 0.0975, 0.1000, 0.1025, 0.1050,
                                  0.1075, 0.1100, 0.1125, 0.1150, 0.1175, 0.1200, 0.1225, 0.1250, 0.1275, 0.1300, 0.1325,
                                  0.1350, 0.1375, 0.1400, 0.1425, 0.1450, 0.1475, 0.1500, 0.1525, 0.1550, 0.1575, 0.1600,
                                  0.1625, 0.1650, 0.1675, 0.1700, 0.1725, 0.1750, 0.1775, 0.1800, 0.1825, 0.1850, 0.1875,
                                  0.1900, 0.1925, 0.1950, 0.1975, 0.2000};

        int i = 0;
        for (double gamma : gammaArray) {

            for (double epsilon : epsilonArray) {

                PQLScan pQLScan = new PQLScan(studyMap, episodes, steps, gamma, epsilon, 
                penaltyFunction, false);
               
                pQLScan.execute();

                System.out.printf(i + "; ");
                System.out.printf("episodes: %d; ", episodes);
                System.out.printf("steps: %d; ", steps);
                System.out.printf("gamma: %.4f; ", gamma);
                System.out.printf("epsilon: %.4f; ", epsilon);
                System.out.printf("HVI: %.4f", pQLScan.getHVI());
                System.out.println();
                i++;

            }

        }

    }

}
