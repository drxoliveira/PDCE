package pdcerl.reinforcementlearning.multiobjective;

import pdcerl.model.StudyMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HTSParticleSwarmOptimizationPQLSCANCN {

    private final StudyMap studyMap;

    private final int episodes;
    private final int steps;
    private final int penalty;

    private final int ni;
    private final int np;

    private final double w_min;
    private final double w_max;

    private final double c1;
    private final double c2;

    private double tr;
    private final double tr_min;

    private List<IncubatorPQLSCanCN> swarm;

    private List<IncubatorPQLSCanCN> pBest;
    private IncubatorPQLSCanCN gBest;


    private final double MAX_GAMMA = 1.0000;
    private final double MIN_GAMMA = 0.0001;

    private final double MAX_EPSILON = 0.3000;
    private final double MIN_EPSILON = 0.0001;


    public HTSParticleSwarmOptimizationPQLSCANCN(StudyMap studyMap, int episodes, int steps, int penalty, int ni, int np, double w_min,
                                                 double w_max, double c1, double c2, double tr_max, double tr_min) {

        this.studyMap = studyMap;
        this.episodes = episodes;
        this.steps = steps;
        this.penalty = penalty;

        this.ni = ni;
        this.np = np;

        this.w_min = w_min;
        this.w_max = w_max;

        this.c1 = c1;
        this.c2 = c2;

        this.tr = tr_max;
        this.tr_min = tr_min;

    }

    public void execute () {

        this.initSwarm();

        for (int i = 0; i < this.ni; i++) {

            this.updatePosition();

            this.turbulence();

            this.evaluate();

            this.updatePBest();

            this.updateGBest();

            this.updateVelocity(i);

            System.out.println(i + "; " + this.gBest);

        }


    }


    private void initSwarm() {

        this.swarm = new ArrayList<>();
        this.pBest = new ArrayList<>();
        this.gBest = new IncubatorPQLSCanCN();

        for (int i = 0; i < this.np; i++) {

            double gamma   = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
            double epsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);

            PQLScanCN pQLScanCN1 = new PQLScanCN(this.studyMap, this.episodes, this.steps,
                    gamma, epsilon, penalty, false);
            IncubatorPQLSCanCN incubatorPQLSCan1 = new IncubatorPQLSCanCN(pQLScanCN1, gamma, epsilon);

            double velocityGamma   = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
            double velocityEpsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);

            incubatorPQLSCan1.setVelocityGamma(velocityGamma);
            incubatorPQLSCan1.setVelocityEpsilon(velocityEpsilon);

            PQLScanCN pQLScanCN2 = new PQLScanCN(this.studyMap, this.episodes, this.steps,
                    gamma, epsilon, penalty, false);
            IncubatorPQLSCanCN incubatorPQLSCan2 = new IncubatorPQLSCanCN(pQLScanCN2, gamma, epsilon);

            incubatorPQLSCan2.setVelocityGamma(velocityGamma);
            incubatorPQLSCan2.setVelocityEpsilon(velocityEpsilon);

            incubatorPQLSCan1.getPQLScanCN().execute();
            double  x = incubatorPQLSCan1.getPQLScanCN().getHVI();

            incubatorPQLSCan1.getPQLScanCN().execute();
            double  y = incubatorPQLSCan1.getPQLScanCN().getHVI();

            incubatorPQLSCan1.getPQLScanCN().execute();
            double  z = incubatorPQLSCan1.getPQLScanCN().getHVI();

            incubatorPQLSCan1.setAverage((x + y + z) / 3.0);
            incubatorPQLSCan2.setAverage((x + y + z) / 3.0);

            this.swarm.add(incubatorPQLSCan1);
            this.pBest.add(incubatorPQLSCan2);

            if (y > this.gBest.getAverage()) {

                PQLScanCN pqlScan3 = new PQLScanCN(this.studyMap, this.episodes, this.steps,
                        gamma, epsilon, penalty, false);

                IncubatorPQLSCanCN incubatorPQLSCan3 = new IncubatorPQLSCanCN(pqlScan3, gamma, epsilon);

                incubatorPQLSCan3.setVelocityGamma(velocityGamma);
                incubatorPQLSCan3.setVelocityEpsilon(velocityEpsilon);
                incubatorPQLSCan3.setAverage(y);

                this.gBest = incubatorPQLSCan3;

            }

        }

    }

    private void updatePosition() {

        for (int i = 0; i < this.np; i++) {

            this.swarm.get(i).setGamma(this.swarm.get(i).getVelocityGamma() + this.swarm.get(i).getGamma());

            if (this.swarm.get(i).getGamma() > this.MAX_GAMMA)
                this.swarm.get(i).setGamma(this.MAX_GAMMA);
            else if (this.swarm.get(i).getGamma() < this.MIN_GAMMA )
                this.swarm.get(i).setGamma(this.MIN_GAMMA);

            this.swarm.get(i).setEpsilon(this.swarm.get(i).getVelocityEpsilon() + this.swarm.get(i).getEpsilon());

            if (this.swarm.get(i).getEpsilon() > this.MAX_EPSILON)
                this.swarm.get(i).setEpsilon(this.MAX_EPSILON);
            else if (this.swarm.get(i).getEpsilon() < this.MIN_EPSILON )
                this.swarm.get(i).setEpsilon(this.MIN_EPSILON);

        }

    }

    private void turbulence() {

        if (this.tr > this.tr_min) {

            this.tr *= 0.995;

            if (this.tr < this.tr_min) {
                this.tr = this.tr_min;
            }

        }

        int nm = (int) Math.round(this.np * tr);


        Random random = new Random();
        List<Integer> list = new ArrayList<>();

        for (int i = 0; i < nm; i++) {

            int y = random.nextInt(this.np);

            if(!list.contains(y))
                list.add(y);

        }

        for (Integer i: list) {

            int x = random.nextInt(2);

            if (x == 0) {

                int y = random.nextInt(2);

                if (y == 0) {
                    double gamma   = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
                    this.swarm.get(i).setGamma(gamma);
                }

                if (y == 1) {
                    double epsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);
                    this.swarm.get(i).setEpsilon(epsilon);
                }


            }

            if (x == 1) {

                double gamma = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
                double epsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);

                this.swarm.get(i).setGamma(gamma);
                this.swarm.get(i).setEpsilon(epsilon);

            }

        }

    }


    private void evaluate() {

        for (int i = 0; i < this.np; i++) {

            this.swarm.get(i).getPQLScanCN().execute();
            double x = this.swarm.get(i).getPQLScanCN().getHVI();

            this.swarm.get(i).getPQLScanCN().execute();
            double y = this.swarm.get(i).getPQLScanCN().getHVI();

            this.swarm.get(i).getPQLScanCN().execute();
            double z = this.swarm.get(i).getPQLScanCN().getHVI();

            this.swarm.get(i).setAverage((x + y  + z) / 3.0);

        }

    }

    private void updatePBest() {

        for (int i = 0; i < this.np; i++) {

            if (this.swarm.get(i).getAverage() > this.pBest.get(i).getAverage()) {

                double gamma = this.swarm.get(i).getGamma();
                double epsilon = this.swarm.get(i).getEpsilon();

                double y = this.swarm.get(i).getAverage();

                PQLScanCN pQLScanCN = new PQLScanCN(this.studyMap, this.episodes, this.steps, gamma,
                        epsilon, penalty, false);

                IncubatorPQLSCanCN incubatorPQLSCan = new IncubatorPQLSCanCN(pQLScanCN, gamma, epsilon);

                incubatorPQLSCan.setVelocityGamma(this.swarm.get(i).getVelocityGamma());
                incubatorPQLSCan.setVelocityEpsilon(this.swarm.get(i).getVelocityEpsilon());
                incubatorPQLSCan.setAverage(y);

                this.pBest.set(i, incubatorPQLSCan);

            }

        }

    }

    private void updateGBest() {

        for (int i = 0; i < this.np; i++) {

            if (this.swarm.get(i).getAverage() > this.gBest.getAverage()) {

                double gamma   = this.swarm.get(i).getGamma();
                double epsilon = this.swarm.get(i).getEpsilon();

                double y = this.swarm.get(i).getAverage();

                PQLScanCN pQLScanCN = new PQLScanCN(this.studyMap, this.episodes, this.steps,
                        gamma, epsilon, penalty, false);

                IncubatorPQLSCanCN incubatorPQLSCan = new IncubatorPQLSCanCN(pQLScanCN, gamma, epsilon);

                incubatorPQLSCan.setVelocityGamma(this.swarm.get(i).getVelocityGamma());
                incubatorPQLSCan.setVelocityEpsilon(this.swarm.get(i).getVelocityEpsilon());
                incubatorPQLSCan.setAverage(y);

                this.gBest = incubatorPQLSCan;

            }

        }

    }

    private void updateVelocity(int index) {

        Random random = new Random();

        double w =  this.w_max - ((this.w_max - this.w_min) / this.ni) * index;

        for (int i = 0; i < this.np; i++) {

            double r1 = random.nextDouble();
            double r2 = random.nextDouble();

            this.swarm.get(i).setVelocityGamma(w * this.swarm.get(i).getVelocityGamma() + this.c1 * r1 *
                    (this.pBest.get(i).getGamma() -this.swarm.get(i).getGamma()) + this.c2 * r2 *
                    (this.gBest.getGamma() -this.swarm.get(i).getGamma()));

            this.swarm.get(i).setVelocityEpsilon(w * this.swarm.get(i).getVelocityEpsilon() + this.c1 * r1 *
                    (this.pBest.get(i).getEpsilon() -this.swarm.get(i).getEpsilon()) + this.c2 * r2 *
                    (this.gBest.getEpsilon() -this.swarm.get(i).getEpsilon()));

        }

    }

}
