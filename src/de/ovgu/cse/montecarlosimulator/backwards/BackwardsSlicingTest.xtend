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
import static org.hamcrest.core.IsNot.not
import java.math.BigDecimal
import java.util.ArrayList
import java.util.stream.Collectors
import de.ovgu.cse.montecarlosimulator.optimizer.NewOptimizerConnector

class BackwardsSlicingTest {
	IParseHelper parser;
	StateMachine ast;
	SMTFormulaCreator creator;
	BackwardsSlicer slicer;
	SamlSystem system;

	@Before
	public def void setUp() {
		parser = SamlParseHelper.standaloneInstance
		system = parser.parseURI("src/testfiles/airbag.saml")
		system = SimulatorUtils.prepareSamlSystem(system);
		ast = system.ast
		creator = new SMTFormulaCreator();
		slicer = new BackwardsSlicer(ast)
	}

	@Test
	public def testCollectingApplicableUpdates2Steps() {
		val probAssigns = slicer.doSteps(3)
		assertThat(probAssigns.size, is(3))
	}

	@Test
	def testBackwardSimulation() throws Exception {
		val probAssigns = slicer.doSteps1(10)

		val NewOptimizerConnector connector = NewOptimizerConnector.create(system).withProbAssignments(probAssigns)
		val OptimizationResult oresult = connector.startOptimizer();
		MontecarloSimulation.reviseAST(oresult);
		val Sampler s = new Sampler(system, 400, 30, ast.spec, new BigDecimal("0.99"), false);

		val result = s.getResults();

		System.out.println(result.get(0));
		assertThat(result.get(0).getExpectationValue().expectation.doubleValue, not(is(0.0)));
	}
}
