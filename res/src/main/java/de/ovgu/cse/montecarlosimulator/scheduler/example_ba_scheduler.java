package de.ovgu.cse.montecarlosimulator.scheduler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class example_ba_scheduler implements IOracle {
	
	//String mit Semicolon für Zustände
	
	private HashMap<String, INdetChoice> stateChoiceMap = new HashMap<String, INdetChoice>(5);
	
	public example_ba_scheduler() {
		LinkedHashMap<BigDecimal, ArrayList<Integer>> zerozero = new LinkedHashMap<>();
		ArrayList zerozeroList = new ArrayList();
		zerozeroList.add(0);
		zerozeroList.add(-1);
		zerozero.put(new BigDecimal(0.334), zerozeroList);
		zerozeroList = new ArrayList();
		zerozeroList.add(1);
		zerozeroList.add(-1);
		zerozero.put(new BigDecimal(0.666), zerozeroList);
		LinkedHashMap<BigDecimal, ArrayList<Integer>>  onezero = new LinkedHashMap<>();
		ArrayList onezeroList = new ArrayList();
		onezeroList.add(0);
		onezeroList.add(-1);
		onezero.put(new BigDecimal(0.25), onezeroList);
		onezeroList = new ArrayList();
		onezeroList.add(1);
		onezeroList.add(-1);
		onezero.put(new BigDecimal(0.75), onezeroList);
		LinkedHashMap<BigDecimal, ArrayList<Integer>>  oneone = new LinkedHashMap<>();
		ArrayList<Integer> oneoneList = new ArrayList<Integer>();
		//11 -> 11
		oneoneList.add(0);
		oneoneList.add(0);
		oneone.put(new BigDecimal(0.25), oneoneList);
		//11 -> 12
		oneoneList = new ArrayList<Integer>();
		oneoneList.add(0);
		oneoneList.add(1);
		oneone.put(new BigDecimal(0.25), oneoneList);
		//11 -> 22
		oneoneList = new ArrayList<Integer>();
		oneoneList.add(1);
		oneoneList.add(1);
		oneone.put(new BigDecimal(0.25), oneoneList);
		//11 -> 21
		oneoneList = new ArrayList<>();
		oneoneList.add(1);
		oneoneList.add(0);
		oneone.put(new BigDecimal(0.25), oneoneList);
		LinkedHashMap<BigDecimal, ArrayList<Integer>>  onetwo = new LinkedHashMap<>();
		ArrayList<Integer> onetwoList = new ArrayList<>();
		//12 -> 11/12
		onetwoList.add(0);
		onetwoList.add(-1);
		onetwo.put(new BigDecimal(0.5), onetwoList);
		//12 -> 21/22
		onetwoList = new ArrayList<>();
		onetwoList.add(1);
		onetwoList.add(-1);
		onetwo.put(new BigDecimal(0.5), onetwoList);
		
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
		return choice;
	}

}
