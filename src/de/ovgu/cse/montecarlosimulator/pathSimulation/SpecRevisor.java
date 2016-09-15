package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.language.SamlAstNotAvailable;
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
import de.ovgu.cse.vecs.saml.exceptions.uml.SamlFabricationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlFactoryHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.SamlTranslator;
import de.ovgu.cse.vecs.saml.saml.Comparison;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.Expression;
import de.ovgu.cse.vecs.saml.saml.Finally;
import de.ovgu.cse.vecs.saml.saml.Next;
import de.ovgu.cse.vecs.saml.saml.Not;
import de.ovgu.cse.vecs.saml.saml.Or;
import de.ovgu.cse.vecs.saml.saml.RelationalOperator;
import de.ovgu.cse.vecs.saml.saml.SamlFactory;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.saml.VariableQualifier;
import de.ovgu.cse.vecs.saml.saml.impl.NumberLiteralImpl;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

/**
 * Assume a CounterExample representing a Hazard Path was found. After that the
 * goal is to find another Hazard Path Therefore the found Hazard has to be
 * excluded. Therefore to a existing Specification S the following formula H is
 * added: !S | H
 * 
 * with a H as a hazard path which has the for a path (h1, h2, .., h_n) the
 * following form:
 * 
 * H = h1 and h2 and ... and h3
 * 
 * @author Ben Rabeler
 *
 */
public class SpecRevisor {

    public static void reviseAst(NuSMVCounterExample counterExample, SamlSystem samlSystem)
            throws SamlFabricationException {
        Or or = SamlFactory.eINSTANCE.createOr();
        Expression cnt = samlSystem.getAst().getSpec().get(0).getContent();
        or.setLeft(cnt);

        List<SimulatorHistoryState> trace = counterExample.getHistory().getCurrentState().getTrace();

        List<Expression> stateList = extractStateList(counterExample, trace);
        Spec newCont = counterExample.getSamlSystem().getAst().getSpec().get(0);
        handleHazard(counterExample, newCont.getContent(), stateList);
        Expression cnf = SamlFactoryHelper.createCNF(stateList);
        or.setRight(cnf);

        samlSystem.getAst().getSpec().get(0).setContent(or);

        SamlTranslator trans = new SamlTranslator(null);
        StringBuffer out = new StringBuffer("");
        try {
            trans.translate(samlSystem.getAst(), out);
        } catch (SamlTransformationException | SamlAstNotAvailable | IOException e) {
            e.printStackTrace();
        }
        System.out.println("or: " + out);
    }

    /**
     * @return a list of expressions representing state formulas
     * @throws SamlFabricationException
     */
    private static List<Expression> extractStateList(NuSMVCounterExample counterExample,
            List<SimulatorHistoryState> trace) throws SamlFabricationException {
        List<Expression> stateList = new ArrayList<>();

        for (int counterExampleIndex = 0; counterExampleIndex < counterExample.getHistory().getKnownStates()
                .size(); counterExampleIndex++) {
            SimulatorHistoryState state = trace.get(counterExampleIndex);
            if (counterExampleIndex > 0) {
                extractState(stateList, counterExampleIndex, state);
            }
        }
        return stateList;
    }

    private static void handleHazard(NuSMVCounterExample counterExample, Expression cnt, List<Expression> stateList) {
        List<Not> specs = SamlAstHelper.collectAllOfType(cnt, Not.class);

        for (Not not : specs) {
            Next next = SamlFactory.eINSTANCE.createNext();
            Next prevNext = createPrevNext(counterExample.getHistory().getKnownStates().size(), next);
            if (not.getExpr() instanceof Finally) {
                Finally finly = (Finally) not.getExpr();
                prevNext.setFormula(finly.getFormula());
            } else {
                prevNext.setFormula(not);
            }

            stateList.add(next);
        }
    }

    private static void extractState(List<Expression> stateList, int j, SimulatorHistoryState state)
            throws SamlFabricationException {
        Next next = SamlFactory.eINSTANCE.createNext();
        Next prevNext = createPrevNext(j, next);

        List<Expression> declerationList = new ArrayList<>();
        for (Entry<Declaration, BigDecimal> entry : state.getNumericStateValues().entrySet()) {
            Comparison comp = createCompartison(entry.getKey(), entry.getValue());
            declerationList.add(comp);
        }
        Expression declCNF = SamlFactoryHelper.createCNF(declerationList);
        prevNext.setFormula(declCNF);

        stateList.add(next);
    }

    private static Comparison createCompartison(Declaration decl, BigDecimal number) throws SamlFabricationException {
        Comparison comp = SamlFactory.eINSTANCE.createComparison();
        comp.setRelation(RelationalOperator.EQUALS);

        VariableQualifier varQual = SamlFactoryHelper.getVariableQualifierFromNode(decl);
        NumberLiteralImpl numberLit = SamlFactoryHelper.createNumber(number);

        comp.setLeft(varQual);
        comp.setRight(numberLit);
        return comp;
    }

    private static Next createPrevNext(int j, Next next) {
        Next prevNext = next;
        for (int k = 0; k < j - 1; k++) {
            Next newNext = SamlFactory.eINSTANCE.createNext();
            prevNext.setFormula(newNext);
            prevNext = newNext;
        }
        return prevNext;
    }
}
