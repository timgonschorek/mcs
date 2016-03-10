package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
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
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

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
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;

public class OptimizerConnector {
	final ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
	final NuSMVCounterExample counterExample;
	
	// all available probabilities from transition rules
	private double p[] = null;
	// interconnections between probabilities, i.e., which props are within the same probAssignments
	private int pv[] = null;
	// 1 for probs that can be changed, 0 for non-changeable
	private int pl[] = null;
	
	// list of all components
	private List<Component> componentList = null;
	
	// For each declaration a prob assign needs to be choosen, the chose needs to fit the next State of the Hazard
	HashMap<Component, Integer> choice = null;
	// 
	private List<ProbabilisticAssignment> probassigns = null;
	
	// saves the probabilisticAssignments and the corresponding index to the probability in p
	private HashMap<ProbabilisticAssignment, Integer> probAssignToIndex = null;
	
	// get the number of transitions
	private int transitionCount = 0;
	
	/**
	 * initialize the p vectors 
	 * @param counterExample
	*/
	public OptimizerConnector(NuSMVCounterExample counterExample) {
		this.counterExample = counterExample;
		componentList = EcoreUtil2.getAllContentsOfType(counterExample.getSamlSystem().getAst(), Component.class);
		probassigns = new ArrayList<>();
		probAssignToIndex = new HashMap<>();
		choice = new HashMap<>();
		
		transitionCount = countTransitions();
		
		// initialize p, pv and pl
		p = new double[transitionCount];
		pv = new int[transitionCount];
		pl = new int[transitionCount];
		
		// init p-vectors
		initPvectors();
	}
	
	public HashMap<ProbabilisticAssignment, Integer> getProbAssignToIndex(){
		if(this.probAssignToIndex == null){
			throw new IllegalArgumentException("Start Optimizer first!");
		}
		return this.probAssignToIndex;
	}
	
	public double[] getP(){
		return this.p;
	}
	
	public int[] getPv(){
		return this.pv;
	}
	
	public int[] getPl(){
		return this.pl;
	}
	
	public List<Component> getComponentList(){
		return componentList;
	}
	
	public int getTransitionCount(){
		return transitionCount;
	}
	

	/**
	 * starts the optimizer with the needed parameters, the pm value has to be adjust,
	 * if the lowest probability is lower then this bound
	 * @param startAt - if the first two states are identically (Elbtunnel Model) 
	 * startAt has to be two, else it should be one
	 * @return a class which contains the optimization result and the the probAssignToIndex Hashmap
	 */
	public OptimizationResult startOptimizer(){
		
		System.out.println("####### pl ########");
		String test = "";
		for(int i = 0; i < transitionCount; ++i)
		{
			test += pl[i] + " ";
		}
		System.out.println(test);
		System.out.println("####### pv ########");
		test = "";
		for(int i = 0; i < transitionCount; ++i)
		{
			test += pv[i] + " ";
		}
		System.out.println(test);
		System.out.println("####### p ########");
		test = "";
		for(int i = 0; i < transitionCount; ++i)
		{
			test += p[i] + " ";
		}
		System.out.println(test);
		
		EList<ProbabilisticAssignment> hazard = getProbAssignsOfHazard();
		// TODO: mehrere Pfade!
		int[][] pt = new int[1][hazard.size()];
		int index = 0;
		for(ProbabilisticAssignment probAssigns : hazard)
		{
			pt[0][index++] = probAssignToIndex.get(probAssigns);
		}
		
		test = "";
		for(int i = 0; i < pt[0].length; ++i)
		{
			test += pt[0][i] + " ";
		}
		System.out.println(test);
		System.out.println("###############");
		
		
		// vector with minimal values. The calculation will not
		// deliver smaller new values for the ImportanceSampling

		double[] pm = new double[transitionCount];
		for (int i=0; i<transitionCount ; i++)
		{
			pm[i]=0.000001;
		}

		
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
		return new OptimizationResult(ISTO.getPs(), probAssignToIndex);
	}
	
	/**
	 * counts the transitions (number of probabilisticAssignment out of every Update) if there are more then one,
	 * it is checked, if there is a probAssign with a doubleValue of 0.0 (which the Optimizer can't handle if it's used)
	 * In addition it is checked, if there is a "isIgnored", they are only counted, if they are the only ones 
	 * @return number of transitions
	 */
	private int countTransitions(){
		
		int transitionCount = 0;
		for(Component comp : componentList)
		{
			EList<Update> updateListOfCompI = comp.getContent().getUpdate();
			
			for(Update update : updateListOfCompI)
			{
				// count all probAssigns (if they are ignored they only get counted, if they are the only one)
//				transitionCount += EcoreUtil2.getAllContentsOfType(update, ProbabilisticAssignment.class).size();
				List<ProbabilisticAssignment> probAssignsOfUpdate = EcoreUtil2.getAllContentsOfType(update, ProbabilisticAssignment.class);
				if(probAssignsOfUpdate.size() > 1)
				{
					for(ProbabilisticAssignment pa : probAssignsOfUpdate)
					{
						if(!pa.isIgnored() && pa.getNumericValue().doubleValue() != 0.0) //TODO: 0.0 rauslassen?
						{ 
							transitionCount++;
							probassigns.add(pa);
						}
					}
				}
				else
				{
					probassigns.add(probAssignsOfUpdate.get(0));
					transitionCount++;
				}
			}
		}
		return transitionCount;
	}
	
	/**
	 * Sets the p vectors:
	 * P holds the probabilities of every update of the model
	 * pv holds the distributions of every probability (probabilities of one update are in one distribution)
	 * pl holds the 
	 */
	private void initPvectors(){
		int index = 0;
		int distr = 0;
		
		for(Component component : componentList)
		{
			EList<Update> updateListOfCompI = component.getContent().getUpdate();

			// put values in p, pv and pl
			for(int i = 0; i < updateListOfCompI.size(); ++i)
			{
				// get all probAssigns of the Update of one component
				List<ProbabilisticAssignment> PAList = EcoreUtil2.getAllContentsOfType(updateListOfCompI.get(i), ProbabilisticAssignment.class);
				distr++;

				// delete the "isIgnored" if it is not the only one
				List<ProbabilisticAssignment> filteredPAList = new ArrayList<>();
				if(PAList.size() >= 2){
					for(ProbabilisticAssignment tempPa : PAList)
					{
						if(!tempPa.isIgnored())
						{
							filteredPAList.add(tempPa);
						}
					}
				}
				else{
					filteredPAList = PAList;
				}
				
				for(ProbabilisticAssignment pa : filteredPAList)
				{
				
					// if more then 1 probabilities are in the list, they are allowed to be changed -> 1
					if(filteredPAList.size() == 1)
					{
						pl[index] = 0;
						
						// each Transition gets a new distribution
						pv[index] = distr;
						
						if(pa.isIgnored())
						{
							p[index] = 1.0;
						}
						else
						{
							p[index] = pa.getNumericValue().doubleValue();
						}
						
						// save the index of every ProbabilisticAssignment (for pt)
						probAssignToIndex.put(pa, index);
						
						index++;
						
					}
					// except it is ignored
					else
					{
						if(pa.getNumericValue().doubleValue() == 0.0)
						{
							throw new IllegalArgumentException("Has Probs with 0.0: " + NodeModelUtils.getTokenText(NodeModelUtils.getNode(updateListOfCompI.get(i))) + " i: " + i);
						}
							
						pl[index] = 1;
						
						// each Transition gets a new distribution
						pv[index] = distr;
						
						// put the probabilities
						p[index] = pa.getNumericValue().doubleValue();
						
						// save the index of every ProbabilisticAssignment (for pt)
						probAssignToIndex.put(pa, index);
						
						index++;
					}
				}
			}
		}
	}
	
	
	/**
	 * The simulator starts at the last position, to get the trace it goes backwards through 
	 * the states (sim.back(1)) 
	 * It is checked, if there is a doublicated first state, if yes
	 * it is removed.
	 * @param sim
	 * @return trace of hazard path
	 */
	private List<SimulatorHistoryState> getTrace(InterpretedSimulator sim){
			
		List<SimulatorHistoryState> trace = new LinkedList<SimulatorHistoryState>();
		int hazardLength = sim.getHistory().getKnownStates().size();
		
		SimulatorHistoryState tempState = null;
		
		for(int i = hazardLength-1; i >= 0; --i)
		{
			trace.add(sim.getCurrentState());
			
			if(i == 1){
				tempState = sim.getCurrentState();
			}
			
			if(i == 0)
			{
				break;
			}
			try {
				sim.back(1);
			} catch (SimulatorHistoryToShortException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		Collections.reverse(trace);
		
		// init choice with the Components and the default choiceValue
		Set<Component> itComp = sim.getActiveUpdates().keySet();
		for(Component c : itComp)
		{
			choice.put(c, 0);
		}
		
		// check if the first 2 states are identical -> if yes one is removed and the original simulator 
		// goes back one step less
		if(compareStates(trace.get(0), tempState)){
			trace.remove(0);
		}

		choice.clear();
		
		//###############################################################################################
				// For control: Output Trace
				int index = 0;
				String values = "Trace: " + System.lineSeparator();
				values += "declaration = value" + System.lineSeparator();
				for (SimulatorHistoryState state : trace)
				{
					values += "State "+ index + ":" + System.lineSeparator();
					Set<Declaration> itDec = state.getNumericStateValues().keySet();
					for(Declaration d : itDec)
					{
						values += d.getName() + " = " +state.getNumericStateValues().get(d) + System.lineSeparator();
					}
					values += System.lineSeparator();
					index++;
				}
				System.out.println(values);
				try 
				{
					FileWriter writer = new FileWriter("Trace.txt");
					writer.write(values);
					writer.close();
					
				} 
				catch (IOException e) 
				{
					// Auto-generated catch block
					e.printStackTrace();
				}
				System.out.println("_________________");
		//###############################################################################################
				
		return trace;
	}
	
	/**
	 * uses a DecisionStrategy to iterate forward through the trace to get the used probabilities
	 * {@link #compareStates(SimulatorHistoryState, SimulatorHistoryState, HashMap)} is used 
	 * for the adjustment of the used NextStateAssignments in the DecisionStrategy and to compare states
	 * @param startAt
	 * @return EList of probabilisticAssignment which were used in the hazard path
	 */
	private EList<ProbabilisticAssignment> getProbAssignsOfHazard(){

		// initialize InterpretedSimulator
		SimulatorHistory simHist = counterExample.getHistory();
		
		for(SimulatorHistoryState simh : simHist.getKnownStates()){
			Set<Declaration> itDec = simh.getNumericStateValues().keySet();
			for(Declaration d : itDec)
			{
				System.out.println(d.getName() + " = " +simh.getNumericStateValues().get(d) + System.lineSeparator());
			}
		}
		
		InterpretedSimulator sim = null;
		try {
			sim = new InterpretedSimulator(counterExample.getSamlSystem());
		} catch (ValidationException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		sim.setHistory(simHist);
		
		// get the States of the Hazard path (history did not work as expected)
		List<SimulatorHistoryState> trace = getTrace(sim);
		
		// get the length of the hazard path
		//int hazardLength = sim.getHistory().getKnownStates().size();
		int hazardLength = trace.size();
		
		// Safe the used ProbAssigns to set them in pt (HashMap <ProbAssign, index>)
		EList<ProbabilisticAssignment> hazardProbAssigns = new BasicEList<ProbabilisticAssignment>();
		
		// set decision to execute the forward iteration through the hazard path and get the used probabilities
		Decision decision = new Decision();
		DecisionForForwardIteration dffI = new DecisionForForwardIteration();	
		
		// output of the Decision class
		List<Component> actualComponents;

		// iterate through the Hazard path
		for(int i = 0; i < hazardLength - 1; ++i)
		{
			
			// init choice with the Components and the default choiceValue
			Set<Component> itComp = sim.getActiveUpdates().keySet();
			System.out.println("size: " + itComp.size());
			for(Component c : itComp)
			{
				choice.put(c, 0);
			}
			
			// as long as the right combination of used probAssigns is not found it continues
			while(true)
			{
				
				// control output (choices)
				String log = "_____ \nChoice: \n";
				Iterator<Integer> iter = choice.values().iterator();
				while(iter.hasNext())
				{
					log += iter.next() + "\n";
				}
				log += "_____";
				System.out.println(log);
				
				// set the actual choice 
				dffI.setChoice(choice);
				
				// make the decision with the actual choice
				decision = dffI.makeDecision(sim.getActiveUpdates());
				try {
					sim.doNext(decision);
				} catch (IncompleteDecisionException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				// if the reached state is not the one which is in the hazard path, choice will be adapted by compareStates
				if(!compareStates(sim.getCurrentState(), trace.get(i+1)))
				{
					dffI.clearComponentList();
					System.out.println("_-_failed_-_");
					
					// go back, try with new choices
					try {
						sim.back(1);
					} catch (SimulatorHistoryToShortException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
				// match 
				else
				{
					System.out.println("######### passed ######### State: " + i + " -> " + "next");
					break;
				}
			
			}
			
			// reset for next step
			choice.clear();
			
			// get the components, which were active
			actualComponents = dffI.getActualComponent();
			for(Component actualComponent : actualComponents)
			{	
				// get used Probability
				EObject prob = decision.getComponentAssignments(actualComponent).eContainer();
				
				// add Probabilistic Assignments to assign them later to the index of p[]
				hazardProbAssigns.add((ProbabilisticAssignment) prob);

//###############################################################################################
				// just for control - output used probabilities
				Method isIgnored = null;
				try {
					isIgnored = prob.getClass().getMethod("isIgnored");
				} catch (NoSuchMethodException | SecurityException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				try {
					if((boolean) isIgnored.invoke(prob))
					{
						System.out.println("Used Probability: " + 1.0);
					}
					else
					{
						Method m = prob.getClass().getMethod("getNumericValue");
						double probability = ((BigDecimal) m.invoke(prob)).doubleValue();
						System.out.println("Used Probability: " + probability);
					}
				} catch (IllegalAccessException | IllegalArgumentException
						| InvocationTargetException | NoSuchMethodException
						| SecurityException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
//###############################################################################################

			}

			dffI.clearComponentList();
		}
		
		return hazardProbAssigns;	
	}
	/**
	 * compares the reached state (from simulator) and the wanted state (Hazard) and sets the wanted adaptions 
	 * adaptions -> which nextStateAssignments are used to get in to the next state
	 * @param state1 - actual state in the simulator
	 * @param state2 - wanted state (from the trace)
	 * @param choice - which nextStateAssignment is choosen at the component (needed to iterate forward through the simulator)
	 * @return if the declarations of a state have the same values
	 */
	private boolean compareStates(SimulatorHistoryState state1, SimulatorHistoryState state2){
	
		boolean value = true;
		// iterates through the components and compares the values of the declarations of the component
		System.out.println("Reached State -- Wanted State");
		Set<Component> components = choice.keySet();
		
		for(Component co : components)
		{

			EList<Declaration> declarations = co.getContent().getDeclaration();
		
			for(Declaration d : declarations)
			{
				System.out.println(""+d.getName()+ ": " + state1.getNumericStateValues().get(d).intValue() +" -- "+ state2.getNumericStateValues().get(d).intValue());
			
				// if there is no match, another NextStateAssignment has to be chosen in the decision
				if(!(state1.getNumericStateValues().get(d).intValue() == state2.getNumericStateValues().get(d).intValue()))
				{
					
					// chose the next one (just for the first failed comparation)
					choice.put(co, choice.get(co) + 1);
					
					// if one doesn't match, the output is false
					value = false;
				
					// if there is no match for one decl the others won't be looked at
					break;
				}
			}			
		}
	
		return value;
	}
}