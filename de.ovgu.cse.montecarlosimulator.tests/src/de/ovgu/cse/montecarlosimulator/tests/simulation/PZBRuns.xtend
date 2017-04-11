package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation 
import java.io.File 
import java.math.BigDecimal 
import java.util.Arrays 
import org.junit.Test 
 
import static org.hamcrest.CoreMatchers.* 
import static org.hamcrest.MatcherAssert.assertThat 
import de.ovgu.cse.montecarlosimulator.util.MCConfigPathHelper 
 
class PZBRuns { 
  @Test 
  public def testResultsSize() { 
    val mcs = new MontecarloSimulation.Builder(MCConfigPathHelper.getPZBPath("config.xml") + "\\pzb.saml") 
      .setCounterexamples( 
        Arrays.asList(new File("src/testfiles/pzb.hazard"))).setSimulationLength(200).setPathLogging(false).setPathLength(100).build(); 
    val result = mcs.run(); 
 
    println(result.get(0)) 
    assertThat(result.get(0).expectationValue.expectation, not(is(BigDecimal.ZERO))) 
  }
 
} 