package de.ovgu.cse.montecarlosimulator.simulator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import de.ovgu.cse.montecarlosimulator.calculation.Calculator;
import de.ovgu.cse.montecarlosimulator.calculation.Path;
import de.ovgu.cse.montecarlosimulator.calculation.exceptions.AlreadyStoppedException;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorException;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.Types;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Finally;
import de.ovgu.cse.vecs.saml.saml.Globally;
import de.ovgu.cse.vecs.saml.saml.Not;
import de.ovgu.cse.vecs.saml.saml.Or;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class Sampler {
    final StateMachine           system;
    final SamlSimulatorConnector simulator;
    final int                    pathLength;
    final int                    runs;
    final double                 confidenceQuality;
    final List<Spec>             specs;
    boolean                      logPaths;

    public Sampler(SamlSystem system, int runs, int pathLength, List<Spec> specs, double confidenceQuality,
            boolean logPaths) throws ValidationException {
        simulator = new SamlSimulatorConnector(system);
        this.runs = runs;
        this.specs = specs;
        this.system = system.getAst();
        this.pathLength = pathLength;
        this.confidenceQuality = confidenceQuality;
        this.logPaths = logPaths;
    }

    public List<SimulationResult> getResults() {
        List<SimulationResult> results = new ArrayList<>();
        for (Spec spec : specs) {
            results.add(this.getResult(spec));
        }
        return results;
    }

    private SimulationResult getResult(Spec spec) {
        /*
         * SamlTranslator trans = new SamlTranslator(null); StringBuffer out =
         * new StringBuffer(""); try { trans.translate(this.system, out); }
         * catch (SamlTransformationException e) { e.printStackTrace(); }
         * System.out.println(out);
         */
        if (spec.getContent() instanceof Or) {
            Or or = (Or) spec.getContent();
            spec.setContent(or.getLeft());
        }

        Calculator calc = new Calculator(confidenceQuality);
        List<Path> paths = new ArrayList<>();
        for (int i = 0; i < runs; i++) {
            simulator.reset();
            Path path = new Path();
            simulatePath(spec, path);
            logPathResult(calc, path);
            if (path.isSuccess())
                paths.add(path);
            if (logPaths)
                SamlLogger.SIMULATOR.info("Finished " + i + " runs");

            if (!logPaths && i % 200 == 0) {
                SamlLogger.SIMULATOR.info("Finished " + i + " runs");
            }

        }
        SimulationResult result = new SimulationResult(calc.getExpectedValue(), calc.getConfidenceInterval(),
                paths.size(), calc.getVariance());
        try {
            calc.stop();
        } catch (AlreadyStoppedException e) {
            e.printStackTrace();
        }
        return result;
    }

    private void logPathResult(Calculator calc, Path path) {
        calc.addPath(path);
        if (logPaths) {
            if (path.isSuccess()) {
                SamlLogger.SIMULATOR.info(" Path found: " + path.getOriginalProb()
                        .doubleValue() + " Mod Prob"
                        + path.getModifiedProb()
                                .doubleValue());

            } else {
                SamlLogger.SIMULATOR.info(" Path not found: " + path.getOriginalProb()
                        .doubleValue() + " Mod Prob"
                        + path.getModifiedProb()
                                .doubleValue());
            }
        }
    }

    private void simulatePath(Spec spec, Path path) {
        for (int i = 0; i < pathLength; i++) {
            try {
                handleState(spec, path);
                if (path.isSuccess()) {
                    return;
                }
            } catch (SimulatorException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void handleState(Spec spec, Path path) throws SimulatorException {
        Decision decision = simulator.simOneStep();
        SimulatorHistoryState state = simulator.getHistory()
                .getCurrentState();
        handleSpec(spec, path, state);
        // if (!path.isSuccess())
        calculateStateProb(path, state, decision.getProbabilisticAssignments());
    }

    private void calculateStateProb(Path path, SimulatorHistoryState state, Set<ProbabilisticAssignment> probAssigns) {
        BigDecimal probability = BigDecimal.ONE;
        BigDecimal probabilityModified = BigDecimal.ONE;

        if (logPaths)
            System.out.println(state);

        for (ProbabilisticAssignment assign : probAssigns) {
            BigDecimal assignProb = ValueParseHelper.getProbabilityValue(assign);
            probability = probability.multiply(assignProb);
            if (assign.getModifiedProbability() != null) {
                BigDecimal assignModProb = assign.getModifiedProbability();
                probabilityModified = probabilityModified.multiply(assignModProb);
                // System.out.println("assignModProb: " +
                // assignModProb.doubleValue());
                // System.out.println("probabilityModified: "
                // +probabilityModified.doubleValue() );
                // System.out.println("assignProb: " +
                // assignProb.doubleValue());
                // System.out.println("probability: " +
                // probability.doubleValue());
                // System.out.println("");
            }
        }
        if (logPaths)
            System.out.println(" prob " + probability + " modProb: " + probabilityModified);

        path.addOriginalProb(probability);
        path.addModifiedProb(probabilityModified);
        // System.out.println("Path: " + path.getOriginalProb().doubleValue() +
        // " Mod: "+ path.getModifiedProb().doubleValue());
        // System.out.println("");
    }

    private void handleSpec(Spec spec, Path path, SimulatorHistoryState state) {
        Types type = SamlAstHelper.collectAllOfTypes(spec, Finally.class, Globally.class);

        for (Finally fnl : type.get(Finally.class)) {
            boolean fmlVal = ValueParseHelper.getBooleanValue(fnl.getFormula());
            if (fmlVal) {
                path.success();
            }
        }

        for (Globally glb : type.get(Globally.class)) {
            Not not = (Not) glb.getFormula();
            boolean fmlVal = ValueParseHelper.getBooleanValue(not.getExpr());

            if (fmlVal) {
                path.success();
            }
        }
    }
}
