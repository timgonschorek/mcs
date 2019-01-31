package de.ovgu.cse.montecarlosimulator.sampling;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;
import de.ovgu.cse.vecs.saml.simulator.decision.RandomDecisionStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * The scope of this class is to implement a general sampling object that takes a saml system and generates a set of
 * paths from this <code>SamlSystem</code>
 */
@Deprecated
public class Sampler {
    private SamlSystem m_samlSystem;
    private Simulator m_samlSimulator;
    private ArrayList<Path> m_sampledPaths;
    private SpecificationEvaluator m_evaluator;

    public Sampler(SamlSystem samlSystem){
        m_samlSystem = samlSystem;
        m_sampledPaths = new ArrayList<Path>();
        // at the moment we evaluate only the first specification of the model
        m_evaluator = new SpecificationEvaluator(m_samlSystem.getAst().getSpec().get(0));
    }

    private SpecificationEvaluator getEvaluator(){
        return new SpecificationEvaluator(m_evaluator);
    }

    public ArrayList<Path> generateSamplePathS(int pathLength, int noPaths){
        for(int i=0; i < noPaths; i++){
            generateSamplePath(pathLength);
        }
        return new ArrayList<Path>(m_sampledPaths);
    }

    public void generateSamplePath(int pathLength){
        Path samplPath = new Path(this.m_evaluator);

        try {
            m_samlSimulator = new InterpretedSimulator(new SamlSystem(m_samlSystem));
            DecisionStrategy strategy = new RandomDecisionStrategy();
            m_samlSimulator.setDecisionStrategy(strategy);
        } catch (ValidationException e) {
            e.printStackTrace();
        }

        int i=0;
        Decision decision;
        do{//leq since we normally have an additional starting state due to the init component
            decision = m_samlSimulator.getDecisionStrategy().makeDecision(m_samlSimulator.getActiveUpdates());
            try {
                m_samlSimulator.next(decision);
            } catch (IncompleteDecisionException e) {
                e.printStackTrace();
            }
            i++;
            //TODO: prüfen was passiert, wenn wir die Decission anpassen
        }while(i <= pathLength && samplPath.addStep(m_samlSimulator.getCurrentState(), decision));

//        System.out.println(m_samlSimulator.getHistory().getCurrentState() + "\n");
        if(samplPath.isHazardPath())
            m_sampledPaths.add(samplPath);

        m_samlSimulator = null;
    }
}
