package de.ovgu.cse.montecarlosimulator.simulator;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.eclipse.xtext.EcoreUtil2;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class MCDecisionStrategy implements DecisionStrategy {

    // Cache for avoiding constant searches for prob assignments in the AST
    Multimap<Update, ProbabilisticAssignment>                  updateCache     = ArrayListMultimap.create();
    Multimap<ProbabilisticAssignment, ProbabilisticAssignment> probAssignCache = ArrayListMultimap.create();

    @Override
    public Decision makeDecision(Map<Component, Update> activeUpdates) {
        Decision returnDecision = new Decision();

        for (Entry<Component, Update> entry : activeUpdates.entrySet()) {

            Collection<ProbabilisticAssignment> allContentsOfType = updateCache.containsKey(entry.getValue())
                    ? updateCache.get(entry.getValue()) : collectProbAssignPerUpdate(entry);
            List<ProbabilisticAssignment> filteredContentsOfType = allContentsOfType.stream()
                    .collect(Collectors.toList());

            // remove all probabilisticAssignment, which are contained by
            // another one -> proxy
            for (ProbabilisticAssignment pa : allContentsOfType) {
                Collection<ProbabilisticAssignment> probAssigns = probAssignCache.containsKey(pa)
                        ? probAssignCache.get(pa) : collectSubProbAssigns(pa);
                for (ProbabilisticAssignment probAss : probAssigns) {
                    filteredContentsOfType.remove(probAss);
                }
            }

            int step = selectStep(filteredContentsOfType);
            ProbabilisticAssignment pa = filteredContentsOfType.get(step);
            returnDecision.putProbability(pa, pa.getModifiedProbability());
            returnDecision.putComponentAssignments(entry.getKey(), pa.getNextStateAssignments());
        }

        return returnDecision;
    }

    private Collection<ProbabilisticAssignment> collectProbAssignPerUpdate(Entry<Component, Update> entry) {
        Collection<ProbabilisticAssignment> assigns = EcoreUtil2.getAllContentsOfType(entry.getValue(),
                ProbabilisticAssignment.class);
        this.updateCache.putAll(entry.getValue(), assigns);
        return assigns;
    }

    private Collection<ProbabilisticAssignment> collectSubProbAssigns(ProbabilisticAssignment pa) {
        Collection<ProbabilisticAssignment> assigns = EcoreUtil2.getAllContentsOfType(pa,
                ProbabilisticAssignment.class);
        probAssignCache.putAll(pa, assigns);
        return assigns;
    }

    private int selectStep(List<ProbabilisticAssignment> filteredContentsOfType) {
        BigDecimal random = new BigDecimal(Math.random());
        ; // TODO choose another Random Number
          // Generator?!
        BigDecimal currentProb = BigDecimal.ZERO;
        int step = -1;
        while (currentProb.compareTo(random) < 0) {
            BigDecimal proBigDecimal;

            if (filteredContentsOfType.get(step + 1)
                    .getModifiedProbability() != null) { // Optimized
                                                         // P
                proBigDecimal = filteredContentsOfType.get(step + 1)
                        .getModifiedProbability();
            } else if (filteredContentsOfType.get(step + 1)
                    .getProbability() != null) { // Not
                                                 // Optimized
                                                 // P
                proBigDecimal = ValueParseHelper.getNumericValue(filteredContentsOfType.get(step + 1)
                        .getProbability());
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
