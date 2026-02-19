package pdcerl.hyperparameters.search;

import pdcerl.model.StudyMap;
import pdcerl.reinforcementlearning.singleobjective.HTSParticleSwarmOptimizationSARSCAN;
import pdcerl.resources.ReadFile;

import java.util.Locale;

public class MainHTSParticleSwarmOptimizationSARSCAN {

    public static void main (String [] args) {

        System.out.println("Hyperparameters Search By Particle Swarm Optimization");
        Locale.setDefault(Locale.US);

        ReadFile manageFile = new ReadFile("../data/...");

        StudyMap studyMap = manageFile.generateStudyMap();
        int episodes = 1000;
        int steps = 0;

        int np = 25;
        int ni = 100;

        double w_max = 0.9;
        double w_min = 0.4;

        double c1 = 2.01;
        double c2 = 2.01;

        double tr_max = 0.10;
        double tr_min = 0.10;

        HTSParticleSwarmOptimizationSARSCAN hTSPSO = new HTSParticleSwarmOptimizationSARSCAN(studyMap, 
        episodes, steps, ni, np, w_min, w_max, c1, c2, tr_max, tr_min);
        
        hTSPSO.execute();

    }

}
