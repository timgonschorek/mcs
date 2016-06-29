package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.eclipse.jface.preference.PreferenceStore;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.uml.SamlFabricationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.ModelCheckingTool;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVTrueResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack;
import de.ovgu.cse.vecs.saml.modification.translation.nusmv.NuSMVTranslator;

/**
 * Simple calculator class that runs bounded model checking on current
 * {@link SamlSystem}.<br>
 * <b>Note:</b> It's necessary to specify a valid LTL in related SAML model.
 * 
 * @author Matthias Schildwächter
 * @author Ben Rabeler
 *
 *         TODO: set {@link #nusmvPath} by {@link PreferenceStore}
 */
public class HazardPathCalculator {
    SamlSystem   samlSystem;
    final int    pathLength;
    final String nusmvPath = ConfigPathHelper.getNuxmvPath("config.xml");
    final int    maxHazardPathAmount;

    /**
     * Constructs new {@link HazardPathCalculator} by current {@link SamlSystem}
     * and max path length.
     * 
     * @param system
     *            current saml system, which is consisting of a valid model and
     *            ltl
     * @param pathLength
     *            max path length for bounded model checking
     */
    public HazardPathCalculator(SamlSystem system, int pathLength, int maxHazardPathAmount) {
        this.samlSystem = system;
        this.pathLength = pathLength;
        this.maxHazardPathAmount = maxHazardPathAmount;
    }

    /**
     * Tries to find ten at most hazard paths.
     * 
     * @return hazard path represented as {@link NuSMVCounterExample}
     * @throws SamlFabricationException
     */
    public List<NuSMVCounterExample> getHazardPath() throws SamlFabricationException {
        List<NuSMVCounterExample> rtn = new ArrayList<>();

        SamlLogger.SIMULATOR.info("Begin Search For CounterExamples");
        for (int i = 1; i < maxHazardPathAmount; i++) {
            NuSMVCounterExample counterExample = null;
            try {
                counterExample = calculateHazardPath();
            } catch (SamlTrueResultException e) {
                SamlLogger.SIMULATOR.info("True Result Found");
            }

            if (counterExample == null) {
                SamlLogger.SIMULATOR.info("No CounterExample Found, Stop Searching for CE");
                break;
            }
            samlSystem = counterExample.getSamlSystem();

            SpecRevisor.reviseAst(counterExample, samlSystem);
            rtn.add(counterExample);
            SamlLogger.SIMULATOR.info("Counterexample found. Now " + i + " Counterexamples found");
        }

        return rtn;
    }

    /**
     * @return found hazard path represented as {@link NuSMVCounterExample}
     */
    public NuSMVCounterExample calculateHazardPath() throws SamlTrueResultException {
        String result = null;
        try {
            result = runBMC();
        } catch (Exception ex) {
            SamlLogger.NUSMV.error("Unable to perform model check!", ex);
            throw new RuntimeException(ex);
        }
        ParsedNuSMVOutput parsed;
        ArrayList<NuSMVResult> parsedResults = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new StringReader(result))) {
            parsed = new ParsedNuSMVOutput(br, samlSystem);
            parsedResults = parsed.getResults();
        } catch (IOException ex) {
            SamlLogger.NUSMV.error("Couldn't close stream!", ex);
        }
        return getCounterExample(parsedResults);
    }

    /**
     * Finds and returns first occurrence of {@link NuSMVCounterExample} in
     * results.
     * 
     * @param results
     *            list of results retrieved by
     *            {@link ParsedNuSMVOutput#getResults()}
     * @return TODO: throw exception if counterExample is null
     */
    private NuSMVCounterExample getCounterExample(ArrayList<NuSMVResult> results) throws SamlTrueResultException {
        final Iterator<NuSMVResult> it = results.iterator();
        NuSMVCounterExample counterExample = null;
        while (it.hasNext() && counterExample == null) {
            NuSMVResult currentResult = it.next();
            if (currentResult instanceof NuSMVCounterExample) {
                counterExample = (NuSMVCounterExample) currentResult;
            }
            if (currentResult instanceof NuSMVTrueResult) {
                throw new SamlTrueResultException(currentResult);
            }
        }
        // SimulatorHistoryState newLastState =
        // counterExample.getHistory().newState();
        // newLastState.putStateValue(newLastState.getPreviousState().getNumericStateValues());
        return counterExample;
    }

    /**
     * Calls NuXMV to run bounded model checking on
     * {@link HazardPathCalculator#samlSystem} and returns its output.
     * 
     * @return NuXMV console output
     * @throws ExecutionException
     * @throws InterruptedException
     * @throws SamlException
     * @throws IOException
     */
    private String runBMC() throws SamlException, InterruptedException, ExecutionException, IOException {
        final String[] options = { "-bmc", "-bmc_length", String.valueOf(pathLength) };
        final ModelCheckingTool checkingTool = new ModelCheckingTool(new NuXMVAdaptor(nusmvPath, options, false));
        ModificationStack stack = new ModificationStack(samlSystem, NuSMVTranslator.class);
        StringBuffer transformedSystem = new StringBuffer();
        stack.performModifications(transformedSystem);
        String result = checkingTool.performModelCheck(transformedSystem.toString(), samlSystem.getAst().getSpec())
                .get().getResult();
        // String result =
        // checkingTool.performTranslationAndModelCheck(samlSystem).get().getResult();
        return result;
    }
}
