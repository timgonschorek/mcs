package de.ovgu.cse.montecarlosimulator.utils;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.*;
import de.ovgu.cse.vecs.saml.saml.impl.ProbabilisticAssignmentImpl;
import org.eclipse.xtext.EcoreUtil2;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProbabilisticAssignmentRetriever {
    private int arraySize;
    private int trIdx = 1; // we have to start with one since this is required by the ISTO
    private List<ProbabilisticAssignments> tmpProbAsS;
    private List<ProbabilisticAssignment> realProbs;
    private List<Integer> correlations;
    private List<BigDecimal> probabilities;
    private ProbabilisticAssignment[] probID;

    public ProbabilisticAssignmentRetriever(SamlSystem transformed){
        //count the number of probabilistic transitions that are really part of the model but not a wrapper for parenthesis
        this.arraySize = 0; //EcoreUtil2.getAllContentsOfType(transformed.getAst(), ProbabilisticAssignmentImpl.class).size();
        this.tmpProbAsS = EcoreUtil2.getAllContentsOfType(transformed.getAst(), ProbabilisticAssignments.class);
        this.realProbs = new ArrayList<>();
        this.correlations = new ArrayList<>();
        this.probabilities = new ArrayList<>();
    }

    public void retrieveProbabilisticAssignments(){
        int k = 0;

        //retreieve information on probabilistic assignments from the system model
        for(ProbabilisticAssignments tmpProbA : this.tmpProbAsS){
            if(!tmpProbA.isIgnored()){// && !ValueParseHelper.getProbabilityValue(tmpProb).equals(new BigDecimal(1))){
                for (ProbabilisticAssignment tmpProb : tmpProbA.getProbabilisticAssignment()) {
                    if(!tmpProb.isIgnored()) {
                        realProbs.add(tmpProb);
                        StringBuffer tmp = new StringBuffer();
                        try {
                            SamlAstHelper.serializeSamlAst(tmpProb, tmp);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
//                        System.out.println("p_" + k + ": " + tmp);
                        correlations.add(this.trIdx);
                        probabilities.add(ValueParseHelper.getProbabilityValue(tmpProb));
                        this.arraySize++;
                        k++;
                    }
                }
                this.trIdx++;
            }
        }

        this.probID = new ProbabilisticAssignment[arraySize];//realProbs.toArray(new ProbabilisticAssignment[arraySize]);
        k = 0;
        for (ProbabilisticAssignment p: this.realProbs) {
            this.probID[k++] = p;
        }
    }

    public int getNumProbabilisticAss(){
        return this.arraySize;
    }

    public List<ProbabilisticAssignment> getRealProbs(){
        return this.realProbs;
    }

    public ProbabilisticAssignment[] getProbID(){
        return this.probID;
    }

    public List<BigDecimal> getProbabilities(){
        return this.probabilities;
    }

    public List<Integer> getCorrelations(){
        return this.correlations;
    }
}
