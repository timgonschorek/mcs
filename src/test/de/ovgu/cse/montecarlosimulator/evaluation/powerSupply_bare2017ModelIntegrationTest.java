package de.ovgu.cse.montecarlosimulator.evaluation;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.sampling.SimulationResult;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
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
            results = mcs.sampleModel("src/test/resources/powerSupply_bare2017.saml", out, pathgen, 8, 10000,
                    CILevel.five, 20, 0.000000001);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }
        for (SimulationResult result : results){
            System.out.println("[" + result.getEstimate().subtract(result.getCiWidth()) + " ; " + result.getEstimate().add(result.getCiWidth()) + "]");
        }
    }
}
