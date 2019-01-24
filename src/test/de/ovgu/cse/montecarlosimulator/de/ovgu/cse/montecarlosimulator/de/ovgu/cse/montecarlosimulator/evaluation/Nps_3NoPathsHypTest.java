package de.ovgu.cse.montecarlosimulator.de.ovgu.cse.montecarlosimulator.de.ovgu.cse.montecarlosimulator.evaluation;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.sampling.SimulationResult;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * This is the test class for validating the hypotheses on how the paths for the optimization must be distributed for
 * getting sufficient optimization results.
 */
public class Nps_3NoPathsHypTest {

    @Test
    @DisplayName("Permute Paths NPS3")
    void permutePaths() throws IOException {
        String outFileName = "src/test/resources/result.txt";
        List<List<SimulationResult>> testresults = new ArrayList<>();

        MCS mcs = new MCS();
        try {
            LoadPathsPermute generator = new LoadPathsPermute("src/test/resources/nps_3faults.paths");
            for (int i=1; i<3; i++){
                generator.permutePathsFromInput(i);
                testresults.add(mcs.sampleModel("src/test/resources/nps_3faults.saml", new StringBuilder(), generator, 8, 10000, CILevel.five, 20, 0.000000001));
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }

        StringBuilder out = new StringBuilder();

        int p = 1;
        for (List<SimulationResult> pathResult : testresults){
            out.append("Path Combination: " + Integer.toBinaryString(p) + "(" + p + ")\n");
            for (SimulationResult res: pathResult){
                System.out.print(res.getEstimate() + " , ");
                System.out.print(res.getHits() + " , ");
                System.out.print(res.getVariance() + " , ");
                System.out.print(res.isWithinCi(new BigDecimal("9.99998E-18")) + " , ");
                System.out.print( res.getEstimate().subtract(res.getCiWidth()).toEngineeringString() + " , "
                        + res.getEstimate().add(res.getCiWidth()).toEngineeringString() + " , ");

                out.append(res.getEstimate() + " , ");
                out.append(res.getHits() + " , ");
                out.append(res.getVariance() + " , ");
                out.append(res.isWithinCi(new BigDecimal("9.99998E-18")) + " , ");
                out.append( res.getEstimate().subtract(res.getCiWidth()).toEngineeringString() + " , "
                        + res.getEstimate().add(res.getCiWidth()).toEngineeringString() + " , ");

                for (BigDecimal sampledP : res.getSampleProbs()){
                    System.out.print(sampledP.toEngineeringString() + " , ");
                    out.append(sampledP.toEngineeringString() + " , ");
                }

                System.out.println();
                out.append("\n");
            }
            p++;
        }

        BufferedWriter writer = new BufferedWriter(new FileWriter(outFileName));
        try {
            writer.write(out.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }

        writer.close();
    }

    @Test
    void permutationTest(){
        try {
            LoadPathsPermute generator = new LoadPathsPermute("src/test/resources/nps_3faults.paths");
            for (int i=0; i<1024; i++){
                generator.permutePathsFromInput(i);
                for(String[] s : generator.getPathsTest()){
                    Arrays.stream(s).forEach( e -> System.out.print(e + ","));
                    System.out.println();
                }
                System.out.println();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
