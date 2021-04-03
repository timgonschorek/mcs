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
import java.util.Map.Entry;

import org.apache.commons.collections.ListUtils;
import org.apache.commons.math3.util.Pair;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.NonDetPathInfo;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.vecs.saml.SamlSystem;

public class SeedScheduler implements IOracle {
	
	private HashMap<String, INdetChoice> stateChoiceMap = new HashMap<String, INdetChoice>(); 
	private Seed seed;
	private double history, greed;
		
	
	private SeedScheduler() {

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
		String stateHash = "";
		
		for (String varName : seed.variableNames) {
			stateHash += state.get(varName);
			stateHash += ";";
		}
		
		return stateHash.substring(0, stateHash.length()-1);
	}
	
	public static SeedScheduler createNewSeedScheduler(SamlSystem system, String pathsfilePath, String seedPath) throws FileNotFoundException {
		return SeedScheduler.createNewSeedScheduler(system, pathsfilePath, seedPath, 0.5, 0.5);
	}
	
	public static SeedScheduler createNewSeedScheduler(SamlSystem system, String pathsfilePath, String seedPath, double history, double greed) throws FileNotFoundException {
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
        ret.seed = seed;
        ret.greed = greed;
        ret.history = history;
        return ret;
	}
	
	@Override
	public String toString() {
		String ret = "";
		
		for (Entry<String, INdetChoice> stateChoice : stateChoiceMap.entrySet()) {
			ret += stateChoice.toString() + "\n";
		}
		return ret;
	}
	
	private SeedScheduler _UpdateScheduler(List<String> paths) {
		ArrayList<NonDetPathInfo> _paths = new ArrayList<>();
		for (String path : paths) {
			_paths.add(new NonDetPathInfo(path));
		}
		return this._UpdateScheduler( _paths);
	}
	
	private SeedScheduler _UpdateScheduler(ArrayList<NonDetPathInfo> paths) {
		
		//Quality Calculation
		
		HashMap<String, HashMap<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>>> weightedRewards = new HashMap<String, HashMap<ArrayList<Integer>,Pair<BigDecimal,BigDecimal>>>();
		
		for (String key : this.stateChoiceMap.keySet()) {
			weightedRewards.put(key, new HashMap<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>>());
			for (Pair<BigDecimal, ArrayList<Integer>> choice : this.stateChoiceMap.get(key).getWholeChoice()) {
				weightedRewards.get(key).put(choice.getSecond(), new Pair<BigDecimal, BigDecimal>(BigDecimal.ZERO, BigDecimal.ZERO));
			}
		}
		
		for (NonDetPathInfo path : paths) {
			for (Entry<String, ArrayList<ArrayList<Integer>>> entry : path.getTakenChoices().entrySet()) {
				for (ArrayList<Integer> choices : entry.getValue()) {
					Pair<BigDecimal, BigDecimal> currentReward = weightedRewards.get(entry.getKey()).get(choices);
					if (path.getSuccess()) {
						weightedRewards.get(entry.getKey()).replace(choices, new Pair<BigDecimal, BigDecimal>(currentReward.getFirst().add(path.getProbability()), currentReward.getSecond()));
					} else {
						weightedRewards.get(entry.getKey()).replace(choices, new Pair<BigDecimal, BigDecimal>(currentReward.getFirst(),currentReward.getSecond().add(path.getProbability())));
					}
				}
			}
		}

		
		HashMap<String, HashMap<ArrayList<Integer>, BigDecimal>> weightedQuality = new HashMap<>();
		
		for (Entry<String,HashMap<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>>> entry : weightedRewards.entrySet()) {
			weightedQuality.put(entry.getKey(), new HashMap<>());
			for (Entry<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>> innerEntry : entry.getValue().entrySet()) {
				if (innerEntry.getValue().getFirst().add(innerEntry.getValue().getSecond()).compareTo(BigDecimal.ZERO) > 0) {
					weightedQuality.get(entry.getKey()).put(innerEntry.getKey(), innerEntry.getValue().getFirst().divide(innerEntry.getValue().getFirst().add(innerEntry.getValue().getSecond())));
				} else {
					weightedQuality.get(entry.getKey()).put(innerEntry.getKey(), BigDecimal.ONE);
				}
			}
		}
		
		//Sigma Calculation
		
		for (Entry<String, INdetChoice> entry : this.stateChoiceMap.entrySet()) {
			HashMap<ArrayList<Integer>, BigDecimal> quality= weightedQuality.get(entry.getKey());
			LinkedList<Pair<BigDecimal, ArrayList<Integer>>> currentChoice = entry.getValue().getWholeChoice();
			LinkedList<Pair<BigDecimal, ArrayList<Integer>>> newChoice = new LinkedList<>();
			
			ArrayList<Integer> highestQuality;
			BigDecimal highestQualityValue = BigDecimal.ZERO;
			BigDecimal qualitySum = BigDecimal.ZERO;
			for (Entry<ArrayList<Integer>, BigDecimal> qualityPart : quality.entrySet()) {
				if (qualityPart.getValue().compareTo(highestQualityValue) >= 0) {
					highestQuality = qualityPart.getKey();
					highestQualityValue = qualityPart.getValue();
				}
				qualitySum = qualitySum.add(qualityPart.getValue());
			}
			
			for (Pair<BigDecimal, ArrayList<Integer>> choicePart : currentChoice) {
				BigDecimal newSigma = choicePart.getSecond().equals(choicePart.getSecond()) ? new BigDecimal(1d-greed) : BigDecimal.ZERO; //I(a=a*)(1-e) 
				newSigma = newSigma.add((quality.get(choicePart.getSecond()).divide(qualitySum)).multiply(new BigDecimal(greed))); //e(q_a/sum(q))
				newSigma = newSigma.multiply(new BigDecimal(1d - history)).add(choicePart.getFirst().multiply(new BigDecimal(history))); // sigma_old*h + (1-h)*sigma_new
				newChoice.add(new Pair<BigDecimal, ArrayList<Integer>>(newSigma, choicePart.getSecond()));
			}
			this.stateChoiceMap.replace(entry.getKey(), new NdetChoiceProblImpl(newChoice));
		}
		
		
		
		return this;
	}
	
	private String getStateStringForStep(int indexOf, Path left) {
		// TODO Auto-generated method stub
		return null;
	}

	static public SeedScheduler DeterminiseSeedScheduler(SeedScheduler base) {
		
		SeedScheduler detVal = new SeedScheduler();
		
		for (Entry<String,INdetChoice> entry : base.stateChoiceMap.entrySet()) {
			detVal.stateChoiceMap.put(entry.getKey(), entry.getValue().determinise());
		}
		
		return detVal;
	}
	
	public SeedScheduler makeCopy() {
		SeedScheduler retVal = new SeedScheduler();
		retVal.greed = this.greed;
		retVal.history = this.history;
		retVal.seed = this.seed;
		retVal.stateChoiceMap = (HashMap<String, INdetChoice>) this.stateChoiceMap.clone();
		return retVal;
	}

	@Override
	public IOracle updateOracle(List<String> paths) {
		return this.makeCopy()._UpdateScheduler(paths);
	}
	
	//TODO: update Calculations
	//TODO: collection of results
}
