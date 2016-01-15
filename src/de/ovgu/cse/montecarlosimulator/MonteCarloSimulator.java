package de.ovgu.cse.montecarlosimulator;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.montecarlosimulator.simulator.SamlSimulatorConnector;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Declaration;

/**
 * 
 * @author Ben Rabeler
 *
 */
public class MonteCarloSimulator {
    private String      filePath ="";
    private SamlSystem  samlSystem;
    
    /**
     * 
     * @param filePath
     */
    public MonteCarloSimulator(String filePath){
        this.filePath = filePath;
        this.samlSystem = SamlFileImportHelper.getSamlSystemFromFile( filePath );        
    }
    
    public double simulate(SamlSystem samlSystem){      
        return 0;
    }
    
    public double simulate(String filePath){      
        return 0;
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
