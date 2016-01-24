package de.ovgu.cse.montecarlosimulator.simulator;

import de.ovgu.cse.montecarlosimulator.simulator.decisionstrategy.MCDecisionStrategy;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;
import de.ovgu.cse.vecs.saml.simulator.history.UnknownSimulatorHistoryStateException;

public class SamlSimulatorConnector {
    Simulator samlSimulator;
    SamlSystem system;
    
    public SamlSimulatorConnector(SamlSystem samlSystem) throws ValidationException{
    	this.system = samlSystem;
    	samlSimulator = new InterpretedSimulator(this.system);
        samlSimulator.setDecisionStrategy(new MCDecisionStrategy());
        samlSimulator.getCurrentState().setInteractionPoint(true);
    }
    
    public void simOneStep() throws NoDecisionStrategyException, IncompleteDecisionException{
        this.samlSimulator.next();
    }
    
    public void simNStep(int numberSteps) throws NoDecisionStrategyException, IncompleteDecisionException{
        this.samlSimulator.next( numberSteps );
    }
    
    private SimulatorHistory getHistory(){
        return samlSimulator.getHistory();
    }
    
    public void reset()  {
    	try {
    		if (!samlSimulator.getCurrentState().isInteractionPoint())
    			samlSimulator.backToInteraction();
		} catch (SimulatorHistoryToShortException e) {
			e.printStackTrace();
		}
    }
    
    public SimulatorHistoryState getNextState() throws NoDecisionStrategyException, IncompleteDecisionException{
        samlSimulator.next();   
        return getHistory().getCurrentState();
    }
    
    public SimulatorHistoryState getRootState(){
        SimulatorHistory history = getHistory();
        try {
            history.back();
        } catch (SimulatorHistoryToShortException e) {
            //found root node :)
        }
        return history.getCurrentState();
    }
}
