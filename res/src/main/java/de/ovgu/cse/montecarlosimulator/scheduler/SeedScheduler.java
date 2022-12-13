package de.ovgu.cse.montecarlosimulator.scheduler;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.Map.Entry;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import org.apache.commons.math3.util.Pair;
import org.eclipse.xtext.EcoreUtil2;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.NonDetPathInfo;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.saml.impl.ComponentImpl;
import de.ovgu.cse.vecs.saml.saml.impl.NondeterministicAssignmentImpl;
import de.ovgu.cse.vecs.saml.saml.impl.VariableImpl;

public class SeedScheduler implements IOracle {

	private HashMap<String, INdetChoice> stateChoiceMap = new HashMap<String, INdetChoice>(); 
	private double history =0.5, greed = 0.5;
	private SamlSystem system;
	private SMTInterpolConnector con;
	private List<VariableImpl> variables;
	private ProbabilisticAssignmentRetriever retriever;
	private StringBuilder debug;

	private SeedScheduler() {

	}

	public SeedScheduler(SamlSystem system, String pathsfilePath, boolean allHazard, boolean preTrain, StringBuilder debug) throws IOException {
		createNewSeedScheduler(system, pathsfilePath, 0.5, 0.5, allHazard, preTrain, debug);
	}

	public SeedScheduler(String paths, double history, double greed, boolean allHazard, boolean preTrain, StringBuilder debug) {
		ArrayList<NonDetPathInfo> _paths = NonDetPathInfo.createPathsFromJson(paths);
		this.addStatesFromPaths(_paths);
		if (preTrain) {
			this._UpdateScheduler(_paths, allHazard);
		}
		this.greed = greed;
		this.history = history;
		this.debug = debug;
	}

	/**
	 * adds state to scheduler if the state doesn't already exist. Grabs **ALL** nondeterministic actions that are possible in the state.
	 *
	 * @param shortState hashstring identifying the state
	 */
	@Override
	public void addCurrentState(String shortState) {
		this.debug.append("adding state " + shortState + "\n");
		if (!stateChoiceMap.containsKey(shortState)) {
			this.debug.append("State does not exist yet\n");
			//System.out.println("new state: " + shortState);
			//some sort of reset needs to happen for this to work. There is probably a more elegant solution.
			//this.con = new SMTInterpolConnector(system, retriever.getProbID());
			ArrayList<ArrayList<Integer>> nondetActions = con.retrieveNondetActionsForState(stateStringToState(shortState, this.variables));
			if (nondetActions.isEmpty() || nondetActions.get(0).isEmpty()) {
				//Problem ist das empty raus kommt obwohl empty nicht rauskommen sollte oder rausgeht
				//	System.out.println("empty action: " + nondetActions + "for state: " + shortState);
				this.debug.append("empty actions for state\n");
				System.out.println("No choice for state " + shortState);
			} else {
				this.debug.append("adding actions: " + nondetActions + " to state\n");
				this.stateChoiceMap.put(shortState, new NdetChoiceProblImpl(nondetActions));
			}
			//System.out.println("state: " + shortState + " actions: " + nondetActions);
		} else {
			this.debug.append("state already exists\n");
		}
	}

	@Override
	public INdetChoice getChoiceForState(String state) {
		return this.stateChoiceMap.get(state);
	}

	public static String stateToString(HashMap<String, Integer> state, List<VariableImpl> variables, List<ComponentImpl> components) {
		String stateHash = "";

		for (VariableImpl var : variables) {
			String fqn = SamlAstHelper.getFQN(var);
			stateHash += state.get(fqn);
			stateHash += ";";
		}

		return stateHash.substring(0, stateHash.length() - 1);
	}

	public static HashMap<String, Integer> stateStringToState(String stateString, List<VariableImpl> variables){
		HashMap<String, Integer> state = new HashMap<>();

		String[] splits = stateString.split(";");

		for (int i = 0; i < splits.length; i++){
			state.put(SamlAstHelper.getFQN(variables.get(i)), Integer.parseInt(splits[i]));
		}
		return state;
	}


	/**
	 *
	 * @param system	current SamlSystem to perform the analysis on
	 * @param pathsfilePath
	 * @return
	 * @throws FileNotFoundException
	 */
	//	@Deprecated
	//	public static SeedScheduler createNewSeedScheduler(SamlSystem system, String pathsfilePath) throws FileNotFoundException {
	//		return SeedScheduler.createNewSeedScheduler(system, pathsfilePath, 0.5, 0.5);
	//	}


	/**
	 *
	 * @param paths Json string containing the training paths depicting the nondet paths
	 * @param history weight of history against new training values
	 * @param greed weight of best new values against rest for training
	 * @return
	 */
	public static SeedScheduler createSchedulerFromPaths(String paths, double history, double greed, boolean preTrain) {
		SeedScheduler sched = new SeedScheduler();
		ArrayList<NonDetPathInfo> _paths = NonDetPathInfo.createPathsFromJson(paths);
		sched.addStatesFromPaths(_paths);
		if (preTrain) {
			sched._UpdateScheduler(_paths, true);
		}
		sched.greed = greed;
		sched.history = history;
		return sched;
	}

	/***
	 * Constructs a new scheduler for the system based on the provided paths and updates the scheduler according to the paths.
	 * @param system SamlSystem that the scheduler is for
	 * @param pathsString path to the file containing paths that were calculated for importance sampling
	 * @param history history parameter for calculations
	 * @param greed greed parameter for calculations
	 * @throws IOException
	 */
	public void createNewSeedScheduler(SamlSystem system, String pathsString, double history, double greed, boolean allHazard, boolean preTrain, StringBuilder debug) throws IOException {

		//TODO: debug this shit
		// issue: choices end up being [] instead of not existing at all or other solution
		//Setup
		this.debug = debug;
		this.system = system;
		ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(system);
		retriever.retrieveProbabilisticAssignments();
		retriever.retrieveNondeterministicAssignments();
		this.retriever = retriever;
		this.con = new SMTInterpolConnector(system, retriever.getProbID());
		Gson gson = new GsonBuilder().create();
		JsonReader json = new JsonReader(new FileReader(pathsString));
		JsonPathGenResult paths = gson.fromJson(json, JsonPathGenResult.class);
		ISamplePathGenerator pathLoader = new LoadPaths(pathsString);
		List<int[]> pathsAsProbAssignmentCount = pathLoader.getSamplePaths(system, system, retriever.getProbID(), null, false);
		List<BigDecimal> probabilities = retriever.getProbabilities();
		ArrayList<NonDetPathInfo> pathsAsNonDetPathInfo = new ArrayList<>();
		HashMap<HashMap<String, Integer>, HashMap<Integer, Integer>> actionMap = new HashMap<HashMap<String,Integer>, HashMap<Integer, Integer>>();


		//System.out.println(paths.getPaths().toString());
		//Collection of all components and variables of the system
		ArrayList<Integer> componentChoiceNums = new ArrayList<>();
		List<ComponentImpl> listOfComponents = EcoreUtil2.getAllContentsOfType(system.getAst(), ComponentImpl.class);
		listOfComponents.removeIf(p -> p.eIsProxy());
		List<NondeterministicAssignmentImpl> listOfChoices = EcoreUtil2.getAllContentsOfType(system.getAst(), NondeterministicAssignmentImpl.class);
		listOfChoices.removeIf(p -> p.eIsProxy());
		listOfChoices.removeIf(p -> p.isIgnored());
		for (NondeterministicAssignmentImpl choice : listOfChoices) {
			for (ComponentImpl component : listOfComponents) {
				if (EcoreUtil2.isAncestor(component, choice)) {
					componentChoiceNums.add(listOfComponents.indexOf(component));
					break;
				}
			}
		}

		//should be order that it appears in the model
		List<VariableImpl> listOfVariables = EcoreUtil2.getAllContentsOfType(system.getAst(), VariableImpl.class);
		listOfVariables.removeIf(p -> p.eIsProxy());
		this.variables = listOfVariables;

		//transforms long name of states to shortened version and puts them into NonDetPathInfo
		for (int i = 0; i < paths.getPaths().size(); i++){
			this.debug.append("calculating nondets for path " + paths.getPaths().get(i) + "\n");
			int[] pathAsProbAssignmentCount = pathsAsProbAssignmentCount.get(i);
			HashMap<String, HashMap<Integer, String>> pathAsGenResult = paths.getPaths().get(i);
			BigDecimal probabilty = PathHelper.calcPathWeight(pathAsProbAssignmentCount, probabilities);
			HashMap<HashMap<String, Integer>, ArrayList<ArrayList<Integer>>> choicesWithLongState = con.retrieveNondets(pathAsGenResult);
			HashMap<String, ArrayList<ArrayList<Integer>>> choicesWithShortState = new HashMap<>();
			for (Entry<HashMap<String, Integer>, ArrayList<ArrayList<Integer>>> item : choicesWithLongState.entrySet()) {
				ArrayList<ArrayList<Integer>> actions = con.retrieveNondetActionsForState(item.getKey());
				choicesWithShortState.put(stateToString(item.getKey(), listOfVariables, listOfComponents), actions);
				this.debug.append("put state " + stateToString(item.getKey(), listOfVariables, listOfComponents) + " with actions " + actions + "\n");
			}
			//choicesWithLongState.forEach((k,v) -> {choicesWithShortState.put(stateToString(k,listOfVariables,listOfComponents), v);});
			//System.out.println("long:  " + choicesWithLongState);
			//System.out.println("short: " + choicesWithShortState);
			//System.out.println(pathAsGenResult.toString());
			NonDetPathInfo path = new NonDetPathInfo(probabilty, choicesWithShortState);
			path.setOriginalPath(choicesWithLongState.toString());
			//System.out.println(path);
			pathsAsNonDetPathInfo.add(path);

		}
		//System.out.println(pathsAsNonDetPathInfo.toString());
		this.addStatesFromPaths(pathsAsNonDetPathInfo);
		this.greed = greed;
		this.history = history;

		//updates internal map according to paths
		if (preTrain) {
			this.stateChoiceMap = this._UpdateScheduler(pathsAsNonDetPathInfo, allHazard).stateChoiceMap;
		}

	}

	@Override
	public String toString() {
		String ret = "";

		for (Entry<String, INdetChoice> stateChoice : stateChoiceMap.entrySet()) {
			ret += stateChoice.toString() + "|";
		}
		ret = ret.substring(0, ret.length()-1);
		return ret;
	}



	private SeedScheduler _UpdateScheduler(List<String> paths, boolean json, boolean allHazard, boolean preTrain) {
		ArrayList<NonDetPathInfo> _paths = new ArrayList<>();
		for (String path : paths) {
			_paths.add(NonDetPathInfo.createPathInfo(path,json));
		}
		System.out.println(_paths);
		if (preTrain) {
			return this._UpdateScheduler( _paths, allHazard);
		} else {
			return this;
		}
	}

	/**
	 * adds all states from a path to the scheduler via {@link #addCurrentState(String) addCurrentState}
	 * 
	 * @param paths paths to add
	 */
	private void addStatesFromPaths(ArrayList<NonDetPathInfo> paths) {
		HashMap<String, ArrayList<ArrayList<Integer>>> pathChoices = new HashMap<>();
		for (NonDetPathInfo path : paths) {
			//System.out.println(path);
			//System.out.println(path.getOriginalPath());
			for (String state: path.getTakenChoices().keySet()){
				//System.out.println(state + "=>" + path.getTakenChoices().get(state));
				this.addCurrentState(state);
				//				if (this.stateChoiceMap.get(key).)
			}
		}

	}

	private SeedScheduler _UpdateScheduler(ArrayList<NonDetPathInfo> paths, boolean allHazard) {

		//System.out.println(this.stateChoiceMap);

		HashMap<String, HashMap<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>>> weightedRewards = new HashMap<String, HashMap<ArrayList<Integer>,Pair<BigDecimal,BigDecimal>>>();

		for (NonDetPathInfo path :paths) {
			for (String state : path.getTakenChoices().keySet()) {
				this.addCurrentState(state);
			}
		}

		for (String key : this.stateChoiceMap.keySet()) {
			weightedRewards.put(key, new HashMap<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>>());
			//System.out.println("key: " + key +"\nchoice: " + this.stateChoiceMap.get(key).getWholeChoice());
			for (Pair<BigDecimal, ArrayList<Integer>> choice : this.stateChoiceMap.get(key).getWholeChoice()) {
				Collections.sort(choice.getSecond());
				weightedRewards.get(key).put(choice.getSecond(), new Pair<BigDecimal, BigDecimal>(BigDecimal.ZERO, BigDecimal.ZERO));
			}
			//System.out.println(weightedRewards.get(key));
		}

		BigDecimal probSum = BigDecimal.ZERO;
		for (NonDetPathInfo path : paths) {
			probSum = probSum.add(path.getProbability());
		}
		int exceptioncounter = 0;
		//Reward calculation
		for (NonDetPathInfo path : paths) {
			for (Entry<String, ArrayList<ArrayList<Integer>>> entry : path.getTakenChoices().entrySet()) {
				this.debug.append("calculating rewards for state " + entry.getKey() + " with choices " + entry.getValue() + "\n");
				if (entry == null || entry.getValue().isEmpty() ) {
					continue;
				}
				for (ArrayList<Integer> choices : entry.getValue()) {
					//					if (choices == null ) {
					//						continue;
					//					}
					Collections.sort(choices);
					//NullpointerException from get(choices) -> reward == null -> investigate - could be that it's just a wholly deterministic/probabilistic choice?
					//					System.out.println(entry.getKey() + " is in rewards: " + weightedRewards.get(entry.getKey()));
					// choice is in path, but not in stateChoiceMap
					try {
						weightedRewards.get(entry.getKey()).get(choices);
					} catch( NullPointerException e){
						exceptioncounter += 1;
						System.out.println("Nullpointerexception " + exceptioncounter);
						System.out.println(entry.getKey());
						System.out.println(this.stateChoiceMap.get(entry.getKey())); //no hit in stateChoiceMap
						this.debug.append(e.getStackTrace());
						this.debug.append("path: " + path.toString() + "\n");
						this.debug.append("state: " + entry.toString() + "\n");
						this.debug.append("choice: " + choices.toString() + "\n");
						//System.out.println(this.debug.toString());
						System.exit(1);
					}
					HashMap<ArrayList<Integer>,Pair<BigDecimal,BigDecimal>> reward = weightedRewards.get(entry.getKey());
					//System.out.println(choices);
					//System.out.println(entry);
					if (reward == null || Objects.isNull(choices) || !reward.containsKey(choices)){
						System.out.println(entry);
						System.out.println(reward);

					}
					Pair<BigDecimal, BigDecimal> currentReward = reward.get(choices);
					if (allHazard) {
						if (path.getProbability().compareTo(BigDecimal.ZERO) >= 1) {
							{
								BigDecimal normedReward = BigDecimal.ZERO;
								try {
									normedReward = path.getProbability().multiply(BigDecimal.ONE.divide(probSum,MathContext.UNLIMITED));
								} catch (ArithmeticException e) {
									normedReward = path.getProbability().multiply(BigDecimal.ONE.divide(probSum,MathContext.DECIMAL128));
								}
								//stuff breaks here
								weightedRewards.get(entry.getKey()).replace(choices, new Pair<BigDecimal, BigDecimal>(currentReward.getFirst().add(normedReward), currentReward.getSecond()));
							}
						} else {
							if (weightedRewards.get(entry.getKey()).get(choices).getSecond().compareTo(BigDecimal.ZERO) <= 0) {
								BigDecimal normedReward = BigDecimal.ZERO;
								try {
									normedReward = path.getProbability().multiply(BigDecimal.ONE.divide(probSum,MathContext.UNLIMITED));
								} catch (ArithmeticException e) {
									normedReward = path.getProbability().multiply(BigDecimal.ONE.divide(probSum,MathContext.DECIMAL128));
								}
								weightedRewards.get(entry.getKey()).replace(choices, new Pair<BigDecimal, BigDecimal>(currentReward.getFirst(),currentReward.getSecond().add(normedReward)));
							}
						}
					} else {
						if (path.getProbability().compareTo(BigDecimal.ZERO) >= 1) {
							weightedRewards.get(entry.getKey()).replace(choices, new Pair<BigDecimal, BigDecimal>(currentReward.getFirst().add(BigDecimal.ONE), currentReward.getSecond()));
						} else {
							weightedRewards.get(entry.getKey()).replace(choices, new Pair<BigDecimal, BigDecimal>(currentReward.getFirst(),currentReward.getSecond().add(BigDecimal.ONE)));
						}
					}
				}
			}
		}

		//System.out.println("weighted Rewards " +  weightedRewards);


		HashMap<String, HashMap<ArrayList<Integer>, BigDecimal>> weightedQuality = new HashMap<>();

		//Quality calculation
		for (Entry<String,HashMap<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>>> weightedRewardEntry : weightedRewards.entrySet()) {
			weightedQuality.put(weightedRewardEntry.getKey(), new HashMap<>());
			BigDecimal positiveRewardSum = BigDecimal.ZERO;
			if (allHazard) {
				for (Entry<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>> actionReward : weightedRewardEntry.getValue().entrySet()) {
					positiveRewardSum = positiveRewardSum.add(actionReward.getValue().getFirst());
				}
			}
			//System.out.println(positiveRewardSum);
			for (Entry<ArrayList<Integer>, Pair<BigDecimal, BigDecimal>> actionReward : weightedRewardEntry.getValue().entrySet()) {
				if (actionReward.getValue().getFirst().add(actionReward.getValue().getSecond()).compareTo(BigDecimal.ZERO) > 0) { //prevention of divison by 0 cases
					if (allHazard) {
						BigDecimal quality = BigDecimal.ZERO;
						try {
							quality = actionReward.getValue().getFirst().divide(positiveRewardSum, MathContext.UNLIMITED);
						} catch (ArithmeticException e) {
							quality = actionReward.getValue().getFirst().divide(positiveRewardSum, RoundingMode.HALF_UP);
							if (quality.compareTo(BigDecimal.ZERO) > 0) {
								System.out.println("Rounding resulted in zero quality for state/choice " + actionReward.getKey());
						}
						}
						weightedQuality.get(weightedRewardEntry.getKey()).put(actionReward.getKey(), quality);
					} else {
						BigDecimal quality = actionReward.getValue().getFirst().divide(actionReward.getValue().getFirst().add(actionReward.getValue().getSecond()));
						weightedQuality.get(weightedRewardEntry.getKey()).put(actionReward.getKey(), quality);
					}
				} else {
					if (allHazard) { // treat special case where hazard paths don't cover all nondet actions of a state
						weightedQuality.get(weightedRewardEntry.getKey()).put(actionReward.getKey(), BigDecimal.ZERO);
					} else { // general case if divison by 0 would happen
						weightedQuality.get(weightedRewardEntry.getKey()).put(actionReward.getKey(), BigDecimal.ONE);
					}
				}
			}
		}
		//System.out.println("weighted quality: " + weightedQuality);

		//Sigma Calculation
		for (Entry<String, INdetChoice> entry : this.stateChoiceMap.entrySet()) {
			HashMap<ArrayList<Integer>, BigDecimal> quality= weightedQuality.get(entry.getKey());
			ArrayList<Pair<BigDecimal, ArrayList<Integer>>> currentChoice = entry.getValue().getWholeChoice();
			ArrayList<Pair<BigDecimal, ArrayList<Integer>>> newChoice = new ArrayList<>();

			ArrayList<Integer> highestQuality = new ArrayList<>();
			BigDecimal highestQualityValue = BigDecimal.ZERO;
			BigDecimal qualitySum = BigDecimal.ZERO;
			for (Entry<ArrayList<Integer>, BigDecimal> qualityPart : quality.entrySet()) {
				if (qualityPart.getValue().compareTo(highestQualityValue) >= 0) {
					highestQuality = qualityPart.getKey();
					highestQualityValue = qualityPart.getValue();
				}
				System.out.println("Adding " + qualityPart.getValue() + " to qsum " + qualitySum);
				qualitySum = qualitySum.add(qualityPart.getValue());
			}
			System.out.println("qsum: " + qualitySum);
			System.out.println("allHazard: " + allHazard);
			for (Pair<BigDecimal, ArrayList<Integer>> choicePart : currentChoice) {
				System.out.println("sigma");
				//System.out.println(choicePart);
				System.out.println(choicePart.getFirst());
				BigDecimal newSigma = choicePart.getSecond().equals(highestQuality) ? new BigDecimal(1d-greed) : BigDecimal.ZERO; //I(a=a*)(1-e) 
				System.out.println(newSigma);
				newSigma = newSigma.add((quality.get(choicePart.getSecond()).divide(qualitySum, RoundingMode.HALF_EVEN)).multiply(new BigDecimal(greed))); //e(q_a/sum(q))
				System.out.println(newSigma);
				newSigma = newSigma.multiply(new BigDecimal(1d - history)).add(choicePart.getFirst().multiply(new BigDecimal(history))); // sigma_old*h + (1-h)*sigma_new
				System.out.println(newSigma);
				newChoice.add(new Pair<BigDecimal, ArrayList<Integer>>(newSigma, choicePart.getSecond()));
			}
			this.stateChoiceMap.replace(entry.getKey(), new NdetChoiceProblImpl(newChoice));
		}


		//System.out.println(this);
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
		retVal.stateChoiceMap = (HashMap<String, INdetChoice>) this.stateChoiceMap.clone();
		retVal.debug = this.debug;
		return retVal;
	}

	@Override
	public IOracle updateOracle(String paths, boolean allHazard) {
		return this.makeCopy().updateScheduler(paths, allHazard);
	}

	public SeedScheduler updateScheduler(String jsonPaths, boolean allHazard) {
		SeedScheduler sched = this.makeCopy();
		sched = sched._UpdateScheduler(NonDetPathInfo.createPathsFromJson(jsonPaths), allHazard);
		return sched;
	}

	//TODO: update Calculations
	//TODO: collection of results
}
