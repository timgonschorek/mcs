package de.ovgu.cse.montecarlosimulator.scheduler;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.commons.math3.util.Pair;


public class NdetChoiceProblImpl implements INdetChoice{

ArrayList <Pair<BigDecimal, ArrayList<Integer>>> stateChoices;

 private Random num = new Random();
 
	public NdetChoiceProblImpl(List<Pair<BigDecimal, ArrayList<Integer>>> _stateChoices) {
		this.stateChoices = (ArrayList<Pair<BigDecimal, ArrayList<Integer>>>) _stateChoices;
	};
	
	public NdetChoiceProblImpl() {
		this.stateChoices = null;
	}

	public NdetChoiceProblImpl(ArrayList<ArrayList<Integer>> choice) {
		this.stateChoices = new ArrayList<Pair<BigDecimal, ArrayList<Integer>>>();
		ArrayList<ArrayList<Integer>> choiceWithoutDuplicate = (ArrayList<ArrayList<Integer>>) choice.stream()
			     .distinct()
			     .collect(Collectors.toList());
		
		BigDecimal prob = BigDecimal.ONE;
		if (!choiceWithoutDuplicate.isEmpty()) {
			try {
				prob = prob.divide(new BigDecimal(choiceWithoutDuplicate.size()),MathContext.UNLIMITED);
			} catch (ArithmeticException e) {
				prob = prob.divide(new BigDecimal(choiceWithoutDuplicate.size()),MathContext.DECIMAL128);
			}
		}
		for (ArrayList<Integer> list : choiceWithoutDuplicate) {
			this.stateChoices.add(new Pair<BigDecimal, ArrayList<Integer>>(prob, list));
		}
		//System.out.println("taken nondets to choice: " + choice + " -> " + this);
		
	}
	public NdetChoiceProblImpl(Entry<HashMap<String, Integer>, HashMap<Integer, Integer>> entry, List<Integer> componentChoiceNums, int numOfComponents) {
//		int numOfChoices = seed.getNumOfChoicesForVariableValue(entry.getKey());
//		
//		if (numOfChoices != entry.getValue().size()) {
//			
//		}
		
		this.stateChoices = new ArrayList<Pair<BigDecimal, ArrayList<Integer>>>();
		
		ArrayList<ArrayList<Integer>> choiceSets = new ArrayList<>();
		
		ArrayList<ArrayList<Integer>> choicesByComponent = new ArrayList<>();
		
		for (int i = 0; i < numOfComponents; i++) {
			choicesByComponent.add(new ArrayList<Integer>());
		}
		
		for (int choice: entry.getValue().keySet()) {
			choicesByComponent.get(componentChoiceNums.get(choice)).add(choice);
		}
		try {
			choiceSets.addAll(makeCombinationsOfChoices(choicesByComponent, numOfComponents));
		} catch (IllegalArgumentException e) {
			System.out.println(e.getLocalizedMessage());
			choicesByComponent.removeIf(((Predicate<? super ArrayList<Integer>>)(ArrayList<Integer> list) -> {return list.isEmpty();}));
			if (!choicesByComponent.isEmpty()) {
//				for (Integer choice: choicesByComponent.get(0)) {
//					ArrayList<Integer> choiceList = new ArrayList<Integer>(seed.getNumOfComponents());
//					for (int i = 0; i < seed.getNumOfComponents(); i++){
//					//	choiceList.add(-1);
//					}
//					choiceList.set(seed.getComponentNumForChoice(choice), choice);
//					
//					choiceSets.add(choiceList);
//				}
				System.out.println(choicesByComponent);
			}
		}
		
		BigDecimal prob = BigDecimal.ONE.divide(new BigDecimal(choiceSets.size()));
		
		for (ArrayList<Integer> choice: choiceSets) {
			this.stateChoices.add(new Pair<BigDecimal, ArrayList<Integer>>(prob, choice));
		}
	}

	private ArrayList<ArrayList<Integer>> makeCombinationsOfChoices(ArrayList<ArrayList<Integer>> choicesByComponent, int numOfComponents) {
		ArrayList<ArrayList<Integer>> cart = cartesianProduct(choicesByComponent);
		ArrayList<ArrayList<Integer>> ret = new ArrayList<>();
		for (ArrayList<Integer> choice : cart) {
			ArrayList<Integer> choiceList = new ArrayList<Integer>(numOfComponents);
			for (Integer num : choice) {
				choiceList.add(num);
			}
			ret.add(choiceList);
		}
		return ret;
	}
	
	public static ArrayList<ArrayList<Integer>> cartesianProduct(ArrayList<ArrayList<Integer>> sets) {
		int numOfEmpty = 0;
		for (ArrayList<Integer> list : sets) {
			if (list.isEmpty()) {
				numOfEmpty += 1;
			}
			
		}
		sets.removeIf((ArrayList<Integer> list) -> {return list.isEmpty();});
	    if (sets.size() < 1)
	        throw new IllegalArgumentException(
	                "Can't have a product of fewer than one sets (got " +
	                sets.size() + ")" + sets);

	    return _cartesianProduct(0, sets);
	}

	private static ArrayList<ArrayList<Integer>> _cartesianProduct(int index, ArrayList<ArrayList<Integer>> sets) {
	    ArrayList<ArrayList<Integer>> ret = new ArrayList<ArrayList<Integer>>();
	    if (index == sets.size()) {
	        ret.add(new ArrayList<Integer>());
	    } else {
	        for (Integer obj : sets.get(index)) {
	            for (ArrayList<Integer> set : _cartesianProduct(index+1, sets)) {
	                set.add(obj);
	                ret.add(set);
	            }
	        }
	    }
	    return ret;
	}

	BigDecimal currentValue = new BigDecimal(-1);
	
	
	//Selection only once
	//ID IS FOR COMPONENT
	@Override
	public List<Integer> getChosen() {
		//LinkedHashMap<BigDecimal, Integer> choice = stateChoices.get(id);
		
		BigDecimal accumulator = BigDecimal.ZERO;
		
		//TODO: selection of choice 
//		System.out.println("getting choice for id of " + id);
		
//		System.out.println("current random value is " + currentValue.toString());
		
		//TODO change so that id of selected value gets saved when makeChoice is called and is referenced here
		for (Pair<BigDecimal, ArrayList<Integer>> entry : stateChoices) {
//			System.out.println("accumulator is " + accumulator.toString());
			if (currentValue.compareTo(accumulator) > 0 && currentValue.compareTo(accumulator.add(entry.getFirst())) <= 0) {
//				System.out.println("hit");
				return entry.getSecond();
			} else {
				accumulator = accumulator.add(entry.getFirst());
			}
		}
		
		return null;
	}



	@Override
	public void makeChoice() {
		//should choice be only made once or every time the state is reached?
		if (currentValue.equals(new BigDecimal(-1))) {
			currentValue = new BigDecimal(num.nextDouble());
		}
		
	}
	
	@Override
	public INdetChoice determinise() {
		return this.makeCopy()._determinise();
	}
	
	private NdetChoiceProblImpl _determinise() {
		int highestIndex = 0;
		int currentIndex = 0;
		BigDecimal highestProb = BigDecimal.ZERO;
		for (Pair<BigDecimal, ArrayList<Integer>> choice : stateChoices) {
			if (choice.getFirst().compareTo(highestProb) > 0) {
				highestIndex = currentIndex;
				highestProb = choice.getFirst();
			}
			currentIndex +=1;
		}
		
		for (int i = 0; i < currentIndex; i++) {
			BigDecimal prob = i == highestIndex ? BigDecimal.ONE : BigDecimal.ZERO;
			stateChoices.set(i, new Pair<>(i==highestIndex ? BigDecimal.ONE : BigDecimal.ZERO, stateChoices.get(i).getSecond()));
		}
		return this;
	}
	
	@Override
	public String toString() {
		String ret = "";
		for (Pair<BigDecimal,ArrayList<Integer>> choice : stateChoices) {
			ret += choice.getFirst().toString() + ":";
			String nums = "";
			for (Integer ndetNum : choice.getSecond()) {
				nums += ndetNum + ",";
			}
			nums = nums.substring(0, nums.length()-1);
			nums += ";";
			ret += nums;
		}
		ret = ret.substring(0, ret.length()-1);
		return ret;
	}
	
	public NdetChoiceProblImpl makeCopy() {
		return new NdetChoiceProblImpl((ArrayList<Pair<BigDecimal, ArrayList<Integer>>>) this.stateChoices.clone());
	}

	@Override
	public ArrayList<Pair<BigDecimal, ArrayList<Integer>>> getWholeChoice() {
		return this.stateChoices;
	}
}
