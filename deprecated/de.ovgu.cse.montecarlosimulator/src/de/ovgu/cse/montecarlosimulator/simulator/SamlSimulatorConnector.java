package de.ovgu.cse.montecarlosimulator.simulator;

import java.util.List;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorException;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.RandomDecisionStrategy;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class SamlSimulatorConnector {
    Simulator  samlSimulator;
    SamlSystem system;

    public SamlSimulatorConnector(SamlSystem samlSystem) {
        this.system = new SamlSystem(samlSystem);
        try {
			samlSimulator = new InterpretedSimulator(this.system);
		} catch (ValidationException e) {
			e.printStackTrace();
		}

        samlSimulator.setDecisionStrategy(new RandomDecisionStrategy());
        samlSimulator.getCurrentState()
                .setInteractionPoint(true);
    }

    public Decision simOneStep() throws SimulatorException {
        Decision decision = samlSimulator.getDecisionStrategy()
                .makeDecision(samlSimulator.getActiveUpdates());
        this.samlSimulator.next(decision);
        return decision;
    }

    public void simNStep(int numberSteps) throws SimulatorException {
        this.samlSimulator.next(numberSteps);
    }

    public SimulatorHistory getHistory() {
        return samlSimulator.getHistory();
    }

    public void reset() {
        try {
            if (!samlSimulator.getCurrentState()
                    .isInteractionPoint())
                samlSimulator.backToInteraction(true);
        } catch (SimulatorException e) {
            throw new RuntimeException(e);
        }
    }

    public SimulatorHistoryState getNextState() throws SimulatorException {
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
        } catch (SimulatorException e) {
            // found root node :)
        }
        return history.getCurrentState();
    }
}
