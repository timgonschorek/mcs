package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;

public class OptimizerConnector {
	final ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
	final NuSMVCounterExample counterExample;
	
	public OptimizerConnector(NuSMVCounterExample counterExample) {
		this.counterExample = counterExample;
	}
	
	/*
	 * TODO:
	 * - move all the code from Simulate class
	 * - find a better datastructure for the double-array
	 */
	public OptimizationResult startOptimizer() throws ValidationException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException{
		
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		
		// get the dimension of the input and output vectors (#States^2)
		int transitionCount = 0;
		
		
		// get list of all components
		List<Component> componentList = EcoreUtil2.getAllContentsOfType(counterExample.getSamlSystem().getAst(), Component.class);
		
		// get the number of transitions
		for(Component comp : componentList){
			EList<Update> updateListOfCompI = comp.getContent().getUpdate();
			
			for(Update update : updateListOfCompI){
				// count all probAssigns
				transitionCount += EcoreUtil2.getAllContentsOfType(update, ProbabilisticAssignment.class).size();
			}
		}
		

		// initialize p, pv and pl
		// all available props from transition rules
		double p[] = new double[transitionCount];
		// interconnections between props, i.e., which props are within the same probassignments
		int pv[] = new int[transitionCount];
		// 1 for probs that can be changed, 0 for non-changeable
		int pl[] = new int[transitionCount];
		HashMap<ProbabilisticAssignment, Integer> probAssignToIndex = new HashMap<>();
		
		int index = 0;
		int distr = 0;
		
		List<ProbabilisticAssignment> probassigns = Collections.emptyList();
		
		// init p-vectors
		for(Component component : componentList){
			EList<Update> updateListOfCompI = component.getContent().getUpdate();

			// put values in p, pv and pl
			for(int i = 0; i < updateListOfCompI.size(); ++i){
				// get all probAssigns of the Update of one component
				List<ProbabilisticAssignment> PAList = EcoreUtil2.getAllContentsOfType(updateListOfCompI.get(i), ProbabilisticAssignment.class);
				
				distr++;
				for(ProbabilisticAssignment pa : PAList){
					probassigns.addAll(PAList);
					// if more then 1 probabilities are in the list, they are allowed to be changed -> 1
					if(PAList.size() <= 1){
						pl[index] = 0;
					}
					else{
						pl[index] = 1;
					}
					
					// each Transition gets a new distribution
					pv[index] = distr;
					
					// save the index of every ProbabilisticAssignment (for pt)
					probAssignToIndex.put(pa, index);
					try{
						p[index] = pa.getNumericValue().doubleValue();
					}
					catch(NullPointerException e){
						p[index] = 1;				// if a proxy probAssign is reached
					}
					index++;
				}
			}
		}
		System.out.println("####### pl ########");
		String test = "";
		for(int i = 0; i < transitionCount; ++i){
			test += pl[i] + " ";
		}
		System.out.println(test);
		System.out.println("####### pv ########");
		test = "";
		for(int i = 0; i < transitionCount; ++i){
			test += pv[i] + " ";
		}
		System.out.println(test);
		System.out.println("####### p ########");
		test = "";
		for(int i = 0; i < transitionCount; ++i){
			test += p[i] + " ";
		}
		System.out.println(test);
		
		EList<ProbabilisticAssignment> hazard = outputProbAssignsOfHazard(counterExample);
		// TODO: mehrere Pfade!
		int[][] pt = new int[1][hazard.size()];
		index = 0;
		for(ProbabilisticAssignment probAssigns : hazard){
			pt[0][index++] = probAssignToIndex.get(probAssigns);
		}
		
		test = "";
		for(int i = 0; i < pt[0].length; ++i){
			test += pt[0][i] + " ";
		}
		System.out.println(test);
		System.out.println("###############");
		
		/*
		 * 
		 * vector with minimal values. The calculation will not
		 * deliver smaller new values for the ImportanceSampling
		 * 
		 */ 
		double[] pm = new double[transitionCount];
		for (int i=0; i<transitionCount ; i++){
			pm[i]=0.0001;
		}
		
		// ValueParseHelper for parsing the expression to the following state number
//		ValueParseHelper valueParser = new ValueParseHelper();

		
	
				
		
	/*
		int[][] pt = {	{ 0, 2, 10, 2, 	10, 2,	10, 2, 	9}, //Start with zero
	      				{ 0, 2, 10, 2, 	10, 2, 	9, 12, 12},
	      				{ 0, 2, 10, 2, 	9, 12, 12, 12, 12},
	      				{ 0, 2, 9, 12, 12, 12, 12, 12, 12}};
		*/
//		#############################
		ISTO.Init(transitionCount);   	// general dimension for the input and output vectors p, pm, pl, pv and ps
		
		ISTO.setP(p);		// vector with all probabilities from the original model
		ISTO.setPv(pv);		
		ISTO.setPl(pl);
		ISTO.setPm(pm);
		
		ISTO.setPt(pt);
		ISTO.setMaxiter(22);
		ISTO.checkinput();
		ISTO.ExcuteCalculation();
		
		System.out.println(ISTO.getLog());
		return new OptimizationResult(ISTO.getPs(), probassigns);
	}

private static  EList<ProbabilisticAssignment> outputProbAssignsOfHazard(NuSMVCounterExample counterExample) throws ValidationException, SimulatorHistoryToShortException, IncompleteDecisionException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException{
	
	// initialize InterpretedSimulator
	SimulatorHistory simHist = counterExample.getHistory();
	InterpretedSimulator sim = new InterpretedSimulator(counterExample.getSamlSystem());
	sim.setHistory(simHist);
	
	// get the length of the hazard path
	int hazardLength = sim.getHistory().getKnownStates().size();
	
	// get the States of the Hazard path (history did not work as expected)
	List<SimulatorHistoryState> trace = new LinkedList<SimulatorHistoryState>();
	for(int i = hazardLength-1; i >= 0; --i){
		trace.add(sim.getCurrentState());
		if(i == 0){
			break;
		}
		sim.back(1);
	}
	Collections.reverse(trace);
	
	// For control: Output Trace
	String values = "Trace: \n";
	for (SimulatorHistoryState state : trace){
		 Set<Declaration> itDec = state.getNumericStateValues().keySet();
		for(Declaration d : itDec){
			values += "state= " + d.getName() + " value= " +state.getNumericStateValues().get(d) + " -- ";
		}
		values += System.lineSeparator();
	}
	System.out.println(values);
	System.out.println("_________________");

	
	// Safe the used ProbAssigns to set them in pt (HashMap <ProbAssign, index>)
	EList<ProbabilisticAssignment> hazardProbAssigns = new BasicEList<ProbabilisticAssignment>();
	
	// set decision to execute the forward iteration through the hazard path and get the used probabilities
	Decision decision = new Decision();
	DecisionForForwardIteration dffI = new DecisionForForwardIteration();	
	
	// output of the Decision class
	List<Component> actualComponents;
	
	// For each declaration a prob assign needs to be choosen, the chose needs to fit the next State of the Hazard
	HashMap<Declaration, Integer> choice = new HashMap<>();
	
	// iterate through the Hazard path
	for(int i = 0; i < hazardLength-1; ++i){
		
		// init choice with the Declarations and the default choiceValue
		Set<Declaration> itDec = sim.getCurrentState().getNumericStateValues().keySet();
		for(Declaration d : itDec){
			choice.put(d, 0);
		}
		
		// as long as the right combination of used probAssigns is not found it continues
		while(true){
			
			// control output
			String log = "_____ \nChoice: \n";
			Iterator<Integer> iter = choice.values().iterator();
			while(iter.hasNext()){
				log += iter.next() + "\n";
			}
			log += "_____";
			System.out.println(log);
			
			// set the actual choice 
			dffI.setChoice(choice);
			
			// make the decision with the actual choice
			decision = dffI.makeDecision(sim.getActiveUpdates());
			sim.doNext(decision);

			// if the reached state is not the one which is in the hazard path, choice will be adapted by compareStates
			if(!compareStates(sim.getCurrentState(), trace.get(i+1), choice)){
				
				dffI.clearComponentList();
				System.out.println("_-_failed_-_");
				
				// go back, try with new choices
				sim.back(1);
				
			}
			// match 
			else{
				System.out.println("passed");
				break;
			}
		
		}
		
		// reset for next step
		choice.clear();
		
		// get the components, which were active
		actualComponents = dffI.getActualComponent();
		for(Component actualComponent : actualComponents){
			
			// get used Probability
			EObject prob = decision.getComponentAssignments(actualComponent).eContainer();
			
			// add Probabilistic Assignments to assign them later to the index of p[]
			hazardProbAssigns.add((ProbabilisticAssignment) prob);
			
			// just for control - output used probability
			Method m = prob.getClass().getMethod("getNumericValue");
			double probability = ((BigDecimal) m.invoke(prob)).doubleValue();
			System.out.println("Used Probability: " + probability);
		}

		dffI.clearComponentList();
	}
	
	return hazardProbAssigns;	
}

private static boolean compareStates(SimulatorHistoryState state1, SimulatorHistoryState state2, HashMap<Declaration, Integer> choice){
	
	boolean value = true;
	
	Set<Declaration> itDec = state1.getNumericStateValues().keySet();
	int choiceValue = 0;
	
	// iterates through the declarations of the state and compares it with the other state
	System.out.println("Reached State -- Wanted State");
	for(Declaration d : itDec){
		System.out.println(""+d.getName()+ ": " + state1.getNumericStateValues().get(d).intValue() +" -- "+ state2.getNumericStateValues().get(d).intValue());
		
		// if there is no match, another NextStateAssignment has to be choosen in the decision
		if(!(state1.getNumericStateValues().get(d).intValue() == state2.getNumericStateValues().get(d).intValue())){
			
			// chose the next one (just for the first failed comparation
			choiceValue = choice.get(d);
			choice.replace(d, ++choiceValue);
			
			// if one doesn't match, the output is false
			value = false;
		}
	}
		
	return value;
}
}
