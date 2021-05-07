package de.ovgu.cse.montecarlosimulator.scheduler;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.Map.Entry;

import org.apache.commons.lang.NotImplementedException;
import org.apache.commons.math3.util.Pair;

import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

public class NewMonteCarloScheduler implements IOracle {
	
	private HashMap<String, INdetChoice> stateChoiceMap = new HashMap<String, INdetChoice>(); 
	private String ModelName = "";
		
	
	public NewMonteCarloScheduler (File seed) throws IOException {
		//TODO: creation from seed
		//seed: artifact that gets created during transformation from saml to simulator
		// contains order of states and mapping of ndets to ids
		
		Gson gson = new Gson();
		
		FileReader fileReader = new FileReader(seed);
		
		Map<?,?> JsonContent = gson.fromJson(fileReader, Map.class);
		
		this.ModelName = (String) JsonContent.get("Modelname");
		
		Map<?,?> stateList = (Map<?, ?>) JsonContent.get("StateList");
		
		for (Entry<?,?> entry : stateList.entrySet()) {
			LinkedList<Pair<BigDecimal, ArrayList<Integer>>> stateChoices = new LinkedList<>();
			ArrayList<ArrayList<Integer>> choices = (ArrayList<ArrayList<Integer>>) entry.getValue(); 
			BigDecimal key = BigDecimal.ONE.divide(new BigDecimal(choices.size()));
			for (ArrayList<Integer> assignments : choices) {
				stateChoices.add(new Pair<>(key, assignments));
			}
			
			NdetChoiceProblImpl choice = new NdetChoiceProblImpl(stateChoices);
			this.stateChoiceMap.put((String) entry.getKey(), choice);
		}
		
		
	}

	@Override
	public void addCurrentState(String state) {
		// TODO Add state to State Choice Map, if not already in Map
		
	}

	@Override
	public INdetChoice getChoiceForState(String state) {
		return this.stateChoiceMap.get(state);
	}

	@Override
	public IOracle updateOracle(List<String> paths, boolean allHazard) {
		throw new NotImplementedException();
	}


	//TODO: State Choice Map
	//TODO: update Calculations
	//TODO: collection of results
}
