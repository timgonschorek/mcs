package de.ovgu.cse.montecarlosimulator.sampling;
import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.sampling.models.compiler.translated.ModelTranslatorStub;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class Nps_3SamplingTest {
    @Test
    void simulate(){
        BigDecimal[] p = new BigDecimal[6];
        p[0] = new BigDecimal("0.717");
        p[1] = new BigDecimal("0.283");
        p[2] = new BigDecimal("0.648");
        p[3] = new BigDecimal("0.352");
        p[4] = new BigDecimal("0.2");
        p[5] = new BigDecimal("0.8");


        for(int i =0; i<10; i++) {
            MCS mcs = new MCS();
            SimulationResult result = null;
            try {
                result = mcs.simulate(100000, 8, CILevel.five, p, new ModelTranslatorStub("src/test/resources/nps_3faults.saml"));
            } catch (IOException e) {
                e.printStackTrace();
            } catch (SamlException e) {
                e.printStackTrace();
            }
            System.out.println(result.getEstimate());
            System.out.println("[" + result.getEstimate().subtract(result.getCiWidth()).toEngineeringString() + " ; "
                    + result.getEstimate().add(result.getCiWidth()).toEngineeringString() + "]");
            //assertTrue(result.getEstimate().subtract(result.getCiWidth()).compareTo(new BigDecimal(("9.9975e-12"))) < 0 &&
             //       result.getEstimate().add(result.getCiWidth()).compareTo(new BigDecimal(("9.9975e-12"))) > 0);
        }
    }

    @Test
    @DisplayName("full nps_3 test")
    void simulateSmallProbs(){
        LoadPaths generator = null;
        try {
            generator = new LoadPaths("src/test/resources/nps_3faults.paths");
        } catch (IOException e) {
            e.printStackTrace();
        }

        StringBuilder debug = new StringBuilder();
        MCS mcs = new MCS();
        try {
            List<SimulationResult> resultS = mcs.sampleModelEx("src/test/resources/nps_3faults.saml", debug, generator, 8, 10000, CILevel.five, 10, 0.000000001);
            for(SimulationResult result : resultS){
                System.out.println("Estimate: " + result.getEstimate() + " --- Variance: " + result.getVariance());
                System.out.println("[" + result.getEstimate().subtract(result.getCiWidth()).toEngineeringString() + " ; "
                        + result.getEstimate().add(result.getCiWidth()).toEngineeringString() + "]");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }
    }
}
