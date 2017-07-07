package de.ovgu.cse.montecarlosimulator.tests.backwards

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.backwards.BackwardsAnalyzer2
import de.ovgu.cse.montecarlosimulator.backwards.BackwardsSlicer
import de.ovgu.cse.montecarlosimulator.optimizer.NewOptimizerConnector
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult
import de.ovgu.cse.montecarlosimulator.simulator.Sampler
import de.ovgu.cse.vecs.saml.SamlSystem
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.StateMachine
import java.math.BigDecimal
import java.math.RoundingMode
import org.junit.Before
import org.junit.Test

import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.core.Is.is
import static org.hamcrest.core.IsNot.not

class BackwardsSlicingTest {
	IParseHelper parser;
	StateMachine ast;
	SMTFormulaCreator creator;
	BackwardsSlicer slicer;
	SamlSystem system;
	BackwardsAnalyzer2 ana;

	@Before
	public def void setUp() {
		parser = SamlParseHelper.standaloneInstance
		system = parser.parseURI("testresources/testmodel.saml")
		system = SimulatorUtils.prepareSamlSystem(system);
		ast = system.ast
		creator = new SMTFormulaCreator();
		slicer = new BackwardsSlicer(ast)
		ana = new BackwardsAnalyzer2(ast)
	}

	@Test
	def testBackwardSimulation() throws Exception {
		val probAssigns = ana.doSteps1(10)

		val NewOptimizerConnector connector = NewOptimizerConnector.create(system).withProbAssignments(probAssigns)
		val OptimizationResult oresult = connector.startOptimizer();
		MontecarloSimulation.reviseAST(oresult);
		val Sampler s = new Sampler(system, 10_000, 30, ast.spec, new BigDecimal("0.99999"), false);

		val result = s.getResults();
		System.out.println(result.get(0).expectationValue.expectation.divide(new BigDecimal("0.00000201999"), 15, RoundingMode.HALF_UP));
		
		System.out.println(result.get(0));
		assertThat(result.get(0).getExpectationValue().expectation.doubleValue, not(is(0.0)));
	}
}
