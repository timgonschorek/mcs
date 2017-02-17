package de.ovgu.cse.montecarlosimulator.simulator;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorHistoryToShortException;
import de.ovgu.cse.vecs.saml.simulator.ExtendedInterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class SamlSimulatorConnector {
    Simulator  samlSimulator;
    SamlSystem system;

    public SamlSimulatorConnector(SamlSystem samlSystem) throws ValidationException {
        this.system = samlSystem;
        samlSimulator = new ExtendedInterpretedSimulator(this.system);
        samlSimulator.setDecisionStrategy(new MCDecisionStrategy());
        samlSimulator.getCurrentState()
                .setInteractionPoint(true);
    }

    public Decision simOneStep() throws NoDecisionStrategyException, IncompleteDecisionException {
        Decision decision = samlSimulator.getDecisionStrategy()
                .makeDecision(samlSimulator.getActiveUpdates());
        this.samlSimulator.next(decision);
        return decision;
    }

    public void simNStep(int numberSteps) throws NoDecisionStrategyException, IncompleteDecisionException {
        this.samlSimulator.next(numberSteps);
    }

    public SimulatorHistory getHistory() {
        return samlSimulator.getHistory();
    }

    public void reset() {
        try {
            if (!samlSimulator.getCurrentState()
                    .isInteractionPoint())
                samlSimulator.backToInteraction();
        } catch (SimulatorHistoryToShortException e) {
            throw new RuntimeException(e);
        }
    }

    public SimulatorHistoryState getNextState() throws NoDecisionStrategyException, IncompleteDecisionException {
        samlSimulator.next();
        return getHistory().getCurrentState();
    }

    public void sync() {
        samlSimulator.syncHistoryToAst();
    }

    public SimulatorHistoryState getRootState() {
        SimulatorHistory history = getHistory();
        try {
            history.back();
        } catch (SimulatorHistoryToShortException e) {
            // found root node :)
        }
        return history.getCurrentState();
    }
}
