package de.ovgu.cse.montecarlosimulator.scheduler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.math3.util.Pair;

public interface INdetChoice extends Cloneable{
	
	public void makeChoice();
	public List<Integer> getChosen();
	public String toString();
	public INdetChoice determinise();
	public LinkedList<Pair<BigDecimal, ArrayList<Integer>>> getWholeChoice();
}
