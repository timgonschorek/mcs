package de.ovgu.cse.montecarlosimulator;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Declaration;

/**
 * 
 * @author Ben Rabeler
 *
 */
public class MontecarloSimulation {
    private final String filePath;
    private SamlSystem samlSystem;
    
    /**
     * 
     * @param filePath
     */
    public MontecarloSimulation(String filePath){
        this.filePath = filePath;
        this.samlSystem = SamlFileImportHelper.getSamlSystemFromFile( filePath );
        OptimizationResult result = runOptimizer();
        reviseAST(result);
        //TODO parse optimization result in simulator
    }
    
    private OptimizationResult runOptimizer() {
    	return null;
    }
    
    public SimulationResult run() throws ValidationException {
    	Sampler sampler = new Sampler(samlSystem);
    	return sampler.getResult();
    }
    
    /**
     * TODO use setProbability function to revise old ast to ast with new probabilities
     * @param result 
     */
    private void reviseAST(OptimizationResult result) {
    	
    }
    
    private Map<Declaration, BigInteger> getInitiState(){
        Map<Declaration, BigInteger> initStates = new HashMap<>();
        for(Declaration decl : EcoreUtil2.getAllContentsOfType( samlSystem.getAst(), 
        		Declaration.class) ){
            initStates.put(decl, ValueParseHelper.getNumericValue(decl.getInit()).toBigInteger());
        }
        return initStates;
    }
}
