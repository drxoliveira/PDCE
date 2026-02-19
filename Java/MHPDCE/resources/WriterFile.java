package mhpdce.resources;

import mhpdce.model.Solution;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class WriterFile {

    private FileWriter fileWriter;
    private PrintWriter printWriterFile;

    public void createWriterFile (String fileLocation) {
        try {
            this.fileWriter = new FileWriter(fileLocation);
            this.printWriterFile = new PrintWriter (this.fileWriter);
        } catch ( IOException e) {
            System.err.println("Caught IOException: " + e.getMessage());
        }
    }

    public void printWriterFile (double value) {
        this.printWriterFile.printf("%.4f",value);
        this.printWriterFile.println();
    }

    public void printWriterFile (List<Integer> vertex) {
        this.printWriterFile.printf("%s",vertex.toString());
        this.printWriterFile.println();
    }

    public void printWriterFile (double [] values) {

        for (Double value: values) {
            this.printWriterFile.printf("%.4f",value);
            this.printWriterFile.println();
        }
    }

    public void closeWriterFile() {
        try {
            this.fileWriter.close();
            this.printWriterFile.close();
        } catch (IOException e) {
            System.err.println("Caught IOException: " + e.getMessage());
        }
    }

    public void printWriterFile(List<Solution> solutions, double runTime) {

        this.printWriterFile(solutions.size());

        for (Solution solution: solutions) {
            this.printWriterFile(solution.getVertices());
        }

        for (Solution solution: solutions) {
            this.printWriterFile(solution.getScanStatisticsValue(),
                    solution.getPenaltyFunctionValue());
        }

        this.printWriterFile(runTime);
    }

    public void printWriterFile (double scanStatisticsValue, double penaltyFunctionValue) {
        this.printWriterFile.printf("%.4f %.4f", scanStatisticsValue, penaltyFunctionValue);
        this.printWriterFile.println();
    }

}
