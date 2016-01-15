package de.ovgu.cse.montecarlosimulator.simulator;

import java.util.LinkedList;
import java.util.List;

import de.ovgu.cse.montecarlosimulator.model.Path;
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
    
    public SamlSimulatorConnector(SamlSystem samlSystem) throws ValidationException{
        samlSimulator = new InterpretedSimulator(samlSystem);
        samlSimulator.setDecisionStrategy(new MCDecisionStrategy());
    }
    
    private void simOneStep() throws NoDecisionStrategyException, IncompleteDecisionException{
        this.samlSimulator.next();
    }
    
    private void simNStep(int numberSteps) throws NoDecisionStrategyException, IncompleteDecisionException{
        this.samlSimulator.next( numberSteps );
    }
    
    private SimulatorHistory getHistory(){
        return samlSimulator.getHistory();
    }
    
    private void setSimulator( SimulatorHistoryState state ) throws UnknownSimulatorHistoryStateException{
        samlSimulator.backToState( state );
    }
    
    public SimulatorHistoryState getNextState() throws NoDecisionStrategyException, IncompleteDecisionException{
        samlSimulator.next();   
        return getHistory().getCurrentState();
    }
    
    private SimulatorHistoryState getRootState(){
        SimulatorHistory history = getHistory();
        try {
            history.back();
        } catch (SimulatorHistoryToShortException e) {
            //found root node :)
        }
        return history.getCurrentState();
    }
    
    public List<Path> getPaths(){
        LinkedList<Path> pathS = new LinkedList<>();
        SimulatorHistoryState root = getRootState();
        
        return pathS;
    }   
}
