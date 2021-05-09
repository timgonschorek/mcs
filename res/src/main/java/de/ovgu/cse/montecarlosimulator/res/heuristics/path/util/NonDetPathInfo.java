package de.ovgu.cse.montecarlosimulator.res.heuristics.path.util;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang.ArrayUtils;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

public class NonDetPathInfo {
	BigDecimal probability;
	//boolean success = false;
	HashMap<String,ArrayList<ArrayList<Integer>>> takenChoices;
	
	public BigDecimal getProbability() {
		return this.probability;
	}
	
//	public boolean getSuccess() {
//		return this.success;
//	}
	
	public HashMap<String, ArrayList<ArrayList<Integer>>> getTakenChoices(){
		return this.takenChoices;
	}
	
	private NonDetPathInfo(BigDecimal prob, boolean succ, HashMap<String, ArrayList<ArrayList<Integer>>> choices) {
		this.probability = prob;
		//this.success = succ;
		this.takenChoices = choices;
	}
	
	public static ArrayList<NonDetPathInfo> createPathsFromJson(String pathsString){
		Gson gson = new Gson();
		Type pathType = new TypeToken<ArrayList<NonDetPathInfo>>() {}.getType();
		JsonParser jsonParser = new JsonParser();
		//pathsString = "{\"NonDetPathInfos\":[{\"probability\":0,\"takenChoices\":{\"0;0\":[[0],[0],[0],[0]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0],[0]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0],[0],[0]],\"1;0\":[[2]],\"1;1\":[[2,4],[5]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0],[0],[0]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0],[0],[0]],\"1;0\":[[2]],\"1;1\":[[5]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0],[0],[0]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0],[0],[0],[0]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0]]}},{\"probability\":0,\"takenChoices\":{\"0;0\":[[0],[0],[0],[0],[0]]}}]}";
        JsonObject jo = (JsonObject)jsonParser.parse(pathsString);
        JsonArray jsonArr = jo.getAsJsonArray("NonDetPathInfos");
        ArrayList jsonObjList = new ArrayList<NonDetPathInfo>();
        for (JsonElement path : jsonArr) {
        	jsonObjList.add(gson.fromJson(path, NonDetPathInfo.class));
        }
        return jsonObjList;
		
	}
	
	public static  NonDetPathInfo createPathInfo(String pathString, boolean json) {
		if (pathString.isEmpty()) {
			return new NonDetPathInfo(BigDecimal.ZERO, false, new HashMap<>());
		} else if (json){
			Gson gson = new Gson();
			return gson.fromJson(pathString, NonDetPathInfo.class);
		} else {
			
			HashMap<String,ArrayList<ArrayList<Integer>>> _takenChoices = new HashMap<>();
			boolean success = false;
			BigDecimal probability = BigDecimal.ZERO;
			String[] partStrings = pathString.split(":");
			probability = new BigDecimal(partStrings[0]);
			List<String> nonDetSteps;
			if (partStrings.length > 2) {
				success = Integer.parseInt(partStrings[1]) == 1;
				nonDetSteps = Arrays.asList(partStrings[2].split("\\|")); 
			} else {
				success = probability.compareTo(BigDecimal.ZERO) > 0;
				nonDetSteps = Arrays.asList(partStrings[1].split("\\|"));
			}
			for (String nonDetStep : nonDetSteps) {
				String[] parts = nonDetStep.split("=");
				_takenChoices.putIfAbsent(parts[0], new ArrayList<ArrayList<Integer>>());
				ArrayList<Integer> choices = new ArrayList<Integer>();
				for (String choiceString : Arrays.asList(parts[1].split(","))) {
					choices.add(Integer.parseInt(choiceString));
				}
				_takenChoices.get(parts[0]).add(choices);
			}
			return new NonDetPathInfo(probability, success, _takenChoices);
		}
		
	}
	
	public String toString() {
		String data = "Prob: " + this.probability.toString() + "\n";
		//data += "Success: " + this.success + "\n";
		data += "Taken choices: " + this.takenChoices.toString();
		return data;
	}

}
