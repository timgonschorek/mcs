package de.ovgu.cse.montecarlosimulator.backwards

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.OptimizerConnector
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult
import de.ovgu.cse.montecarlosimulator.simulator.Sampler
import de.ovgu.cse.vecs.saml.SamlSystem
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.StateMachine
import org.junit.Before
import org.junit.Test

import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.core.Is.is
import java.math.BigDecimal

class BackwardsSimulationTest {
	IParseHelper parser;
	StateMachine ast;
	SMTFormulaCreator creator;
	BackwardsSimulator simulator;
	SamlSystem system;

	@Before
	public def void setUp() {
		parser = SamlParseHelper.standaloneInstance
		system = parser.parseURI("src/testfiles/whiteboard.saml")
		system = SimulatorUtils.prepareSamlSystem(system);
		ast = system.ast
		creator = new SMTFormulaCreator();
		simulator = new BackwardsSimulator(ast)
	}

	@Test
	public def testCollectingApplicableUpdates2Steps() {
		val probAssigns = simulator.doSteps(2)
		assertThat(probAssigns.size, is(3))
	}

	@Test
	def testBackwardSimulation() throws Exception {
		val probAssigns = simulator.doSteps(3)

		val OptimizerConnector connector = OptimizerConnector.create(system).withProbAssignments(probAssigns)
		val OptimizationResult oresult = connector.startOptimizer();
		MontecarloSimulation.reviseAST(oresult);
		val Sampler s = new Sampler(system, 1000, 100, ast.spec, new BigDecimal("0.99"), false);

		val result = s.getResults();

		System.out.println(result.get(0));
		assertThat(result.get(0).getExpectationValue(), is(0));
	}
}
