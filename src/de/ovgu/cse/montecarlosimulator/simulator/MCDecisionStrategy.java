package de.ovgu.cse.montecarlosimulator.simulator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class MCDecisionStrategy implements DecisionStrategy {

    @Override
    public Decision makeDecision(Map<Component, Update> activeUpdates) {
        Decision returnDecision = new Decision();

        for (Component component : activeUpdates.keySet()) {
            Update curUpdate = activeUpdates.get(component);

            List<ProbabilisticAssignment> allContentsOfType = EcoreUtil2.getAllContentsOfType(curUpdate,
                    ProbabilisticAssignment.class);
            List<ProbabilisticAssignment> filteredContentsOfType = new ArrayList<>();

            for (ProbabilisticAssignment pa : allContentsOfType) {
                filteredContentsOfType.add(pa);
            }

            // remove all probabilisticAssignment, which are contained by
            // another one -> proxy
            for (ProbabilisticAssignment pa : allContentsOfType) {
                List<ProbabilisticAssignment> probAssigns = EcoreUtil2.getAllContentsOfType(pa,
                        ProbabilisticAssignment.class);
                for (ProbabilisticAssignment probAss : probAssigns) {
                    filteredContentsOfType.remove(probAss);
                }
            }

            int step = selectStep(filteredContentsOfType);
            returnDecision.putProbability(filteredContentsOfType.get(step), new BigDecimal("1.0"));
            returnDecision.putComponentAssignments(component,
                    filteredContentsOfType.get(step).getNextStateAssignments());
        }

        return returnDecision;
    }

    private int selectStep(List<ProbabilisticAssignment> filteredContentsOfType) {
        double random = Math.random(); // TODO choose another Random Number
                                       // Generator?!
        BigDecimal currentProb = BigDecimal.ZERO;
        int step = -1;
        while (currentProb.doubleValue() < random) {
            BigDecimal proBigDecimal;

            if (filteredContentsOfType.get(step + 1).getModifiedProbability() != null) { // Optimized
                                                                                         // P
                proBigDecimal = filteredContentsOfType.get(step + 1).getModifiedProbability();
            } else if (filteredContentsOfType.get(step + 1).getProbability() != null) { // Not
                                                                                        // Optimized
                                                                                        // P
                proBigDecimal = ValueParseHelper.getNumericValue(filteredContentsOfType.get(step + 1).getProbability());
            } else { // No P Set
                proBigDecimal = BigDecimal.ONE;
            }

            // System.out.println("Step: " + step);
            // System.out.println("Rand: " + random);
            // System.out.println("ProbSel: " + proBigDecimal);
            // System.out.println("Prob: " + proBigDecimal1);
            // System.out.println("ModProb: " + proBigDecimal2);

            currentProb = currentProb.add(proBigDecimal);
            // System.out.println("CurProb: " + currentProb);
            step++;
            // System.out.println("");
        }
        return step;
    }

}
