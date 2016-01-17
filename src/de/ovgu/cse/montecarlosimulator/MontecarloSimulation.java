package de.ovgu.cse.montecarlosimulator;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.ExecutionException;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlFactoryHelper;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;
import de.ovgu.cse.vecs.saml.importer.mdw.reference.Reference;
import de.ovgu.cse.vecs.saml.saml.Expression;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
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
    public MontecarloSimulation(String filePath) throws IOException, InterruptedException, 
    		ExecutionException, SamlException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException{
        this.samlSystem = SamlFileImportHelper.getSamlSystemFromFile( filePath );
        OptimizationResult result = runOptimizer();
        reviseAST(result);
    }
    
    private OptimizationResult runOptimizer() 
    		throws InterruptedException, ExecutionException, SamlException, 
    		NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
    	samlSystem.getAst().getContent().getComponent().get(0);
		HazardPathCalculator calculator = new HazardPathCalculator(samlSystem);
		NuSMVCounterExample counterExample = calculator.getHazardPath();
    	OptimizerConnector connector = new OptimizerConnector(counterExample);
		OptimizationResult result = connector.startOptimizer(2);
		return result;
    }
    
    public SimulationResult run() throws ValidationException {
    	Sampler sampler = new Sampler(samlSystem);
    	return sampler.getResult();
    }
    
    /**
     * use setProbability function to revise old ast to ast with new probabilities
     * @param result 
     * @throws SamlFabricationException 
     */
    private void reviseAST(OptimizationResult result) throws SamlFabricationException {
    	int i = 0;
    	for (ProbabilisticAssignment probassign : result.getProbassigns()) {
    		Reference proRef = new Reference(Double.toString(result.getProbabilities()[i]));
    		Expression prob = SamlFactoryHelper.createExpression(proRef);
    		probassign.setProbability(prob);
    	}
    }
}
