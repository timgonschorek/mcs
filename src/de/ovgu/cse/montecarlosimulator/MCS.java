package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.heuristics.Heuristics;
import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SimpleModelCheck;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;

import java.io.IOException;

public class MCS {
    private SamlSystem activeSamlSystem;
    MCS(){
    }

    SamlSystem getActiveSamlSystem(){
        return this.activeSamlSystem;
    }

    public void loadFile(String filePath){
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }
        SamlFileHelper.prepareSamlSystem(activeSamlSystem);
    }

    /**
     * generates the desired new sample probabilities, i.e., the probabilities that are used for the sampling step.
     * @param heuristic defines the desired sample heuristic from <code>Heuristics</code>
     */
    public void generateSampleProbs(Heuristics heuristic){
        String sampledProbs  ="";
        ISamplePathGenerator pathGenerator;
        switch (heuristic){
            case SimpleModelCheck: pathGenerator = new SimpleModelCheck(getActiveSamlSystem());
            case FailureBased:
                break;
            case ProbabilityWeighted:
                break;
        }
    }
//TODO: -generate sample paths
//TODO: -generate new sample probabilities
//TODO: -optimize the probabilities
//TODO: -

}
