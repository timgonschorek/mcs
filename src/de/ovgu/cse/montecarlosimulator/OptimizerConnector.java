package de.ovgu.cse.montecarlosimulator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;

import com.google.common.collect.Multimap;

import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.NextStateAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.simulator.decision.ProbAssignmentCalculator;

public class OptimizerConnector {

    final ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
    List<List<Integer>> pt;
    SamlSystem system;

    ProbabilityExtractor e;
    HashMap<ProbabilisticAssignment, Integer> probAssignToIndex;

    private OptimizerConnector() {
    };

    public static OptimizerConnector create(SamlSystem system) {
        OptimizerConnector c = new OptimizerConnector();
        c.system = system;
        c.e = new ProbabilityExtractor();
        c.e.initPvectors(system);
        c.probAssignToIndex = c.e.getProbAssignToIndex();
        return c;
    }

    public OptimizerConnector withUnparsedPT(List<List<String>> pt) {
        this.pt = parseHazard(pt);
        return this;
    }

    public OptimizerConnector withParsedPT(List<List<Integer>> pt) {
        this.pt = pt;
        return this;
    }

    public OptimizerConnector withCounterexamples(List<NuSMVCounterExample> counterExamples) {
        try {
            this.pt = createPtByCounterExamples(counterExamples);
        } catch (HazardNotReachableException e) {
        }
        return this;
    }

    private List<List<Integer>> parseHazard(List<List<String>> hazardPaths) {
        return hazardPaths.stream()
                .map(hazard -> {
                    return hazard.stream()
                            .map(extractHazardValue())
                            .collect(Collectors.toList());
                })
                .collect(Collectors.toList());
    }

    private Function<? super String, Integer> extractHazardValue() {
        return entry -> {
            try {
                return Integer.parseInt(entry);
            } catch (NumberFormatException exc) {
                String stringDecl = StringUtils.substringBefore(entry, "'=");
                int value = Integer.parseInt(StringUtils.substringAfter(entry, "'="));
                Declaration declaration = (Declaration) SamlAstHelper.findByFQN(system.getAst(), stringDecl);
                for (Entry<ProbabilisticAssignment, Integer> probAssignEntry : probAssignToIndex.entrySet()) {
                    if (isProbAssignment(probAssignEntry.getKey(), value, declaration)) {
                        return probAssignEntry.getValue();
                    }
                }
                return probAssignToIndex.get(value);
            }
        };
    }

    private boolean isProbAssignment(ProbabilisticAssignment key, int value, Declaration declaration) {
        List<NextStateAssignment> nextStates = SamlAstHelper.collectAllOfType(key, NextStateAssignment.class)
                .stream()
                .filter(next -> next.getValue() != null)
                .collect(Collectors.toList());
        if (nextStates.get(0)
                .getNewState()
                .getRef()
                .equals(declaration)
                && ValueParseHelper.getNumericValue(nextStates.get(0)
                        .getValue())
                        .equals(new BigDecimal(value))) {
            return true;
        }
        return false;
    }

    public HashMap<ProbabilisticAssignment, Integer> getProbAssignToIndex() {
        return probAssignToIndex;
    }

    public ProbabilityExtractor getExtractor() {
        return e;
    }

    /**
     * starts the optimizer with the needed parameters, the pm value has to be
     * adjust, if the lowest probability is lower then this bound
     * 
     * @return a class which contains the optimization result and the the
     *         probAssignToIndex Hashmap
     */
    public OptimizationResult startOptimizer() {
        SamlLogger.SIMULATOR.info("####### pl ########");
        String test = "";
        for (int i = 0; i < e.pl().length; ++i) {
            test += e.pl()[i] + " ";
        }
        SamlLogger.SIMULATOR.info(test);
        SamlLogger.SIMULATOR.info("####### pv ########");
        test = "";
        for (int i = 0; i < e.pv().length; ++i) {
            test += e.pv()[i] + ";";
        }
        SamlLogger.SIMULATOR.info(test);
        SamlLogger.SIMULATOR.info("####### p ########");
        test = "";
        for (int i = 0; i < e.p().length; ++i) {
            test += e.p()[i] + ";";
        }

        SamlLogger.SIMULATOR.info(test);

        // refill algorithm, to remove when loop detecting is working
        int max = 0;
        for (List<Integer> row : pt) {
            if (row.size() > max) {
                max = row.size();
            }
        }
        for (List<Integer> row : pt) {
            int rowSize = row.size();
            for (int i = 0; i < max; i++) {
                if (i >= rowSize) {
                    row.add(row.get(i - 1));
                }
            }
        }

        test = "";
        StringBuilder output = new StringBuilder();
        for (List<Integer> i : pt) {
            for (Integer j : i) {
                output.append(j);
                output.append(" ");
            }
            output.append(System.lineSeparator());
        }
        SamlLogger.SIMULATOR.info("####### pt ########");
        SamlLogger.SIMULATOR.info(output.toString());

        test = "";
        for (int i = 0; i < pt.size(); i++) {
            for (int j = 0; j < pt.get(i)
                    .size(); j++) {
                test += e.p()[pt.get(i)
                        .get(j)] + " ";
            }
            test += System.lineSeparator();
        }
        SamlLogger.SIMULATOR.info("####### pt-prob ########");
        SamlLogger.SIMULATOR.info(test);
        SamlLogger.SIMULATOR.info("###############");

        // vector with minimal values. The calculation will not
        // deliver smaller new values for the ImportanceSampling

        double[] pm = new double[e.p().length];
        for (int i = 0; i < e.p().length; i++) {
            pm[i] = 0.00000000000000001; // airbag
            // pm[i] = 0.00000001; // elbtunnel
        }

        // #############################
        ISTO.Init(e.p().length); // general dimension for the input and
                                 // output vectors p, pm, pl, pv and ps

        ISTO.setP(e.p()); // vector with all probabilities from the original
                          // model
        ISTO.setPv(e.pv());
        ISTO.setPl(e.pl());
        ISTO.setPm(pm);

        ISTO.setPt(pt);
        ISTO.setMaxiter(22);
        ISTO.setepsF(1e-200);
        ISTO.checkinput();
        ISTO.ExcuteCalculation();

        SamlLogger.SIMULATOR.info(ISTO.getLog());
        Double[] ps = getDoubleArray(ISTO.getPs());

        SamlLogger.SIMULATOR.info("new p vals");
        test = "";
        for (int i = 0; i < ps.length; ++i) {
            test += ps[i] + ";";
        }
        SamlLogger.SIMULATOR.info(test);

        test = "";
        for (int i = 0; i < pt.size(); i++) {
            for (int j = 0; j < pt.get(i)
                    .size(); j++) {
                test += ps[pt.get(i)
                        .get(j)] + " ";
            }
            test += System.lineSeparator();
        }

        SamlLogger.SIMULATOR.info("####### pt-prob-new-prob ########");
        SamlLogger.SIMULATOR.info(test);
        SamlLogger.SIMULATOR.info("###############");

        return new OptimizationResult(ps, probAssignToIndex, pt);
    }

    private Double[] getDoubleArray(double[] ps) {
        Double[] res = new Double[ps.length];
        for (int i = 0; i < ps.length; i++) {
            res[i] = ps[i];
        }
        return res;
    }

    private List<List<Integer>> createPtByCounterExamples(List<NuSMVCounterExample> counterExamples)
            throws HazardNotReachableException {
        List<List<Integer>> new_pt = new ArrayList<>();
        for (int counterExampleIndex = 0; counterExampleIndex < counterExamples.size(); counterExampleIndex++) {
            NuSMVCounterExample counterexample = counterExamples.get(counterExampleIndex);
            SamlSystem newSystem = counterexample.getSamlSystem();
            e.initPvectors(newSystem);
            final ProbAssignmentCalculator probCalculator = new ProbAssignmentCalculator(counterexample.getHistory(),
                    counterexample.getSamlSystem());
            final Multimap<Integer, ProbabilisticAssignment> hazard = probCalculator.calculate();
            final List<ProbabilisticAssignment> probs = new ArrayList<>(hazard.values());
            List<Integer> pt_row = new ArrayList<>();
            for (int stateIndex = 0; stateIndex < probs.size(); stateIndex++) {
                if (e.getProbAssignToIndex()
                        .get(probs.get(stateIndex)) != null) {
                    int probabilityIndex = e.getProbAssignToIndex()
                            .get(probs.get(stateIndex));
                    pt_row.add(probabilityIndex);
                }
            }
            new_pt.add(pt_row);
        }
        return new_pt;
    }
}
