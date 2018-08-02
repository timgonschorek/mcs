package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SatDccaGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SimpleModelCheck;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

//Test with powerSupply_bare2017
class ProbabilisticAssignmentRetrieverTest_powerSupply_bare2017 {
    private SamlSystem activeSamlSystem;
    @Test
    void retrieveProbabilisticAssignments() {

        MCS.PathGenOption pathOption = MCS.PathGenOption.SATDCCA;
        String filePath = new String("C:\\Users\\tobia\\Documents\\MonteCarloSim\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml");
        int param_pathLength = 10;
        int param_noSamples = 1000;

        //translate the system
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException | SamlException e) {
            System.err.println("Problems while loading model " + filePath + "!");
            e.printStackTrace();
        }
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        ISamplePathGenerator generator = new SatDccaGenerator();
        switch(pathOption){
            case MODELCHECK:
                generator = new SimpleModelCheck(transformed);
                break;
            case SATDCCA:
                generator = new SatDccaGenerator();
                break;
            case LOADPATHS:
                generator = new LoadPaths(filePath);
                break;
        }

        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        List<BigDecimal> probabilities = retriever.getProbabilities();
        List<Integer> correlations = retriever.getCorrelations();

        //TestCase probability data
        List<BigDecimal> defCorrectProbabilities = new ArrayList<>();
        defCorrectProbabilities.add(BigDecimal.valueOf(0.5));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.5));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.005));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.995));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.5));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.5));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.005));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.995));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.1));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.9));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)1/5));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)4/5));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.1));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.9));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)1/5));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)4/5));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.5));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.5));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)1/200));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)199/200));

        //TestCase correlation data
        List<Integer> defCorrectCorrelations = new ArrayList<>();
        defCorrectCorrelations.add(1);
        defCorrectCorrelations.add(1);
        defCorrectCorrelations.add(2);
        defCorrectCorrelations.add(2);
        defCorrectCorrelations.add(3);
        defCorrectCorrelations.add(3);
        defCorrectCorrelations.add(4);
        defCorrectCorrelations.add(4);
        defCorrectCorrelations.add(5);
        defCorrectCorrelations.add(5);
        defCorrectCorrelations.add(6);
        defCorrectCorrelations.add(6);
        defCorrectCorrelations.add(7);
        defCorrectCorrelations.add(7);
        defCorrectCorrelations.add(8);
        defCorrectCorrelations.add(8);
        defCorrectCorrelations.add(9);
        defCorrectCorrelations.add(9);
        defCorrectCorrelations.add(10);
        defCorrectCorrelations.add(10);


        assertEquals(defCorrectCorrelations,correlations);
        assertEquals(defCorrectProbabilities,probabilities);
    }

    @Test
    void getNumProbabilisticAss() {
    }

    @Test
    void getRealProbs() {
    }

    @Test
    void getProbID() {
    }

    @Test
    void getProbabilities() {
    }

    @Test
    void getCorrelations() {
    }
}