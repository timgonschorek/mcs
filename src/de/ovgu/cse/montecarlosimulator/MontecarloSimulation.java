package de.ovgu.cse.montecarlosimulator;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.simulator.Sampler;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;

/**
 * 
 * @author Ben Rabeler
 *
 */
public class MontecarloSimulation {
    private SamlSystem samlSystem;
    private final int simulationLength;
    private final int pathLength;
    
    /**
     * 
     * @param filePath
     * @throws IOException 
     * @throws SamlException 
     * @throws ExecutionException 
     * @throws InterruptedException 
     * @throws IncompleteDecisionException 
     * @throws NoDecisionStrategyException 
     * @throws SimulatorHistoryToShortException 
     * @throws InvocationTargetException 
     * @throws IllegalArgumentException 
     * @throws IllegalAccessException 
     * @throws SecurityException 
     * @throws NoSuchMethodException 
     */
    public MontecarloSimulation(String filePath, int simulationLength, int pathLength) throws IOException, InterruptedException, 
    		ExecutionException, SamlException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException{
        this.samlSystem = SamlFileImportHelper.getSamlSystemFromFile( filePath );
        this.simulationLength = simulationLength;
        this.pathLength = pathLength;
        OptimizationResult result = runOptimizer();
        reviseAST(result);
    }
    
    private OptimizationResult runOptimizer() 
    		throws InterruptedException, ExecutionException, SamlException, 
    		NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
    	samlSystem.getAst().getContent().getComponent().get(0);
		HazardPathCalculator calculator = new HazardPathCalculator(samlSystem, 
				simulationLength);
		List<NuSMVCounterExample> counterExample = calculator.getHazardPath();
		samlSystem = counterExample.get(0).getSamlSystem();
    	OptimizerConnector connector = new OptimizerConnector(counterExample);
		OptimizationResult result = connector.startOptimizer(1);
		return result;
    }
    
    public List<SimulationResult> run() throws ValidationException {
    	List<Spec> specs = SamlAstHelper.collectAllOfType(samlSystem.getAst(), Spec.class);
    	Sampler sampler = new Sampler(samlSystem, simulationLength, pathLength, specs);
    	return sampler.getResults();
    }
    
    /**
     * use setProbability function to revise old ast to ast with new probabilities
     * @param result 
     * @throws SamlFabricationException 
     */
    private void reviseAST(OptimizationResult result) throws SamlFabricationException {
    	for (Map.Entry<ProbabilisticAssignment, Integer>  entry : result.getProbassigns().entrySet()) {
    		Integer i = entry.getValue();
    		ProbabilisticAssignment probassign = entry.getKey();
    		probassign.setModifiedProbability(BigDecimal.valueOf(result.getProbabilities()[i]));
    	}
    }
}
