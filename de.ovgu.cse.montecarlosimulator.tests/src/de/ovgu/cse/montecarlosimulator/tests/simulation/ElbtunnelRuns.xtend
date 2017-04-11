package de.ovgu.cse.montecarlosimulator.tests.simulation

import org.junit.Test 
import static extension org.hamcrest.CoreMatchers.* 
import static org.hamcrest.MatcherAssert.assertThat 
import de.ovgu.cse.montecarlosimulator.MontecarloSimulation 
import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper 
 
class ElbtunnelRuns { 
  @Test 
  public def testResultsSize() { 
    val elbtunnelPath = ConfigPathHelper.getElbtunnelPath("config.xml"); 
    val mcs = new MontecarloSimulation.Builder(elbtunnelPath) 
      .setSimulationLength(1000).setPathLogging(false).setPathLength(50).build(); 
    val result = mcs.run(); 
 
    println(result.get(0)) 
    assertThat(result.get(0).paths, not(is(0))) 
  } 
}
