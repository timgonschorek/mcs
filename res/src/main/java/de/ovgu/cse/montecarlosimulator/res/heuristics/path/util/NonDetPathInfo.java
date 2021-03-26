package de.ovgu.cse.montecarlosimulator.res.heuristics.path.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang.ArrayUtils;

public class NonDetPathInfo {
	BigDecimal probability;
	boolean success;
	HashMap<String,ArrayList<ArrayList<Integer>>> takenChoices;
	
	public BigDecimal getProbability() {
		return this.probability;
	}
	
	public boolean getSuccess() {
		return this.success;
	}
	
	public HashMap<String, ArrayList<ArrayList<Integer>>> getTakenChoices(){
		return this.takenChoices;
	}
	
	private NonDetPathInfo(BigDecimal prob, boolean succ, HashMap<String, ArrayList<ArrayList<Integer>>> choices) {
		this.probability = prob;
		this.success = succ;
		this.takenChoices = choices;
	}
	
	public NonDetPathInfo(String pathString) {
		if (pathString.isEmpty()) {
			new NonDetPathInfo(BigDecimal.ZERO, false, new HashMap<>());
		} else {
			takenChoices = new HashMap<>();
			String[] partStrings = pathString.split(":");
			System.out.println(Arrays.toString(partStrings));
			this.probability = new BigDecimal(partStrings[0]);
			List<String> nonDetSteps;
			if (partStrings.length > 2) {
				this.success = Integer.parseInt(partStrings[1]) == 1;
				nonDetSteps = Arrays.asList(partStrings[2].split("\\|")); 
			} else {
				this.success = this.probability.compareTo(BigDecimal.ZERO) > 0;
				nonDetSteps = Arrays.asList(partStrings[1].split("\\|"));
			}
			System.out.println(nonDetSteps);
			for (String nonDetStep : nonDetSteps) {
				System.out.println(nonDetStep);
				String[] parts = nonDetStep.split("=");
				System.out.println(Arrays.toString(parts));
				takenChoices.putIfAbsent(parts[0], new ArrayList<ArrayList<Integer>>());
				ArrayList<Integer> choices = new ArrayList<Integer>();
				for (String choiceString : Arrays.asList(parts[1].split(","))) {
					choices.add(Integer.parseInt(choiceString));
				}
				takenChoices.get(parts[0]).add(choices);
			}
		}
		
	}
	
	public String toString() {
		String data = "Prob: " + this.probability.toString() + "\n";
		data += "Success: " + this.success + "\n";
		data += "Taken choices: " + this.takenChoices.toString();
		return data;
	}

}
