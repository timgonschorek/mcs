package de.ovgu.cse.montecarlosimulator.scheduler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.math3.util.Pair;
import org.eclipse.xtext.util.Triple;

public class example_ba_scheduler_optimal_determinised implements IOracle {
	
	
	private HashMap<String, INdetChoice> stateChoiceMap = new HashMap<String, INdetChoice>(5);
	
	public example_ba_scheduler_optimal_determinised() {
		ArrayList<Pair<BigDecimal, ArrayList<Integer>>> zerozero = new ArrayList<>();
		ArrayList<Integer> zerozeroList = new ArrayList<Integer>();
		//00 -> 10
		zerozeroList.add(0);
		zerozero.add(new Pair<>(BigDecimal.ZERO, zerozeroList));
		zerozeroList = new ArrayList<Integer>();
		//00 -> 20
		zerozeroList.add(1);
		zerozero.add(new Pair<>(BigDecimal.ONE, zerozeroList));
		ArrayList<Pair<BigDecimal, ArrayList<Integer>>> onezero = new ArrayList<>();
		ArrayList<Integer> onezeroList = new ArrayList<Integer>();
		//10 -> 11
		onezeroList.add(2);
		onezero.add(new Pair<>(BigDecimal.ZERO, onezeroList));
		onezeroList = new ArrayList<Integer>();
		//10 -> 21
		onezeroList.add(3);;
		onezero.add(new Pair<>(BigDecimal.ONE, onezeroList));
		ArrayList<Pair<BigDecimal, ArrayList<Integer>>> oneone = new ArrayList<>();
		ArrayList<Integer> oneoneList = new ArrayList<Integer>();
		//11 -> 11
		oneoneList.add(2);
		oneoneList.add(4);
		oneone.add(new Pair<>(BigDecimal.ZERO, oneoneList));
		//11 -> 12
		oneoneList = new ArrayList<Integer>();
		oneoneList.add(2);
		oneoneList.add(5);
		oneone.add(new Pair<>(BigDecimal.ZERO, oneoneList));
		//11 -> 22
		oneoneList = new ArrayList<Integer>();
		oneoneList.add(3);
		oneoneList.add(5);
		oneone.add(new Pair<>(BigDecimal.ZERO, oneoneList));
		//11 -> 21
		oneoneList = new ArrayList<>();
		oneoneList.add(3);
		oneoneList.add(4);
		oneone.add(new Pair<>(BigDecimal.ONE, oneoneList));
		ArrayList<Pair<BigDecimal, ArrayList<Integer>>> onetwo = new ArrayList<>();
		ArrayList<Integer> onetwoList = new ArrayList<>();
		//12 -> 11/12
		onetwoList.add(2);
		onetwo.add(new Pair<>(BigDecimal.ZERO, onetwoList));
		//12 -> 21/22
		onetwoList = new ArrayList<>();
		onetwoList.add(3);
		onetwo.add(new Pair<>(BigDecimal.ONE, onetwoList));
		
		//LinkedHashMap<BigDecimal, ArrayList<Integer>>  twoone;
		stateChoiceMap.put("0;0", new NdetChoiceProblImpl(zerozero));
		stateChoiceMap.put("1;0", new NdetChoiceProblImpl(onezero));
		stateChoiceMap.put("1;1", new NdetChoiceProblImpl(oneone));
		stateChoiceMap.put("1;2", new NdetChoiceProblImpl(onetwo));
	}

	@Override
	public void addCurrentState(String state) {
		// TODO Auto-generated method stub

	}

	@Override
	public INdetChoice getChoiceForState(String state) {
		// TODO Auto-generated method stub
		INdetChoice choice = this.stateChoiceMap.get(state);
		if (choice == null) {
			return new NdetChoiceProblImpl();
		} else { 
			return choice;
		}
	}
	
	@Override
	public String toString() {
		String ret = "";
		
		for (Entry<String, INdetChoice> stateChoice : stateChoiceMap.entrySet()) {
			ret += stateChoice.toString() + "\n";
		}
		return ret;
	}

	@Override
	public IOracle updateOracle(
			List<String> paths, boolean allHazard) {
		// TODO Auto-generated method stub
		return null;
	}


}
