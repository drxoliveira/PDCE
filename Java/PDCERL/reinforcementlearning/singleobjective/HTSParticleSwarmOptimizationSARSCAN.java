package pdcerl.reinforcementlearning.singleobjective;

import pdcerl.model.StudyMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HTSParticleSwarmOptimizationSARSCAN {


    private final StudyMap studyMap;

    private final int episodes;
    private final int steps;

    private final int ni;
    private final int np;

    private final double w_min;
    private final double w_max;

    private final double c1;
    private final double c2;

    private double tr;
    private final double tr_min;

    private List<IncubatorSARSCan> swarm;

    private List<IncubatorSARSCan> pBest;
    private IncubatorSARSCan gBest;

    private final double MAX_ALPHA = 1.0000;
    private final double MIN_ALPHA = 0.0001;

    private final double MAX_GAMMA = 1.0000;
    private final double MIN_GAMMA = 0.0001;

    private final double MAX_EPSILON = 1.0000;
    private final double MIN_EPSILON = 0.0001;


    public HTSParticleSwarmOptimizationSARSCAN(StudyMap studyMap, int episodes, int steps, int ni, int np, double w_min,
                                               double w_max, double c1, double c2, double tr_max, double tr_min) {

        this.studyMap = studyMap;
        this.episodes = episodes;
        this.steps = steps;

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
        this.gBest = new IncubatorSARSCan();

        for (int i = 0; i < this.np; i++) {

            double alpha   = MIN_ALPHA + Math.random() * (MAX_ALPHA - MIN_ALPHA);
            double gamma   = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
            double epsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);

            SARScan sarScan1 = new SARScan(this.studyMap, this.episodes, this.steps,
                    alpha, gamma, epsilon, false);
            IncubatorSARSCan incubatorSARSCan1 = new IncubatorSARSCan(sarScan1, alpha, gamma, epsilon);

            double velocityAlpha   = MIN_ALPHA + Math.random() * (MAX_ALPHA - MIN_ALPHA);
            double velocityGamma   = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
            double velocityEpsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);

            incubatorSARSCan1.setVelocityAlpha(velocityAlpha);
            incubatorSARSCan1.setVelocityGamma(velocityGamma);
            incubatorSARSCan1.setVelocityEpsilon(velocityEpsilon);

            SARScan sarScan2 = new SARScan(this.studyMap, this.episodes, this.steps,
                    alpha, gamma, epsilon, false);
            IncubatorSARSCan incubatorSARSCan2 = new IncubatorSARSCan(sarScan2, alpha, gamma, epsilon);

            incubatorSARSCan2.setVelocityAlpha(velocityAlpha);
            incubatorSARSCan2.setVelocityGamma(velocityGamma);
            incubatorSARSCan2.setVelocityEpsilon(velocityEpsilon);

            incubatorSARSCan1.getSARScan().execute();
            double  x = incubatorSARSCan1.getSARScan().getSarsaList().get(
                    incubatorSARSCan1.getSARScan().returnIndexBestEnvironment()).getImprov();

            incubatorSARSCan1.getSARScan().execute();
            double  y = incubatorSARSCan1.getSARScan().getSarsaList().get(
                    incubatorSARSCan1.getSARScan().returnIndexBestEnvironment()).getImprov();

            incubatorSARSCan1.getSARScan().execute();
            double  z = incubatorSARSCan1.getSARScan().getSarsaList().get(
                    incubatorSARSCan1.getSARScan().returnIndexBestEnvironment()).getImprov();

            incubatorSARSCan1.setAverage((x + y + z) / 3.0);
            incubatorSARSCan2.setAverage((x + y + z) / 3.0);

            this.swarm.add(incubatorSARSCan1);
            this.pBest.add(incubatorSARSCan2);

            if (y > this.gBest.getAverage()) {

                SARScan sarScan3 = new SARScan(this.studyMap, this.episodes, this.steps,
                        alpha, gamma, epsilon, false);

                IncubatorSARSCan incubatorSARSCan3 = new IncubatorSARSCan(sarScan3, alpha, gamma, epsilon);

                incubatorSARSCan3.setVelocityAlpha(velocityAlpha);
                incubatorSARSCan3.setVelocityGamma(velocityGamma);
                incubatorSARSCan3.setVelocityEpsilon(velocityEpsilon);
                incubatorSARSCan3.setAverage(y);

                this.gBest = incubatorSARSCan3;

            }

        }

    }

    private void updatePosition() {

        for (int i = 0; i < this.np; i++) {

            this.swarm.get(i).setAlpha(this.swarm.get(i).getVelocityAlpha() + this.swarm.get(i).getAlpha());

            if (this.swarm.get(i).getAlpha() > this.MAX_ALPHA)
                this.swarm.get(i).setAlpha(this.MAX_ALPHA);
            else if (this.swarm.get(i).getAlpha() < this.MIN_ALPHA)
                this.swarm.get(i).setAlpha(this.MIN_ALPHA);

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

            int x = random.nextInt(3);

            if (x == 0) {

                int y = random.nextInt(3);

                if (y == 0) {
                    double alpha   = MIN_ALPHA + Math.random() * (MAX_ALPHA - MIN_ALPHA);
                    this.swarm.get(i).setAlpha(alpha);
                }

                if (y == 1) {
                    double gamma   = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
                    this.swarm.get(i).setGamma(gamma);
                }

                if (y == 2) {
                    double epsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);
                    this.swarm.get(i).setEpsilon(epsilon);
                }


            }

            if (x == 1) {

                int y = random.nextInt(3);

                if (y == 0) {
                    double alpha   = MIN_ALPHA + Math.random() * (MAX_ALPHA - MIN_ALPHA);
                    double gamma   = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
                    this.swarm.get(i).setAlpha(alpha);
                    this.swarm.get(i).setGamma(gamma);
                }

                if (y == 1) {
                    double alpha   = MIN_ALPHA + Math.random() * (MAX_ALPHA - MIN_ALPHA);
                    double epsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);
                    this.swarm.get(i).setAlpha(alpha);
                    this.swarm.get(i).setEpsilon(epsilon);
                }

                if (y == 2) {
                    double gamma   = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
                    double epsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);
                    this.swarm.get(i).setGamma(gamma);
                    this.swarm.get(i).setEpsilon(epsilon);
                }

            }

            if (x == 2) {

                double alpha = MIN_ALPHA + Math.random() * (MAX_ALPHA - MIN_ALPHA);
                double gamma = MIN_GAMMA + Math.random() * (MAX_GAMMA - MIN_GAMMA);
                double epsilon = MIN_EPSILON + Math.random() * (MAX_EPSILON - MIN_EPSILON);

                this.swarm.get(i).setAlpha(alpha);
                this.swarm.get(i).setGamma(gamma);
                this.swarm.get(i).setEpsilon(epsilon);

            }


        }

    }

    private void evaluate() {

        for (int i = 0; i < this.np; i++) {

            this.swarm.get(i).getSARScan().execute();
            double x = this.swarm.get(i).getSARScan().getSarsaList().get(
                    this.swarm.get(i).getSARScan().returnIndexBestEnvironment()).getImprov();

            this.swarm.get(i).getSARScan().execute();
            double y = this.swarm.get(i).getSARScan().getSarsaList().get(
                    this.swarm.get(i).getSARScan().returnIndexBestEnvironment()).getImprov();

            this.swarm.get(i).getSARScan().execute();
            double z = this.swarm.get(i).getSARScan().getSarsaList().get(
                    this.swarm.get(i).getSARScan().returnIndexBestEnvironment()).getImprov();

            this.swarm.get(i).setAverage((x + y  + z) / 3.0);

        }

    }

    private void updatePBest() {

        for (int i = 0; i < this.np; i++) {

            if (this.swarm.get(i).getAverage() > this.pBest.get(i).getAverage()) {

                double alpha = this.swarm.get(i).getAlpha();
                double gamma = this.swarm.get(i).getGamma();
                double epsilon = this.swarm.get(i).getEpsilon();

                double y = this.swarm.get(i).getAverage();

                SARScan sarScan = new SARScan(this.studyMap, this.episodes, this.steps,
                        alpha, gamma, epsilon, false);

                IncubatorSARSCan incubatorSARSCan = new IncubatorSARSCan(sarScan, alpha, gamma, epsilon);

                incubatorSARSCan.setVelocityAlpha(this.swarm.get(i).getVelocityAlpha());
                incubatorSARSCan.setVelocityGamma(this.swarm.get(i).getVelocityGamma());
                incubatorSARSCan.setVelocityEpsilon(this.swarm.get(i).getVelocityEpsilon());
                incubatorSARSCan.setAverage(y);

                this.pBest.set(i, incubatorSARSCan);

            }

        }

    }

    private void updateGBest() {

        for (int i = 0; i < this.np; i++) {

            if (this.swarm.get(i).getAverage() > this.gBest.getAverage()) {

                double alpha   = this.swarm.get(i).getAlpha();
                double gamma   = this.swarm.get(i).getGamma();
                double epsilon = this.swarm.get(i).getEpsilon();

                double y = this.swarm.get(i).getAverage();

                SARScan sarScan = new SARScan(this.studyMap, this.episodes, this.steps,
                        alpha, gamma, epsilon, false);

                IncubatorSARSCan incubatorSARSCan = new IncubatorSARSCan(sarScan, alpha, gamma, epsilon);

                incubatorSARSCan.setVelocityAlpha(this.swarm.get(i).getVelocityAlpha());
                incubatorSARSCan.setVelocityGamma(this.swarm.get(i).getVelocityGamma());
                incubatorSARSCan.setVelocityEpsilon(this.swarm.get(i).getVelocityEpsilon());
                incubatorSARSCan.setAverage(y);

                this.gBest = incubatorSARSCan;

            }

        }

    }

    private void updateVelocity(int index) {

        Random random = new Random();

        double w =  this.w_max - ((this.w_max - this.w_min) / this.ni) * index;

        for (int i = 0; i < this.np; i++) {

            double r1 = random.nextDouble();
            double r2 = random.nextDouble();

            this.swarm.get(i).setVelocityAlpha(w * this.swarm.get(i).getVelocityAlpha() + this.c1 * r1 *
                    (this.pBest.get(i).getAlpha() -this.swarm.get(i).getAlpha()) + this.c2 * r2 *
                    (this.gBest.getAlpha() -this.swarm.get(i).getAlpha()));

            this.swarm.get(i).setVelocityGamma(w * this.swarm.get(i).getVelocityGamma() + this.c1 * r1 *
                    (this.pBest.get(i).getGamma() -this.swarm.get(i).getGamma()) + this.c2 * r2 *
                    (this.gBest.getGamma() -this.swarm.get(i).getGamma()));

            this.swarm.get(i).setVelocityEpsilon(w * this.swarm.get(i).getVelocityEpsilon() + this.c1 * r1 *
                    (this.pBest.get(i).getEpsilon() -this.swarm.get(i).getEpsilon()) + this.c2 * r2 *
                    (this.gBest.getEpsilon() -this.swarm.get(i).getEpsilon()));

        }

    }

}

