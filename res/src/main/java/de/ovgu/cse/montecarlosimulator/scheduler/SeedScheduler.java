package de.ovgu.cse.montecarlosimulator.scheduler;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.collections.ListUtils;
import org.apache.commons.math3.util.Pair;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.vecs.saml.SamlSystem;

public class SeedScheduler implements IOracle {
	
	private HashMap<String, INdetChoice> stateChoiceMap = new HashMap<String, INdetChoice>(); 
	private String ModelName = "";
		
	
	private SeedScheduler() {

	}
	
	public SeedScheduler (File seed) throws IOException {
		//TODO: creation from seed
		//seed: artifact that gets created during transformation from saml to simulator
		// contains order of states and mapping of ndets to ids
		
		Gson gson = new Gson();
		
		FileReader fileReader = new FileReader(seed);
		
		HashMap<?,?> JsonContent = gson.fromJson(fileReader, HashMap.class);
		
		this.ModelName = (String) JsonContent.get("Modelname");
		
		HashMap<?,?> stateList = (HashMap<?, ?>) JsonContent.get("StateList");
		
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
	
	public static String stateToString(Seed seed, HashMap<String, Integer> state) {
		//PlaceHolder
		String stateHash = "";
		
		for (String varName : seed.variableNames) {
			stateHash += state.get(varName);
			stateHash += ";";
		}
		
		return stateHash.substring(0, stateHash.length()-1);
	}
	
	public static SeedScheduler createNewSeedScheduler(SamlSystem system, String pathsfilePath, String seedPath) throws FileNotFoundException {
		//get all states with nondets from paths
		//calc prob values from paths
		//combine both
//		Seed example_ba_seed = new Seed();
//		example_ba_seed.variableNames.add("main.state");
//		example_ba_seed.variableNames.add("other.state");
		Seed seed = Seed.createSeedFromFile(seedPath);
		
		ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(system);
		retriever.retrieveProbabilisticAssignments();
		retriever.retrieveNondeterministicAssignments();
		SMTInterpolConnector con = new SMTInterpolConnector(system, retriever.getProbID());
        Gson gson = new GsonBuilder().create();
        JsonReader json = new JsonReader(new FileReader(pathsfilePath));
        JsonPathGenResult paths = gson.fromJson(json, JsonPathGenResult.class);
        HashMap<HashMap<String, Integer>, HashMap<Integer, Integer>> actionMap = new HashMap<HashMap<String,Integer>, HashMap<Integer, Integer>>();

        //collection of states and actions from paths
        for (HashMap<String, HashMap<Integer, String>> path : paths.getPaths()) {
        	HashMap<HashMap<String,Integer>, List<Integer>> pathMap = con.retrieveNondets(path);
        	for (HashMap<String, Integer> key : pathMap.keySet()) {
        		if (!pathMap.get(key).isEmpty()) {
        			if (actionMap.containsKey(key)) {
        				for (Integer id : pathMap.get(key)) {
        					if (actionMap.get(key).containsKey(id)) {
        						actionMap.get(key).put(id, actionMap.get(key).get(id) + 1);
        					} else {
        						actionMap.get(key).put(id, 1);
        					}
        				}
        			} else {
        				HashMap<Integer, Integer> ndetCount = new HashMap<>();
        				for (Integer id : pathMap.get(key)) {
        					ndetCount.put(id, 1);
        				}
        				actionMap.put(key, ndetCount);
        			}
        		}
        	}
        }
        
        SeedScheduler ret = new SeedScheduler();
        
        for (Entry<HashMap<String, Integer>, HashMap<Integer, Integer>> entry : actionMap.entrySet()) {
        	ret.stateChoiceMap.put(stateToString(seed, entry.getKey()), new NdetChoiceProblImpl(entry, seed));
        }
        return ret;
	}
	
	@Override
	public String toString() {
		return this.stateChoiceMap.toString();
	}
	//TODO: State Choice Map
	//TODO: update Calculations
	//TODO: collection of results
}
