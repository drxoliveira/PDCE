package mhpdce.test;

import mhpdce.metaheuristic.singleobjective.ModifiedBinaryParticleSwarmOptimization;
import mhpdce.model.StudyMap;
import mhpdce.resources.ReadFile;

import java.util.Locale;

public class MainMBPSOTest {

    public static void main(String [] args) {

        System.out.println("Modified Binary Particle Swarm Optimization for Irregular Spatial Cluster Detection");

        Locale.setDefault(Locale.US);

        ReadFile manageFile = new ReadFile("../data/");
        StudyMap studyMap = manageFile.generateStudyMap();

        int ni = 1000;

        int np = studyMap.getTotalUnits();
        int nd = studyMap.getTotalUnits();

        double phi = 2.01;
        double w = 1.00 / ((phi -1.00) + Math.sqrt(phi * phi -2.00 * phi));

        double gMax = 10.00;
        double gMin = -10.00;

        double c1 = phi * w;
        double c2 = phi * w;

        double gr = 0.03;

        double trMax = 0.10;
        double trMin = 0.10;

        double sMax = 0.20;

        ModifiedBinaryParticleSwarmOptimization mBPSO = new ModifiedBinaryParticleSwarmOptimization(studyMap,
                ni, np, nd, w, gMax, gMin, c1, c2, gr, trMax, trMin, sMax, true);
        mBPSO.execute();

    }

}
