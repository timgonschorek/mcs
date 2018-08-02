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
//TestCase FFB
class ProbabilisticAssignmentRetrieverTest_FFB {
    private SamlSystem activeSamlSystem;
    @Test
    void retrieveProbabilisticAssignments() {

        MCS.PathGenOption pathOption = MCS.PathGenOption.SATDCCA;
        String filePath = new String("C:\\Users\\tobia\\Documents\\MonteCarloSim\\saml_funkfahrbetrieb\\FFB.saml");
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
        defCorrectProbabilities.add(BigDecimal.valueOf(3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)1 - 3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf(3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)1 - 3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf(3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)1 - 3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf(3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)1 - 3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.5));
        defCorrectProbabilities.add(BigDecimal.valueOf(0.5));
        defCorrectProbabilities.add(BigDecimal.valueOf(3.5e-8));
        defCorrectProbabilities.add(BigDecimal.valueOf((double)1 - 3.5e-8));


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


        assertEquals(defCorrectCorrelations,correlations);
        assertEquals(defCorrectProbabilities,probabilities);
    }
}