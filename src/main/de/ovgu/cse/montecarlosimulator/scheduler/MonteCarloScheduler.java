package de.ovgu.cse.montecarlosimulator.scheduler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.xtext.util.Pair;
import org.eclipse.xtext.util.Tuples;

// TODO: Serialisierung
// TODO: Determinisierung
// TODO: add State


public class MonteCarloScheduler {
	
	private Map<List<Byte>, Map<NondeterministicAction,Float>> data;
	private float greed;
	private float history;
	
	public MonteCarloScheduler(float greed, float history) {
		data = new HashMap<List<Byte>, Map<NondeterministicAction,Float>>();
		this.greed = greed;
		this.history = history;
	}
	
	private boolean addState(List<Byte> state, Set<NondeterministicAction> actions) {
		// actions has to be complete for the state (and not contain actions that can not be taken in the state),
		// otherwise everything breaks
		if (data.containsKey(state)) {
			return false;
		}
		
		Map<NondeterministicAction, Float> sigmaActions = new HashMap<>(); 
		for (NondeterministicAction act : actions) {
			sigmaActions.put(act, new Float(1/actions.size()));
		}
		
		data.put(state, sigmaActions);
		
		return true;
	}
	
	public MonteCarloScheduler updateSigma(Map<List<Byte>, Map<Boolean, Map<NondeterministicAction, Integer>>> sampleResults) {
		
		// add all states and their available actions to the big map
		// see addState for where stuff breaks
		for (List<Byte> state : sampleResults.keySet()) {
			Set<NondeterministicAction> allActions = new HashSet<>();
			for (Map<NondeterministicAction, Integer> actions : sampleResults.get(state).values()) {
				allActions.addAll(actions.keySet());
			}
			this.addState(state, allActions);
		}
		
		Pair<Map<List<Byte>, List<Pair<NondeterministicAction, Float>>>,Map<List<Byte>,NondeterministicAction>> qualities = this.getQuality(sampleResults);
		Map<List<Byte>, List<Pair<NondeterministicAction, Float>>> quality = qualities.getFirst();
		Map<List<Byte>, NondeterministicAction> max = qualities.getSecond(); 
		
		// p berechnen
		// sigma berechnen
		// sigma aktualisieren
		
		for (List<Byte> state : quality.keySet()) {
			float quotient = 0;
			for (Pair<NondeterministicAction, Float> pair : quality.get(state)) {
				quotient += pair.getSecond();
			}
			for (Pair<NondeterministicAction, Float> pair : quality.get(state)) {
				float prob = 0;
				if (pair.getFirst().equals(max.get(state))) {
					prob += 1-this.greed;
				}
				
				prob += greed * (pair.getSecond()/quotient);
				
				float sigma = history * this.getSigma(state, pair.getFirst()) +  (1-history) * prob;
				
				this.data.get(state).put(pair.getFirst(), sigma);
			}
		}		
		return this;
	}
	
	public float getSigma(List<Byte> state, NondeterministicAction act) {
		// TODO catch cases where sigma doesnt exist
		return this.data.get(state).get(act);
	}

	private Pair<Map<List<Byte>, List<Pair<NondeterministicAction, Float>>>,Map<List<Byte>,NondeterministicAction>> getQuality(Map<List<Byte>, Map<Boolean, Map<NondeterministicAction, Integer>>> sampleResults){
		Map<List<Byte>, List<Pair<NondeterministicAction, Float>>> quality = new HashMap<>();
		Map<List<Byte>, NondeterministicAction> max = new HashMap<>();
		//calculate quality
		for (List<Byte> state : sampleResults.keySet()) {
			Pair<NondeterministicAction, Float> highest = Tuples.create(null, null);
			for (NondeterministicAction act : this.data.get(state).keySet()) {
				int[] reward = new int[2];
				reward[0] = sampleResults.get(state).get(true).get(act);
				reward[1] = sampleResults.get(state).get(false).get(act);
				if (reward[0] + reward[1] > 0) {
					float Q = reward[0]/(reward[0]+reward[1]);
					Pair<NondeterministicAction, Float> pair = Tuples.create(act, Q);
//					quality.put(state,pair);
					if (quality.containsKey(state)) {
						quality.get(state).add(pair);
					} else {
						quality.put(state, new ArrayList<Pair<NondeterministicAction,Float>>());
						quality.get(state).add(pair);
					}
					if (highest.getFirst() == null) {
						highest = Tuples.create(act, Q);
					}
					
					if (Q > highest.getSecond()) {
						highest = Tuples.create(act, Q);
					}
				}
				
			}
			if (highest.getFirst() != null) {
				max.put(state, highest.getFirst());
			}
		}
		return Tuples.create(quality, max);
	}

}
