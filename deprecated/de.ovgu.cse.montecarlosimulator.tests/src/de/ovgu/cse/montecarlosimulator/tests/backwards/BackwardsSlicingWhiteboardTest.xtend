package de.ovgu.cse.montecarlosimulator.tests.backwards

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.OptimizerConnector
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult
import de.ovgu.cse.montecarlosimulator.simulator.Sampler
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult
import de.ovgu.cse.vecs.saml.SamlSystem
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.StateMachine
import java.math.BigDecimal
import java.util.List
import org.junit.Before
import org.junit.Test

import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.core.Is.is
import static org.hamcrest.core.IsNot.not
import org.junit.Ignore
import java.util.ArrayList
import java.util.stream.Collectors
import de.ovgu.cse.montecarlosimulator.backwards.BackwardsSlicer
import de.ovgu.cse.montecarlosimulator.backwards.BackwardsSimulator
import java.util.Arrays

class BackwardsSlicingWhiteboardTest {
	IParseHelper parser;
	StateMachine ast;
	SMTFormulaCreator creator;
	BackwardsSlicer slicer;
	BackwardsSimulator simulator;
	SamlSystem system;

	@Before
	public def void setUp() {
		parser = SamlParseHelper.standaloneInstance
		system = parser.parseURI("testresources/nps.saml")
		system = SimulatorUtils.prepareSamlSystem(system);
		ast = system.ast
		creator = new SMTFormulaCreator();
		slicer = new BackwardsSlicer(ast)
		simulator = new BackwardsSimulator(ast)
	}

	@Test
	@Ignore
	def testGivenIndeces() throws Exception {

		val probAssigns = Arrays.asList(12, 10, 9, 2, 0) // slicer.doSteps(8)
		val hazards = new ArrayList(1)
		hazards.add(probAssigns)

		val OptimizerConnector connector = OptimizerConnector.create(system).withParsedPT(hazards)
		val OptimizationResult oresult = connector.startOptimizer();
		MontecarloSimulation.reviseAST(oresult);
		val Sampler s = new Sampler(system, 1000, 100, ast.spec, new BigDecimal("0.99"), false);

		val List<SimulationResult> result = s.getResults();

		System.out.println(result.get(0));
		assertThat(result.get(0).getExpectationValue().expectation.toString, not(is("0")));
	}

	@Test
	def testBackwardSlicing() throws Exception {

		val probAssigns = slicer.doSteps1(3)

		val OptimizerConnector connector = OptimizerConnector.create(system).withProbAssignments(probAssigns)
		val OptimizationResult oresult = connector.startOptimizer();
		MontecarloSimulation.reviseAST(oresult);
		val Sampler s = new Sampler(system, 1000, 100, ast.spec, new BigDecimal("0.99"), false);

		val List<SimulationResult> result = s.getResults();

		System.out.println(result.get(0));
		assertThat(result.get(0).getExpectationValue().expectation.toString, not(is("0")));
	}

	@Test
	@Ignore
	def testBackwardSimulation() throws Exception {
		val probAssigns = simulator.doSteps(3)

		val OptimizerConnector connector = OptimizerConnector.create(system).withProbAssignments(probAssigns)
		val OptimizationResult oresult = connector.startOptimizer();
		MontecarloSimulation.reviseAST(oresult);
		val Sampler s = new Sampler(system, 1000, 100, ast.spec, new BigDecimal("0.99"), false);

		val List<SimulationResult> result = s.getResults();

		System.out.println(result.get(0));
		assertThat(result.get(0).getExpectationValue().expectation.toString, not(is("0")));
	}
}
