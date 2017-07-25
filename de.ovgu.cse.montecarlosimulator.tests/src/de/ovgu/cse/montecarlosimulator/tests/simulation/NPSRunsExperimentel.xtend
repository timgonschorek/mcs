package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import java.util.Arrays
import org.hamcrest.Matcher
import org.junit.Test

import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.number.OrderingComparison.*

public class NPSRunsExperimentel {
//	val paths = Arrays.asList(Arrays.asList(68,72, 84), Arrays.asList(65, 72, 84), Arrays.asList(68, 75, 81),
//		Arrays.asList(65, 75, 80), Arrays.asList(68,83, 76), Arrays.asList(65,83, 73), Arrays.asList(68,80, 72), Arrays.asList(76, 65,80))
//	val paths = Arrays.asList(Arrays.asList(44, 51, 72, 79, 71), Arrays.asList(44, 53, 72, 80, 68),
//		Arrays.asList(44, 51, 75, 81, 67), Arrays.asList(44, 54, 75, 82, 66), Arrays.asList(47, 51, 72, 65, 85),
//		Arrays.asList(47, 54, 72, 79, 71), Arrays.asList(47, 51, 75, 80, 68), Arrays.asList(47, 54, 75, 81, 67),
//		
//		Arrays.asList(44, 51, 79, 72, 71), Arrays.asList(44, 54, 79, 73, 68),
//		Arrays.asList(44, 51, 82, 74, 67), Arrays.asList(44, 54, 82, 75, 66), Arrays.asList(47, 51, 79, 78, 85),
//		Arrays.asList(47, 54, 79, 72, 71), Arrays.asList(47, 51, 82, 73, 68), Arrays.asList(47, 54, 82, 74, 67),
//		
//		Arrays.asList(65,72,79,44,57), Arrays.asList(65,75,45,53,81), Arrays.asList(68,72,85,54,50),
//		Arrays.asList(68,75,80,45,53), 
//		
//		Arrays.asList(68,79,46,53,73), Arrays.asList(68,82,50,51,75),
//		Arrays.asList(65,79,47,54,72), Arrays.asList(65,82,44,52,74)
//		
//		)
//			val paths = Arrays.asList(Arrays.asList(44, 51, 72, 79, 80,81,82,85, 71,68,67,66,65,0), Arrays.asList(44, 53, 72,  80,81,82,85, 71,68,67,66,65,0),
//		Arrays.asList(44, 51, 75,  80,81,82,85, 71,68,67,66,6,05), Arrays.asList(44, 54, 75, 80,81,82,85, 71,68,67,66,65,0), Arrays.asList(47, 51, 72,  80,81,82,85, 71,68,67,66,65,0),
//		Arrays.asList(47, 54, 72,  80,81,82,85, 71,68,67,66,65,0), Arrays.asList(47, 51, 75,  80,81,82,85, 71,68,67,66,65,0), Arrays.asList(47, 54, 75,  80,81,82,85, 71,68,67,66,65,0),
//		
//		Arrays.asList(44, 51, 79, 72,73,74,75,78, 65,66,67,68,71,0), Arrays.asList(44, 54, 79, 72,73,74,75,78, 65,66,67,68,71,0),
//		Arrays.asList(44, 51, 82, 72,73,74,75,78, 65,66,67,68,71,0), Arrays.asList(44, 54, 82, 72,73,74,75,78, 65,66,67,68,71,0), Arrays.asList(47, 51, 79, 72,73,74,75,78, 65,66,67,68,71,0),
//		Arrays.asList(47, 54, 79, 72,73,74,75,78, 65,66,67,68,71,0), Arrays.asList(47, 51, 82, 72,73,74,75,78, 65,66,67,68,71,0), Arrays.asList(47, 54, 82, 72,73,74,75,78, 65,66,67,68,71,0),
//		
//		Arrays.asList(65,72,79,80,81,82,85,44,45,46,47,50,51,52,53,54,57), Arrays.asList(65,75,79,80,81,82,85,44,45,46,47,50,51,52,53,54,57), Arrays.asList(68,72,79,80,81,82,85,44,45,46,47,50,51,52,53,54,57),
//		Arrays.asList(68,79,80,81,82,85,44,45,46,47,50,51,52,53,54,57), 
//		
//		Arrays.asList(68,79,44,45,46,47,50,51,52,53,54,57,72,73,74,75,78), Arrays.asList(68,82,44,45,46,47,50,51,52,53,54,57,72,73,74,75,78),
//		Arrays.asList(65,79,44,45,46,47,50,51,52,53,54,57,72,73,74,75,78), Arrays.asList(65,82,44,45,46,47,50,51,52,53,54,57,72,73,74,75,78)
//		
//		)
//	val paths = Arrays.asList(
//		Arrays.asList(44, 51, 72),
//		Arrays.asList(44, 54, 72),
//		Arrays.asList(44, 51, 75),
//		Arrays.asList(44, 54, 75),
//		Arrays.asList(47, 51, 72),
//		Arrays.asList(47, 54, 72),
//		Arrays.asList(47, 51, 75),
//		Arrays.asList(47, 54, 75),
//		Arrays.asList(44, 51, 79),
//		Arrays.asList(44, 54, 79),
//		Arrays.asList(44, 51, 81),
//		Arrays.asList(44, 54, 81),
//		Arrays.asList(47, 51, 79),
//		Arrays.asList(47, 54, 79),
//		Arrays.asList(47, 51, 81),
//		Arrays.asList(47, 54, 81),
//		Arrays.asList(65, 72, 0),
//		Arrays.asList(65, 75, 0),
//		Arrays.asList(68, 72, 0),
//		Arrays.asList(68, 75, 0),
//		Arrays.asList(68, 79, 0),
//		Arrays.asList(68, 82, 0),
//		Arrays.asList(65, 79, 0),
//		Arrays.asList(65, 82, 0),
//		Arrays.asList(65, 72, 0),
//		Arrays.asList(65, 75, 0),
//		Arrays.asList(68, 72, 0),
//		Arrays.asList(68, 75, 0),
//		Arrays.asList(68, 79, 0),
//		Arrays.asList(68, 82, 0),
//		Arrays.asList(65, 79, 0),
//		Arrays.asList(65, 82, 0)
//	)
//		val paths = Arrays.asList(
//		Arrays.asList(44, 51, 72, 66, 80),
//		Arrays.asList(44, 54, 72, 69, 83),
//		Arrays.asList(44, 51, 75, 66, 80),
//		Arrays.asList(44, 54, 75, 69, 83),
//		Arrays.asList(47, 51, 72, 66, 80),
//		Arrays.asList(47, 54, 72, 69, 83),
//		Arrays.asList(47, 51, 75, 66, 80),
//		Arrays.asList(47, 54, 75, 69, 83),
//		Arrays.asList(44, 51, 79, 66, 73),
//		Arrays.asList(44, 54, 79, 66, 76),
//		Arrays.asList(44, 51, 81, 69, 73),
//		Arrays.asList(44, 54, 81, 66, 76),
//		Arrays.asList(47, 51, 79, 69, 73),
//		Arrays.asList(47, 54, 79, 66, 76),
//		Arrays.asList(47, 51, 81, 69, 73),
//		Arrays.asList(47, 54, 81, 66, 76),
//		Arrays.asList(65, 72, 0),
//		Arrays.asList(65, 75, 0),
//		Arrays.asList(68, 72, 0),
//		Arrays.asList(68, 75, 0),
//		Arrays.asList(68, 79, 0),
//		Arrays.asList(68, 82, 0),
//		Arrays.asList(65, 79, 0),
//		Arrays.asList(65, 82, 0)
//	)
//	val paths = Arrays.asList(
//		Arrays.asList(44, 51, 72, 66, 80),
//		Arrays.asList(44, 54, 72, 69, 83),
//		Arrays.asList(44, 51, 75, 66, 80),
//		Arrays.asList(44, 54, 75, 69, 83),
//		Arrays.asList(47, 51, 72, 66, 80),
//		Arrays.asList(47, 54, 72, 69, 83),
//		Arrays.asList(47, 51, 75, 66, 80),
//		Arrays.asList(47, 54, 75, 69, 83),
//		Arrays.asList(44, 51, 79, 66, 73),
//		Arrays.asList(44, 54, 79, 66, 76),
//		Arrays.asList(44, 51, 81, 69, 73),
//		Arrays.asList(44, 54, 81, 66, 76),
//		Arrays.asList(47, 51, 79, 69, 73),
//		Arrays.asList(47, 54, 79, 66, 76),
//		Arrays.asList(47, 51, 81, 69, 73),
//		Arrays.asList(47, 54, 81, 66, 76),
//		Arrays.asList(65, 72, 45, 52, 80),
//		Arrays.asList(65, 75, 48, 55, 83),
//		Arrays.asList(68, 72, 45, 52, 80),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 79, 45, 52, 73),
//		Arrays.asList(68, 82, 48, 55, 76),
//		Arrays.asList(65, 79, 45, 52, 73),
//		Arrays.asList(65, 82, 48, 55, 76),
//		Arrays.asList(65, 72, 45, 52, 80),
//		Arrays.asList(65, 75, 48, 55, 83),
//		Arrays.asList(68, 72, 45, 52, 80),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 79, 45, 52, 73),
//		Arrays.asList(68, 82, 48, 55, 76),
//		Arrays.asList(65, 79, 45, 52, 73),
//		Arrays.asList(65, 82, 48, 55, 76)
//	)
//
//	val paths = Arrays.asList(
//		Arrays.asList(47, 54, 72, 69, 83),
//		Arrays.asList(47, 54, 75, 69, 83),
//		Arrays.asList(47, 54, 79, 69, 76),
//		Arrays.asList(47, 54, 82, 69, 76),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 75, 48, 55, 83),
//		Arrays.asList(68, 75, 48, 55, 83),
//				Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//				Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//				Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//				Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//				Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//				Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//				Arrays.asList(68, 82, 47, 55, 76),
//				
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76),
//		Arrays.asList(68, 82, 47, 55, 76)
//	)
//	
//		val paths = Arrays.asList(
//		Arrays.asList(47, 54, 72, 69),
//		Arrays.asList(47, 54, 75, 69),
//		Arrays.asList(47, 54, 79, 69),
//		Arrays.asList(47, 54, 0, 69),
//		Arrays.asList(68, 75, 0, 48),»
//		Arrays.asList(68, 82, 0, 48)
//	)
	val paths = Arrays.asList(
		Arrays.asList(0, 88, 38, 73, 29, 65, 8, 80, 20, 45, 52, 4, 60, 34, 43, 0, 88, 35, 76, 28, 68, 6, 82, 15, 48, 55,
			2, 60, 32, 39, 0, 88, 37, 76, 28, 68, 6, 85, 15, 48, 55, 2, 60, 31, 40, 0, 88, 37, 76, 28, 68, 6, 85, 15,
			48, 55, 2, 60, 31, 40, 0, 88, 37, 76, 28, 68, 6, 85, 15, 48, 55, 2, 60, 31, 40, 0),
		Arrays.asList(0, 88, 38, 73, 29, 65, 8, 80, 20, 45, 52, 4, 60, 34, 43, 0, 88, 35, 76, 28, 68, 6, 83, 15, 48, 55,
			2, 60, 32, 39, 0, 88, 36, 75, 28, 68, 6, 83, 15, 48, 55, 2, 60, 31, 40, 0, 88, 36, 78, 28, 68, 6, 83, 15,
			48, 55, 2, 60, 33, 40, 0, 88, 36, 78, 28, 68, 6, 83, 15, 48, 55, 2, 60, 33, 40, 0),
		Arrays.asList(80, 60, 52, 43, 29, 88, 4, 20, 44, 73, 34, 66, 0, 38, 8, 83, 60, 54, 39, 24, 88, 3, 15, 50, 76,
			32, 69, 0, 35, 6, 83, 60, 57, 39, 24, 88, 3, 17, 50, 76, 32, 69, 0, 35, 7, 83, 60, 57, 39, 24, 88, 3, 18,
			50, 76, 32, 69, 0, 35, 7, 82, 60, 57, 39, 23, 88, 3, 18, 50, 76, 32, 69, 0, 35, 7, 85, 60, 57, 40, 22, 88,
			3, 18, 50, 76, 31, 69, 0, 37, 7, 85, 60, 57, 40, 22, 88, 3, 18, 50, 76, 31, 69, 0, 37, 7, 85, 60, 57, 40,
			22, 88, 3, 18, 50, 76, 31, 69, 0, 37, 7, 0),
		Arrays.asList(80, 60, 52, 43, 29, 88, 4, 20, 44, 73, 34, 66, 0, 38, 8, 83, 60, 54, 39, 24, 88, 3, 15, 50, 76,
			32, 69, 0, 35, 6, 83, 60, 57, 39, 24, 88, 3, 17, 50, 76, 32, 69, 0, 35, 7, 83, 60, 57, 39, 24, 88, 3, 18,
			50, 76, 32, 69, 0, 35, 7, 83, 60, 57, 39, 23, 88, 3, 18, 50, 76, 32, 69, 0, 35, 7, 83, 60, 57, 40, 22, 88,
			3, 18, 50, 75, 31, 69, 0, 36, 7, 83, 60, 57, 40, 22, 88, 3, 18, 50, 78, 33, 69, 0, 36, 7, 83, 60, 57, 40,
			22, 88, 3, 18, 50, 78, 33, 69, 0, 36, 7, 0)
	)

	@Test
	public def testResultsSize() {

		val ffbPath = "testresources/nps.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(10000).setPathLogging(false).
			setMaxHazardPathAmount(2).setPathLength(10).setIntegerHazardPaths(paths).build();
		val result = mcs.run();

		println(result.get)
		assertThat(result.get().paths, not(is(0)))
		assertThat(result.get.expectationValue.expectation.doubleValue, between(0.0000005, 0.0000035))
	}

	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min), lessThan(max))
	}
}
