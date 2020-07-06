package de.ovgu.cse.montecarlosimulator.scheduler;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

public class NdetChoiceProblImpl implements INdetChoice{

LinkedHashMap <BigDecimal, ArrayList<Integer>> stateChoices;
	
	public NdetChoiceProblImpl(LinkedHashMap<BigDecimal, ArrayList<Integer>> _stateChoices) {
		this.stateChoices = _stateChoices;
	};
	
	BigDecimal currentValue = BigDecimal.ZERO;
	
	
	//Selection only once
	//ID IS FOR COMPONENT
	@Override
	public int getForId(int id) {
		//LinkedHashMap<BigDecimal, Integer> choice = stateChoices.get(id);
		
		BigDecimal accumulator = BigDecimal.ZERO;
		
		//TODO: selection of choice 
		for (Entry<BigDecimal, ArrayList<Integer>> entry : stateChoices.entrySet()) {
			if (currentValue.compareTo(accumulator) > 0 && currentValue.compareTo(accumulator.add(entry.getKey())) <= 0) {
				return entry.getValue().get(id);
			} else {
				accumulator = accumulator.add(entry.getKey());
			}
		}
		
		return 0;
	}



	@Override
	public void makeChoice() {
		currentValue = new BigDecimal(Math.random());
		
	}
}
