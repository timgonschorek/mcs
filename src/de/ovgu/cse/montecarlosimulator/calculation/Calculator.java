package de.ovgu.cse.montecarlosimulator.calculation;

import de.ovgu.cse.montecarlosimulator.model.Path;

public class Calculator implements Runnable {
	int simulationRuns; //TODO check length
	double expectionsValue;
	final double confidenceIntValLength;
	
	public Calculator(double confidenceIntValLength) {
		this.confidenceIntValLength = confidenceIntValLength;
		expectionsValue = 0.0;
		simulationRuns = 0;
	}
	
	/**
	 * TODO find function to calculate conf interval, create datastructure
	 * @return
	 */
	public ConfidenceInterval calculateConfidenceInterval() {
		return null;
	}
	
	/**
	 * TODO calculate expections value
	 * @return
	 */
	private double calculateExpectationsValue() {
		return 0.0;
	}
	
	public double getExpectionValue() {
		return expectionsValue;
	}
	
	public int getSimulationRuns() {
		return simulationRuns;
	}

	@Override
	public void run() {
		// TODO Auto-generated method stub
	}

	/**
	 * calculate new expections after each simulation run
	 * @param path
	 */
	public void calculatePath(Path path) {
		// TODO Auto-generated method stub
		
	}
}
