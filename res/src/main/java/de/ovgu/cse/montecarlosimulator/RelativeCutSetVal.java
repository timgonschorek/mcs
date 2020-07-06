package de.ovgu.cse.montecarlosimulator;

import java.util.List;

public class RelativeCutSetVal {
	/** \brief String representation of the cut set */
	private List<String> cutSet;

	/** \brief value counting the relative occurrence of this particular cut set in {@link RelativeCutSetVal#cutSet} */
	private double relativOcc;
	
	public RelativeCutSetVal(List<String> _cutSet, double _relativOcc) {
		this.cutSet = _cutSet;
		this.relativOcc = _relativOcc;
	}
	
	public List<String> getCutSets(){
		return this.cutSet;
	}
	
	public double getOccVal() {
		return this.relativOcc;
	}
}
