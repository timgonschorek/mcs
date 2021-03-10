//package de.ovgu.cse.montecarlosimulator.scheduler;
//
//import java.io.FileWriter;
//import java.io.IOException;
//import java.io.Serializable;
//import java.math.BigDecimal;
//import java.math.BigInteger;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Map.Entry;
//import java.util.Set;
//import java.util.concurrent.ConcurrentHashMap;
//
//import org.apache.commons.collections.ListUtils;
//import org.apache.commons.lang.ArrayUtils;
//import org.eclipse.emf.common.util.EList;
//import org.eclipse.xtext.EcoreUtil2;
//import org.eclipse.xtext.nodemodel.util.*;
//import org.eclipse.xtext.util.Pair;
//import org.eclipse.xtext.util.Tuples;
//import de.ovgu.cse.montecarlosimulator.scheduler.Oracle;
//import de.ovgu.cse.montecarlosimulator.utils.SamlStateHelper;
//import de.ovgu.cse.satdcca.utils.SamlModelHelper;
//import de.ovgu.cse.vecs.saml.SamlSystem;
//import de.ovgu.cse.vecs.saml.exceptions.SamlValueException;
//import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
//import de.ovgu.cse.vecs.saml.helper.Types;
//import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
//import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
//import de.ovgu.cse.vecs.saml.saml.Component;
//import de.ovgu.cse.vecs.saml.saml.Declaration;
//import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignment;
//import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignments;
//import de.ovgu.cse.vecs.saml.saml.Range;
//import de.ovgu.cse.vecs.saml.saml.Update;
//import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
//import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
//import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
//
//// TODO: Serialisierung
//
//
///**
// * @author dustin
// *
// */
//public class MonteCarloScheduler implements Serializable, Cloneable, Oracle{
//	
//	private volatile Map<List<Byte>, Map<NondeterministicAction,Double>> data;
//	private float greed;
//	private float history;
//	private transient SamlSystem system;
//	private transient List<NondeterministicAssignment> assignments;
//	private List<Integer> assignmentIDs;
//	private List<Integer> compWithoutDec;
//	private Map<List<Byte>, Map<Boolean, Map<NondeterministicAction, Integer>>> resultBuffer = null;
//	
//	
//	public MonteCarloScheduler(MonteCarloScheduler original) {
//		this.greed = new Float(original.greed);
//		this.history = new Float(original.history);
//		this.system = new SamlSystem(original.system.getAst());//original.system;
//		this.assignments = new ArrayList<>(original.assignments);
//		this.assignmentIDs = new ArrayList<>(original.assignmentIDs);
//		this.compWithoutDec = new ArrayList<>(original.compWithoutDec);
//		this.data = new ConcurrentHashMap<List<Byte>, Map<NondeterministicAction,Double>>(original.data);
//	}
//	
//	public void addSamlSystem( SamlSystem _system) {
//		if (system == null && _system != null) {
//			system = new SamlSystem(_system.getAst());
//		}
//	}
//	public void addAssignments(List<NondeterministicAssignment> _assignments) {
//		List<NondeterministicAssignment> __assignments = new ArrayList<>(_assignments);
//		if (assignments == null && _assignments != null) {
//			assignments = _assignments;
//			for (Map<NondeterministicAction, Double> val: data.values()) {
//				for (NondeterministicAction act : val.keySet()) {
//					act.addNondeterministicAssignments(this.assignments);
//				}
//			}
//		}
//	}
//	
//	
//	public MonteCarloScheduler(float greed, float history, List<NondeterministicAssignment> assignments, List<Integer> assignmentIDs, SamlSystem system) {
//		data = new ConcurrentHashMap<List<Byte>, Map<NondeterministicAction,Double>>();
//		this.greed = greed;
//		this.history = history;
//		this.system = system; //not safe to modify, so don't do so
//		this.assignments = assignments;
//		this.assignmentIDs = assignmentIDs;
//		List<Component> comps = SamlAstHelper.collectAllOfTypes(system.getAst(), Component.class).get(Component.class);
//		Collections.sort(comps,  Comparator.comparing((Component comp)->SamlAstHelper.getFQN(comp)));
//		compWithoutDec = new ArrayList<>();		
//        for (int i = 0; i < comps.size(); i++) {
//        	if (comps.get(i).getContent().getDeclaration().isEmpty()) {
//        		compWithoutDec.add(i);
//        	}
//        }
//	}
//	
//	
//	public Set<NondeterministicAction> getActiveActions(SimulatorHistoryState  ){
//		this.addState(state);
//		return this.data.get(SamlStateHelper.getStateVector(state)).keySet();
//	}
//	
//	public Map<List<Integer>, Double> getActiveActions(List<List<Byte>> state){
//		Map<List<Integer>, Double> result = new HashMap<List<Integer>, Double>();
//		List<Byte> _state = new ArrayList<>();
//		for (List<Byte> value : state) {
//			_state.addAll(value);
//		}
//		if (!this.data.containsKey(_state)) {
//			//TODO make collection of Declarations global and work on the global set
////			System.out.println("missing state " + state + " in scheduler");
//			
//	        this.addState(state);
////	        System.out.println("added " + state + " to scheduler " + data);
//		}
////		System.out.println(_state);
////		System.out.println(data.get(_state));
//		if (this.data.get(_state) == null || this.data.get(_state).isEmpty()) {
//			return null;
//		}
//		for (Entry<NondeterministicAction, Double> entry :this.data.get(_state).entrySet()) {
////			System.out.println(entry);
//			result.put(entry.getKey().getIds(), entry.getValue());
//		}
//		return result;
//	}
//	
//	public boolean addState(List<List<Byte>> state) {
//		List<Byte> _state = new ArrayList<>();
//		for (List<Byte> value : state) {
//			_state.addAll(value);
//		}
//		Types types = SamlAstHelper.collectAllOfTypes(system.getAst(), Declaration.class);
//        List<Declaration> declarations = types.get(Declaration.class);
//        for (Declaration declaration : declarations) {
//            declaration.setNumericState(null);
//        }
////        declarations.sort(Comparator.comparing((Declaration dec)-> {SamlAstHelper.getFQN(dec);}));
//        
//        //Take values and add them to blank SimulatorHistoryState
//        Collections.sort(declarations, Comparator.comparing((Declaration dec)->SamlAstHelper.getFQN(dec)));
//        SimulatorHistory hist = new SimulatorHistory();
//        SimulatorHistoryState state1 = hist.newState();
////        for(Declaration dec: declarations) {
////        	System.out.println(SamlAstHelper.getFQN(dec) + " = " + state.get(declarations.indexOf(dec)) );
////        }
//        
//        List<Integer> tempComp = new ArrayList<>(compWithoutDec);
//        int compSize = state.size();
////        System.out.println(compSize == state.size());ss
//        for (int i = 0; i < compSize; i++) {
//        	if (tempComp.contains(i)) {
//        		tempComp.remove(tempComp.get(i));
////        		compSize--;
//        		i--;
//        		continue; 
//    		}
//            if (declarations.get(i).getRange() instanceof Range) {
//            	byte[] valueAsArray = new byte[state.get(i).size()];
//            	for (int j = 0; j < state.get(i).size(); j++) {
//            		valueAsArray[j] = state.get(i).get(j);
//            	}
//                state1.putStateValue(declarations.get(i), new BigDecimal(new BigInteger(valueAsArray)));
//            } else {
//            	//TODO: make enums working
//                state1.putStateValue(declarations.get(i), declarations.get(i).getEnumerationValue());
//            }
//        }
//        return this.addState(state1);
//	}
//	
//	private boolean addState(List<Byte> state, Set<NondeterministicAction> actions) {
//		// actions has to be complete for the state (and not contain actions that can not be taken in the state),
//		// otherwise everything breaks
//		if (state == null || data.containsKey(state) || actions == null || actions.size() == 0) {
//			return false;
//		}
//		
//		Map<NondeterministicAction, Double> sigmaActions = new ConcurrentHashMap<>();
//		double sigma = 1;
//		sigma /= actions.size();
//		for (NondeterministicAction act : actions) {
////			act.removeNondeterministicAssignments();
//			sigmaActions.put(act, sigma);
//		}
//		
//		data.put(state, sigmaActions);
//		
//		return true;
//	}
//	
//	public boolean addState(SimulatorHistoryState state) {
//		List<Byte> _state = SamlStateHelper.getStateVector(state);
//		if (state == null || data.containsKey(_state)) {
//			return false;
//		}
//		
//		Set<NondeterministicAction> activeActions = new HashSet<>();
//		
//		//alle aktiven assignments nehmen, daraus alle möglichen aktionen bilden, dann aktionen speichern
//		// model parsen, alle updates nehmen, checken welche updates von State erfüllt werde, daraus alle möglichen aktions speichern
//		//funktioniert so wie hier implementiert vermutlich nicht
////		system.getAst().
//		Types types = SamlAstHelper.collectAllOfTypes(system.getAst(), Declaration.class);
//        List<Declaration> declarations = types.get(Declaration.class);
//        for (Declaration declaration : declarations) {
//            declaration.setNumericState(null);
//        }
////        Collections.sort(declarations, Comparator.comparing((Declaration dec)->SamlAstHelper.getFQN(dec)));
//                for (Declaration dec : EcoreUtil2.getAllContentsOfType(system.getAst(), Declaration.class)) {
//                	dec.setNumericState(state.getNumericValue(dec));
//                }
//        
//		List<Component> components = EcoreUtil2.getAllContentsOfType(system.getAst(), Component.class);
//		Map<Component, Update> activeUpdates = new HashMap<>();
//		for (Component component : components) {
//			for (Update update : component.getContent().getUpdate()) {
//				//TODO: either sync values to system or find other way to check condition
//				if (ValueParseHelper.getBooleanValue(update.getCondition())) {
//					activeUpdates.put(component, update);
//					break;
//				}		
//			}
//		}
//		
//		List<List<NondeterministicAssignment>> assignments = new ArrayList<>();
//		List<List<Integer>> assignmentIDs = new ArrayList<>();
//		
//		for (Component component : activeUpdates.keySet()) {
//			List<NondeterministicAssignment> componentAssignment = new ArrayList<>();
//			List<Integer> componentAssignmentIDs = new ArrayList<>();
//			
////			EList<NondeterministicAssignment> _assignments = activeUpdates.get(component).getAssignments().getNondeterministicAssignment();
////			System.out.println(_assignments.size());
////			if (_assignments.size() > 1) {
//				for (NondeterministicAssignment assignment : activeUpdates.get(component).getAssignments().getNondeterministicAssignment()) {
//					if (!assignment.isIgnored()) {
//					componentAssignment.add(assignment);
//					componentAssignmentIDs.add(this.assignmentIDs.get(this.assignments.indexOf(assignment)));
//					}
//				}
//					if (!componentAssignment.isEmpty()) {
//						assignments.add(componentAssignment);
//						assignmentIDs.add(componentAssignmentIDs);
//					}
//				
//		}
//		if (assignments.isEmpty()) {
//			this.data.put(_state, new HashMap<>());
//			return false;
//		}
//		return this.addState(_state, new HashSet<>(NondeterministicAction.getAllActions(assignments, assignmentIDs)));
//	}
//	
//	public void collectSingleSample(Map<List<List<Byte>>, Map<List<Integer>, Integer>> sample, boolean success) {
//		if (resultBuffer == null) {
//			resultBuffer = new ConcurrentHashMap<List<Byte>, Map<Boolean,Map<NondeterministicAction,Integer>>>();
//		}
//		for (List<List<Byte>> state : sample.keySet()) {
////			System.out.println(this.addState(state));
//			// flatten state
//			List<Byte> _state = new ArrayList<>();
//			for (List<Byte> value : state) {
//				for (Byte byt : value) {
//					_state.add(byt);
//				}
//			}			
//			//if state already in map else put state and try again
//			if (resultBuffer.containsKey(_state)) {
//				for (List<Integer> actAsList : sample.get(state).keySet()) {
//					NondeterministicAction act = null;
//					for (NondeterministicAction ndet : data.get(_state).keySet()) {
//						if (ndet.getIds().equals(actAsList)) {
//							act = ndet;
//							break;
//						}
//					}
//					if (act != null) {
//						//throw new SamlValueException("missing action for ids " + actAsList + " in state " + _state + ".\nExisting Actions: " + data.get(_state).keySet());
//					
//					resultBuffer.get(_state).get(success).put(act, resultBuffer.get(_state).get(success).get(act) + sample.get(state).get(actAsList));
//					} else {
//						System.out.println("wrong assignments for state: " + _state);
//						System.out.println("possible actions: " + this.data.get(_state).keySet());
//						System.out.println("taken action: " + actAsList);
//					}
//				}
//			} else {
//				if (this.data.get(_state) == null) {
//					return;
//				}
//				Map<Boolean, Map<NondeterministicAction, Integer>> stateMap = new ConcurrentHashMap<Boolean, Map<NondeterministicAction,Integer>>();
//				Map<NondeterministicAction, Integer> assignmentMap = new ConcurrentHashMap<NondeterministicAction, Integer>();
//				for (NondeterministicAction key : this.data.get(_state).keySet()) {
//					assignmentMap.put(key, 0);
//				}
//				stateMap.put(true, new ConcurrentHashMap<>(assignmentMap));
//				stateMap.put(false, new ConcurrentHashMap<>(assignmentMap));
//				resultBuffer.put(_state, stateMap);
//				collectSingleSample(sample, success);
//			}
//		}
//	}
//	
//	public void update() {
//		this.update(false);
//	}
//	
//	public void update(boolean alternative) {
//		if (this.resultBuffer != null && !this.resultBuffer.isEmpty()) {
////			System.out.println(resultBuffer);
//			this.updateSigma(resultBuffer, alternative);
//			resultBuffer.clear();
//		}
//		
//	}
//	
//	public MonteCarloScheduler updateSigma(Map<List<Byte>, Map<Boolean, Map<NondeterministicAction, Integer>>> sampleResults, boolean alternative) {
//		
////		System.out.println(sampleResults);
//		// add all states and their available actions to the big map
//		// see addState for where stuff breaks
////		System.out.println(sampleResults);
//		for (List<Byte> state : sampleResults.keySet()) {
//			Set<NondeterministicAction> allActions = new HashSet<>();
//			for (Map<NondeterministicAction, Integer> actions : sampleResults.get(state).values()) {
//				allActions.addAll(actions.keySet());
//			}
//			this.addState(state, allActions);
//		}
//		
//		Pair<Map<List<Byte>, List<Pair<NondeterministicAction, Double>>>,Map<List<Byte>,NondeterministicAction>> qualities = this.getQuality(sampleResults, alternative);
//		Map<List<Byte>, List<Pair<NondeterministicAction, Double>>> quality = qualities.getFirst();
//		Map<List<Byte>, NondeterministicAction> max = qualities.getSecond(); 
//		
//		// p berechnen
//		// sigma berechnen
//		// sigma aktualisieren
//		
//		for (List<Byte> state : quality.keySet()) {
//			//this is done to not update states where all actions have the same quality to prevent the first action in the list from getting favored
//			if (max.get(state) == null) {
//				System.out.println("no max quality for state");
//				continue;
//			}
//			float quotient = 0;
//			for (Pair<NondeterministicAction, Double> pair : quality.get(state)) {
//				quotient += pair.getSecond();
//			}
//			if (quotient == 0) {
//				System.out.println(quality.get(state));
//				throw new SamlValueException("Sum of qualities for all actions in state " + state + " is 0" );
//			}
//			double sigmasum = 0;
//			for (Pair<NondeterministicAction, Double> pair : quality.get(state)) {
//				float prob = 0;
//				if (pair.getFirst().equals(max.get(state))) {
//					prob += 1-this.greed;
//				}
//				
//				double second = greed * (pair.getSecond()/quotient);
//				prob += second;
//				
//				double sigma = history * this.getSigma(state, pair.getFirst()) +  (1-history) * prob;
//				if (Double.isNaN(sigma)) {
//					throw new SamlValueException("NaN in result");
//				}
//				this.data.get(state).put(pair.getFirst(), sigma);
//				sigmasum += sigma;
//			}
//			if (Double.compare(sigmasum, 1d) != 0) {
////				throw new SamlValueException("sum of sigmas not one");
//				System.out.println("sum of sigmas not one but " + sigmasum);
////				System.out.println(data.get(state));
//			}
//		}		
//		return this;
//	}
//	
//	public double getSigma(SimulatorHistoryState state, NondeterministicAction act) {
//		List<Byte> _state = SamlStateHelper.getStateVector(state);
//		if (!this.data.containsKey(_state)) {
//			if (!addState(state)) {
//				return (Float) null;
//			}
//		}
//		return getSigma(_state, act);
//	}
//	
//	private double getSigma(List<Byte> state, NondeterministicAction act) {
//		return data.get(state).get(act);
//	}
//
//	private Pair<Map<List<Byte>, List<Pair<NondeterministicAction, Double>>>,Map<List<Byte>,NondeterministicAction>> getQuality(Map<List<Byte>, Map<Boolean, Map<NondeterministicAction, Integer>>> sampleResults, boolean alternative){
//		Map<List<Byte>, List<Pair<NondeterministicAction, Double>>> quality = new HashMap<>();
//		Map<List<Byte>, NondeterministicAction> max = new HashMap<>();
//		//calculate quality
//		System.out.println(sampleResults);
//		for (List<Byte> state : sampleResults.keySet()) {
//			Pair<NondeterministicAction, Double> highest = Tuples.create(null, null);
//			double sum = 0;
//			int sameCounter = 0;
//			double alternativeQ = 0;
//			if (alternative) {
//				for (Entry<NondeterministicAction, Integer> ent : sampleResults.get(state).get(true).entrySet()) {
//					sum += ent.getValue();
//				}
//			}
//			double Qualitysum = 0;
//			for (NondeterministicAction act : this.data.get(state).keySet()) {
//				if (alternative) {
//					double Q = (double) sampleResults.get(state).get(true).get(act) / sum;
//					Pair<NondeterministicAction, Double> pair = Tuples.create(act, Q);
//					
//					if (quality.containsKey(state)) {
//						quality.get(state).add(pair);
//					} else {
//						quality.put(state, new ArrayList<Pair<NondeterministicAction,Double>>());
//						quality.get(state).add(pair);
//					}
//					if (highest.getFirst() == null) {
//						
//						highest = pair;
//					}
//					if (Q == highest.getSecond()) {
//						sameCounter++;
//					}
//					
//					if (Q > highest.getSecond()) {
//						highest =pair;
//					}
//					Qualitysum += Q;
//				} else {
//					int[] reward = new int[2];
//					reward[0] = sampleResults.get(state).get(true).get(act);
//					reward[1] = sampleResults.get(state).get(false).get(act);
//					double Q = data.get(state).get(act);
//					if (reward[0] + reward[1] > 0) {
//						Q = reward[0];
//						Q /= (reward[0]+reward[1]);
//					}
//						Pair<NondeterministicAction, Double> pair = Tuples.create(act, Q);
//	//					quality.put(state,pair);
//						if (quality.containsKey(state)) {
//							quality.get(state).add(pair);
//						} else {
//							quality.put(state, new ArrayList<Pair<NondeterministicAction,Double>>());
//							quality.get(state).add(pair);
//						}
//						if (highest.getFirst() == null) {
//							
//							highest = Tuples.create(act, Q);
//						}
//						if (Q == highest.getSecond()) {
//							sameCounter++;
//						}
//						
//						if (Q > highest.getSecond()) {
//							highest = Tuples.create(act, Q);
//						}
//						Qualitysum += Q;
//				}		
//			}
//			NodeModelUtils.getTokenText(NodeModelUtils.getNode(EcoreUtil2.getAllContentsOfType(system.getAst(), NondeterministicAssignments.class).get(0)))
////			if (sum == 0) {
////				throw new SamlValueException("Qualities add up to 0");
////			}
//			if (sameCounter == this.data.get(state).keySet().size()) {
//				//done to prevent actions from getting favored through max selecting the first / last action
//				max.put(state, null);
//			} else	if (highest.getFirst() != null) {
//				max.put(state, highest.getFirst());
//			}
//			if (Qualitysum==0) {
//				//removes state if quality of all actions is zero
//				System.out.println(quality.get(state));
//				System.out.println(max.get(state));
//				System.out.println(sampleResults.get(state).entrySet());
//				quality.remove(state);
//				max.remove(state);
//			}
//		}
//		System.out.println(quality);
//		return Tuples.create(quality, max);
//	}
//	
//	
//	public String toString() {
//		
//		StringBuilder out = new StringBuilder();
//		
//		out.append("Greed: ");
//		out.append(this.greed);
//		out.append(" History: ");
//		out.append(this.history);
//		out.append("\n");
//		
//		for (List<Byte> state : data.keySet()) {
//			out.append(state);
//			out.append(data.get(state));
//			out.append("\n");
//		}
////		out.append(data.toString());
//		out.append(data.size());
//		
//		
//		return out.toString();
//	}
//	
//	public void toFile(FileWriter writer) throws IOException {
//		writer.write("Greed: ");
//		writer.write(Float.toString(this.greed));
//		writer.write(" History: ");
//		writer.write(Float.toString(this.history));
//		writer.write(" Size: ");
//		writer.write(Integer.toString(data.size()));
//		writer.write("\n");
//		for (List<Byte> state : data.keySet()) {
//			writer.write(state.toString());
//			writer.write(data.get(state).toString());
//			writer.write("\n");
//		}
//	}
//	
//	public MonteCarloScheduler determinise() {
//		//TODO: weg finden das bei aktionen mit gleichverteiltem sigma keine aktion durch finden der maximalen bevorzugt wird
//		for (List<Byte> state : data.keySet()) {
//			Map<NondeterministicAction, Double> actions = data.get(state);
//			if (actions != null) {
//			Pair<NondeterministicAction,Double> max = Tuples.create(null, null);
//			for (NondeterministicAction action : actions.keySet()) {
//				if (max.getFirst() == null) {
//					max = Tuples.create(action, actions.get(action));
//				}
//				if (actions.get(action) > max.getSecond()) {
//					max = Tuples.create(action, actions.get(action));
//				}
////				actions.remove(action, actions.get(action));
//			}
//			for (NondeterministicAction action : actions.keySet()) {
////				actions.replace(action, 1f);
//				if (action.equals(max.getFirst())) {
//					actions.replace(action, 1d);
//				} else {
//					actions.replace(action, 0d);
//				}
//			}
//			data.replace(state, actions);
//		}
//		}
//		
//		
//		return this;
//	}
//
//
//	public int size() {
//		return data.size();
//	}
//	
//	/*
//	 * takes a (incomplete) set of hazard paths, interprets them as a single paths and updates
//	 */
//	public void addHazardSet(List<Map<List<List<Byte>>, int[]>> samples, NondeterministicAction[] actionIDs, boolean hazard) {
//		for (Map<List<List<Byte>>, int[]> sample : samples) {
//			Map<List<List<Byte>>, Map<List<Integer>, Integer>> path = new HashMap<>();
//			
//			
//			for (List<List<Byte>> state : sample.keySet()) {
//				this.addState(state);
//			}
//			
//			for (List<List<Byte>> state : sample.keySet()) {
//				int[] acts = sample.get(state);
//				System.out.print(state);
//				System.out.print(": ");
//				
//				Map<List<Integer>, Integer> stateActions = new HashMap<>();
//				for (int i = 0; i < acts.length; i++) {
//					System.out.print(acts[i]);
//					System.out.print(", ");
//					if (acts[i] > 0) {
//						stateActions.put(actionIDs[i].getIds(), acts[i]);
//					}
//				}
//				System.out.println();
//				if (!stateActions.isEmpty()) {
//					path.put(state, stateActions);
//				}
//			}
//			System.out.println(path);
//			this.collectSingleSample(path, hazard);
//		}
//		this.update(true);
//		
//		
//	}
//	public void addCompleteHazardSet(Map<List<List<Byte>>, int[]> samples) {
//		// TODO Auto-generated method stub
//		
//	}
//	public MonteCarloScheduler determiniseCopy() throws CloneNotSupportedException {
//		// TODO Auto-generated method stub
//		MonteCarloScheduler clone = (MonteCarloScheduler)this.clone();
//		return clone.determinise();
//	}
//	
//	public MonteCarloScheduler clone() throws CloneNotSupportedException {
//		return (MonteCarloScheduler) super.clone();
//	}
//
//	@Override
//	public void addCurrentState(int[] state) {
//		// TODO Auto-generated method stub
//		//this.addState(state);
//		
//	}
//
//	@Override
//	public NdetChoice getChoiceForState(int[] state) {
//		// TODO Auto-generated method stub
//		return null;
//		//return this.getActiveActions(state);
//	}
//}
