package de.ovgu.cse.montecarlosimulator.tests.backwards;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsNot.not;
import static org.hamcrest.MatcherAssert.assertThat;

import org.junit.Before;
import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation;
import de.ovgu.cse.montecarlosimulator.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.backwards.BackwardsSimulator;
import de.ovgu.cse.montecarlosimulator.backwards.BackwardsSlicer;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.simulator.Sampler;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.StateMachine;

public class BackwardsSlicingWhiteboardNew {
	IParseHelper parser;
	StateMachine ast;
	SMTFormulaCreator creator;
	BackwardsSlicer slicer;
	BackwardsSimulator simulator;
	SamlSystem system;

	@Before
	public void setUp() throws IOException {
		parser = SamlParseHelper.getStandaloneInstance();
		system = parser.parseURI("testresources/whiteboard_original.saml");
		system = SimulatorUtils.prepareSamlSystem(system);
		ast = system.getAst();
		creator = new SMTFormulaCreator();
		slicer = new BackwardsSlicer(ast);
		simulator = new BackwardsSimulator(ast);
	}

	@Test
	public void testBackwardSlicing() throws Exception {
		Set<ProbabilisticAssignment> probAssigns = slicer.doSteps(10);
		List<List<ProbabilisticAssignment>> hazards = new ArrayList<>(1);
		hazards.add(probAssigns.stream().collect(Collectors.toList()));

		OptimizerConnector connector = OptimizerConnector.create(system).withProbAssignments(hazards);
		OptimizationResult oresult = connector.startOptimizer();
		MontecarloSimulation.reviseAST(oresult);
		Sampler s = new Sampler(system, 1000, 100, ast.getSpec(), new BigDecimal("0.99"), false);

		List<SimulationResult> result = s.getResults(4);

		System.out.println(result.get(0));
		assertThat(result.get(0).getExpectationValue().getExpectation().toString(), not(is("0")));
	}

}
