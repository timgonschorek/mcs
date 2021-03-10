package de.ovgu.cse.montecarlosimulator.scheduler;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.Random;

import org.apache.commons.math3.util.Pair;

public class NdetChoiceProblImpl implements INdetChoice{

LinkedList <Pair<BigDecimal, ArrayList<Integer>>> stateChoices;

 private Random num = new Random();
 
	public NdetChoiceProblImpl(LinkedList<Pair<BigDecimal, ArrayList<Integer>>> _stateChoices) {
		this.stateChoices = _stateChoices;
	};
	
	public NdetChoiceProblImpl() {
		this.stateChoices = null;
	}

	BigDecimal currentValue = new BigDecimal(-1);
	
	
	//Selection only once
	//ID IS FOR COMPONENT
	@Override
	public int getForId(int id) {
		//LinkedHashMap<BigDecimal, Integer> choice = stateChoices.get(id);
		
		BigDecimal accumulator = BigDecimal.ZERO;
		
		//TODO: selection of choice 
//		System.out.println("getting choice for id of " + id);
		
//		System.out.println("current random value is " + currentValue.toString());
		for (Pair<BigDecimal, ArrayList<Integer>> entry : stateChoices) {
//			System.out.println("accumulator is " + accumulator.toString());
			if (currentValue.compareTo(accumulator) > 0 && currentValue.compareTo(accumulator.add(entry.getFirst())) <= 0) {
//				System.out.println("hit");
				return entry.getSecond().get(id);
			} else {
				accumulator = accumulator.add(entry.getFirst());
			}
		}
		
		return 0;
	}



	@Override
	public void makeChoice() {
		//should choice be only made once or every time the state is reached?
		if (currentValue.equals(new BigDecimal(-1))) {
			currentValue = new BigDecimal(num.nextDouble());
		}
		
	}
	
	@Override
	public String toString() {
		return stateChoices.toString();
	}
}
