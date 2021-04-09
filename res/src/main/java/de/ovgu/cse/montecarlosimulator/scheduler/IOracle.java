package de.ovgu.cse.montecarlosimulator.scheduler;

import java.util.List;

public interface IOracle {

	public void addCurrentState(String state);
	public INdetChoice getChoiceForState(String state);
	public String toString();
	public IOracle updateOracle(List<String> paths, boolean allHazard);
}
