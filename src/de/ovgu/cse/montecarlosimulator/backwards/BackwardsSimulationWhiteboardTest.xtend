package de.ovgu.cse.montecarlosimulator.backwards

import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper
import de.ovgu.cse.vecs.saml.saml.StateMachine
import de.uni_freiburg.informatik.ultimate.logic.Script.LBool
import de.uni_freiburg.informatik.ultimate.logic.Term
import org.junit.Before
import org.junit.Test

import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.core.Is.is
import static org.hamcrest.core.IsNot.not
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult
import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.vecs.saml.SamlSystem
import java.util.List
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils
import de.ovgu.cse.montecarlosimulator.OptimizerConnector
import de.ovgu.cse.montecarlosimulator.simulator.Sampler
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import java.math.BigDecimal

class BackwardsSimulationWhiteboardTest {
	IParseHelper parser;
	StateMachine ast;
	SMTFormulaCreator creator;
	BackwardsSimulator simulator;
	SamlSystem system;

	@Before
	public def void setUp() {
		parser = SamlParseHelper.standaloneInstance
		system = parser.parseURI("src/testfiles/whiteboard_original.saml")
		system = SimulatorUtils.prepareSamlSystem(system);
		ast = system.ast
		creator = new SMTFormulaCreator();
		simulator = new BackwardsSimulator(ast)
	}

	@Test
	public def testParseSpec() {
		val t = parseSpec()
		creator.s.assertTerm(t)
		val res = creator.s.checkSat
		val m = creator.s.model
		assertThat(m.evaluate(creator.s.term("whiteboardExample.wbExState.current")).toString, is("6.0"))
		assertThat(res, is(LBool.SAT))
		assertThat(t.toString, is("(not (not (= whiteboardExample.wbExState.current 6.0)))"))
	}

	protected def Term parseSpec() {
		creator.createTerm(ast.spec.get(0).content)
	}

	@Test
	public def testParseDeclaration() {
		val t = parseDeclaration()
		creator.s.assertTerm(t)
		val res = creator.s.checkSat
		val m = creator.s.model
		assertThat(m.evaluate(creator.s.term("whiteboardExample.wbExState.current")).toString, is("0.0"))
		assertThat(res, is(LBool.SAT))
		assertThat(t.toString,
			is(
				"(and (and (>= whiteboardExample.wbExState.current 0.0) (<= whiteboardExample.wbExState.current 6.0)) (and (>= whiteboardExample.wbExState.next 0.0) (<= whiteboardExample.wbExState.next 6.0)))"))
	}

	protected def Term parseDeclaration() {
		creator.createTerm(ast.content.component.get(0).content.declaration.get(0))
	}

	@Test
	public def testParseSpecAndDeclaration() {
		val spec = parseSpec()
		val declaration = parseDeclaration
		creator.s.assertTerm(spec)
		creator.s.assertTerm(declaration)
		val res = creator.s.checkSat
		val m = creator.s.model
		assertThat(m.evaluate(creator.s.term("whiteboardExample.wbExState.current")).toString, is("6.0"))
		assertThat(res, is(LBool.SAT))
	}

	@Test
	public def testParseUpdate() {
		val update = parseUpdate(0)
		creator.s.assertTerm(update)
		print(update.toString)
		val res = creator.s.checkSat
		val m = creator.s.model

		assertThat(m.evaluate(creator.s.term("whiteboardExample.wbExState.next")).toString, is("0.0"))
		assertThat(res, is(LBool.SAT))
		assertThat(update.toString,
			is(
				"(and (= whiteboardExample.wbExState.next 0.0) (and true (or (or false (or false (and true (or false (or false (= whiteboardExample.wbExState.current 1.0)))))) (or false (and true (or false (or false (= whiteboardExample.wbExState.current 3.0))))))))"))
	}

	protected def Term parseUpdate(int i) {
		creator.createTerm(ast.content.component.get(0).content.update.get(i))
	}

	@Test
	public def testParseUpdateDeclAndSpec() {
		val update = parseUpdate(0)
		val spec = parseSpec
		val declaration = parseDeclaration
		creator.s.assertTerm(update)
		creator.s.assertTerm(spec)
		creator.s.assertTerm(declaration)

		val res = creator.s.checkSat
		assertThat(res, is(LBool.UNSAT))
	}

	@Test
	public def testParseUpdateRule6DeclAndSpec() {
		val update = parseUpdate(5)
		val spec = parseSpec
		val declaration = parseDeclaration
		creator.s.assertTerm(update)
		creator.s.assertTerm(spec)
		creator.s.assertTerm(declaration)

		val res = creator.s.checkSat
		assertThat(res, is(LBool.SAT))
	}

	@Test
	public def testCollectingApplicableUpdates() {
		val spec = parseSpec
		val declaration = parseDeclaration

		creator.s.assertTerm(spec)
		creator.s.assertTerm(declaration)

		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)

		val applicableRules = analyzer.collectApplicableUpdateRules(ast)

		assertThat(applicableRules.size, is(2))
	}

	@Test
	public def testCollectingApplicableProbAssignments() {
		val spec = parseSpec
		val declaration = parseDeclaration

		creator.s.assertTerm(spec)
		creator.s.assertTerm(declaration)

		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)

		val applicableRules = analyzer.collectApplicableProbabilisticAssignment(ast)

		assertThat(applicableRules.size, is(2))
	}

	@Test
	public def testCollectingApplicableUpdates1Step() {
		val probAssigns = simulator.doSteps(1)
		assertThat(probAssigns.size, is(2))
	}

	@Test
	public def testCollectingApplicableUpdates2Steps() {
		val probAssigns = simulator.doSteps(2)
		assertThat(probAssigns.size, is(3))
	}

	@Test
	public def testCollectingApplicableUpdates3Steps() {
		val probAssigns = simulator.doSteps(3)
		assertThat(probAssigns.size, is(5))
	}

	@Test
	public def testCollectingApplicableUpdates4Steps() {
		val probAssigns = simulator.doSteps(4)
		assertThat(probAssigns.size, is(7))
	}

	@Test
	public def testCollectingApplicableUpdates5Steps() {
		val probAssigns = simulator.doSteps(5)
		assertThat(probAssigns.size, is(10))
	}

	@Test
	def testBackwardSimulation() throws Exception {
		val probAssigns = simulator.doSteps(10)

		val OptimizerConnector connector = OptimizerConnector.create(system).withProbAssignments(probAssigns)
		val OptimizationResult oresult = connector.startOptimizer();
		MontecarloSimulation.reviseAST(oresult);
		val Sampler s = new Sampler(system, 1000, 100, ast.spec, new BigDecimal("0.99"), false);

		val List<SimulationResult> result = s.getResults();

		System.out.println(result.get(0));
		assertThat(result.get(0).getExpectationValue().expectation.toString, not(is("0")));
	}

}
