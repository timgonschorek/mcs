package de.ovgu.cse.montecarlosimulator;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;

public class ExperimentResults {
	final List<SimulationResult> results;
	final List<Long> runtimes;

	public static ExperimentResults create(List<SimulationResult> results, long... runtimes) {
		return new ExperimentResults(results, Arrays.stream(runtimes).boxed().collect(Collectors.toList()));
	}

	private ExperimentResults(List<SimulationResult> results, List<Long> runtimes) {
		this.results = results;
		this.runtimes = runtimes;
	}

	public String toCSVString() {
		return results.get(0).toCSVString() + "," + runtimes.stream().map(Object::toString).collect(Collectors.joining(", "));
	}
	
	public String toString() {
		return results.get(0).toCSVString() + "," + runtimes.stream().map(Object::toString).collect(Collectors.joining(", "));
	}

	public SimulationResult get() {
		return results.get(0);
	}
}
