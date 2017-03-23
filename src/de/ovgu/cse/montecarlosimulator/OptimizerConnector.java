package de.ovgu.cse.montecarlosimulator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import com.google.common.collect.Multimap;
import com.google.inject.Injector;

import de.ovgu.cse.montecarlosimulator.hazard.HazardRepresentationDecryptor;
import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlStandaloneSetup;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.simulator.decision.ProbAssignmentCalculator;

public class OptimizerConnector {

    final ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
    List<List<Integer>> pt;
    SamlSystem system;

    ProbabilityExtractor e;
    HashMap<ProbabilisticAssignment, Integer> probAssignToIndex;

    private OptimizerConnector() {
        SamlParseHelper.getStandaloneInstance();
        Injector injector = new SamlStandaloneSetup().createInjector();
        injector.injectMembers(this);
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
        HazardRepresentationDecryptor decryptor = new HazardRepresentationDecryptor(system, probAssignToIndex);
        this.pt = decryptor.parseHazard(pt);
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

    public OptimizerConnector withProbAssignments(List<List<ProbabilisticAssignment>> probAssignmentPaths) {
        this.pt = createPtByProbAssigns(probAssignmentPaths);
        return this;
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

        BigDecimal[] pm = new BigDecimal[e.p().length];
        for (int i = 0; i < e.p().length; i++) {
            pm[i] = new BigDecimal("0.00000000000000001"); // airbag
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
        ISTO.setMaxiter(200);
        ISTO.setepsF(1e-200);
        ISTO.checkinput();
        ISTO.ExcuteCalculation();

        SamlLogger.SIMULATOR.info(ISTO.getLog());
        BigDecimal[] ps = ISTO.getPs();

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

    // private BigDecimal[] getDoubleArray(BigDecimal[] ps) {
    // BigDecimal[] res = new BigDecimal[ps.length];
    // // for (int i = 0; i < ps.length; i++) {
    // // res[i] = ps[i] < 0 ? BigDecimal.ZERO : ps[i];
    // // res[i] = res[i] > 1 ? 1.0 : res[i];
    // // }
    // return res;
    // }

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

    private List<List<Integer>> createPtByProbAssigns1(List<List<ProbabilisticAssignment>> probAssignmentPaths) {
        List<List<Integer>> new_pt = new ArrayList<>();
        List<Integer> indexHazard = new LinkedList<>();
        for (List<ProbabilisticAssignment> hazard : probAssignmentPaths) {

            for (ProbabilisticAssignment assignment : hazard) {
                indexHazard.add(e.getProbAssignToIndex()
                        .get(assignment));
            }

        }
        new_pt.add(indexHazard);
        return new_pt;
    }

    private List<List<Integer>> createPtByProbAssigns(List<List<ProbabilisticAssignment>> probAssignmentPaths) {
        List<List<Integer>> new_pt = new ArrayList<>();

        for (List<ProbabilisticAssignment> hazard : probAssignmentPaths) {
            List<Integer> indexHazard = new LinkedList<>();
            for (ProbabilisticAssignment assignment : hazard) {
                indexHazard.add(e.getProbAssignToIndex()
                        .get(assignment));
            }
            new_pt.add(indexHazard);
        }

        return new_pt;
    }
}
