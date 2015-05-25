package de.ovgu.cse.montecarlosimulator;


import java.util.HashMap;
import java.util.Map;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.simulator.history.SimulatorHistoryState;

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
    
    private double simulate(SamlSystem samlSystem){      
        
        //hacked return value
        return 0;
    }
    
    private Map<Declaration, Integer> getInitiState(){
        Map<String, Integer> initStates = new HashMap<String, Integer>();
        for(Declaration decl : EcoreUtil2.getAllContentsOfType( samlSystem.getAst(), Declaration.class) ){
            initStates.put( decl , (ICalculable)decl.getInit())
        }
        
        SimulatorHistoryState initState = new SimulatorHistoryState();
    }
}
