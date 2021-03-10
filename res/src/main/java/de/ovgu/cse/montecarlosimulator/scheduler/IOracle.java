package de.ovgu.cse.montecarlosimulator.scheduler;

public interface IOracle {

	public void addCurrentState(String state);
	public INdetChoice getChoiceForState(String state);
}
