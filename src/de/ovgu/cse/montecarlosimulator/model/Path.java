package de.ovgu.cse.montecarlosimulator.model;

import java.util.LinkedList;

import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class Path {
    LinkedList<SimulatorHistoryState> states = new LinkedList<SimulatorHistoryState>();
    
    public void addState(SimulatorHistoryState state){
        this.states.add(state);
    }
    
    public LinkedList<SimulatorHistoryState> getStates(){
        return this.states;
    }
    
    public double getProb(){
        return 1;
    }
}
