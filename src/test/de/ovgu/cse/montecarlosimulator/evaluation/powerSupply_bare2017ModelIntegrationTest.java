package de.ovgu.cse.montecarlosimulator.evaluation;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.sampling.BigDecimalUtil;
import de.ovgu.cse.montecarlosimulator.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.sampling.SimulationResult;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.LinkedList;
import java.util.List;

public class powerSupply_bare2017ModelIntegrationTest {
    @Test
    public void test(){
        MCS mcs = new MCS();
        LoadPaths pathgen = null;
        try {
            pathgen = new LoadPaths("src/test/resources/powerSupply_bare2017.paths");
        } catch (IOException e) {
            e.printStackTrace();
        }
        StringBuilder out = new StringBuilder();
        List<SimulationResult> results = new LinkedList<>();
        try {
            results = mcs.sampleModelEx("src/test/resources/powerSupply_bare2017.saml", out, pathgen, 8, 10000,
                    CILevel.five, 20, 0.000000001);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }
        for (SimulationResult result : results){
            BigDecimal re = BigDecimalUtil.sqrt(result.getVariance(), MathContext.DECIMAL128).divide(result.getEstimate(),MathContext.DECIMAL128);
            System.out.println(result.getEstimate().toEngineeringString() + ";" +result.getVariance().toEngineeringString() + ";" + re.toEngineeringString() + ";" + result.getEstimate().subtract(result.getCiWidth()).setScale(32, RoundingMode.HALF_EVEN).toEngineeringString() + ";" + result.getEstimate().add(result.getCiWidth()).setScale(32, RoundingMode.HALF_EVEN).toEngineeringString());
        }
    }
}
