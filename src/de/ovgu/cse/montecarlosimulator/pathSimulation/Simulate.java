package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.TranslationResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.nusmv.NuSMVTranslator;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;


/**
 * 
 * @author Matthias Schildwaechter
 *
 */

public class Simulate {
	public static void main(String[] args) throws InterruptedException, ExecutionException, SamlException, IOException, IncompleteDecisionException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoDecisionStrategyException{
		
//        String filePath = "src/test/testfiles/test-dirk.saml";        
		String filePath = "src/test/testfiles/WhiteBoardExample.saml";

		int Pathlength = 10;
		
		// reads the file Path and parses it to a Saml System
		SamlSystem samlSystem = parseToSamlSystem(filePath);
		
		// write parsed model to .txt
		translateAccModel(samlSystem);
		
		// use nuxmv and bounded model checking
		String result = getHazardPath(samlSystem, Pathlength);
		
		// output-String to BufferedReader		
		StringReader sr = new StringReader(result);
		BufferedReader br = new BufferedReader(sr);
		
		// parses the result of the model check to a "NuSMVResult"
		ParsedNuSMVOutput parsed = new ParsedNuSMVOutput(br, samlSystem);
		ArrayList<NuSMVResult> results = parsed.getResults();
		
		int index = 0;
		NuSMVCounterExample counterExample = null;
		if(results.get(index) instanceof NuSMVCounterExample){
			counterExample = (NuSMVCounterExample) results.get(index);	
		}
		
		
		//##############################################################
		//TESTING
//		System.out.println("component count: " + samlSystem.getAst().getContent().getComponent().size());
//		System.out.println("update count: " + samlSystem.getAst().getContent().getComponent().get(0).getContent().getUpdate().size());
		
		/*try {
			EList<ProbabilisticAssignment> probAssigns = outputHazard(counterExample);
			
			for(int i = 0; i < probAssigns.size() ; ++i){
				System.out.println(probAssigns.get(i).getNumericValue());
			}
			
			
			InterpretedSimulator sim = new InterpretedSimulator(counterExample.getSamlSystem());
			sim.syncHistoryToAst();
			
			//######
			MCDecisionStrategy mcds = new MCDecisionStrategy();
			Decision decision = mcds.makeDecision(sim.getActiveUpdates());
//			sim.doNext(decision);
//			sim.next();
			

			Component component = sim.getAst().getContent().getComponent().get(0);
			
			EObject prob = decision.getComponentAssignments(component).eContainer();
			Method m = prob.getClass().getMethod("getNumericValue");
			double probability = ((BigDecimal) m.invoke(prob)).doubleValue();
			
			System.out.println("Used Probability: " + probability);
			
			System.out.println("current State of the Simulator " + sim.getCurrentState().getNumericStateValues().values().iterator().next());
			//######
			
			// get map with active updates
			java.util.Map<Component, Update> updates = sim.getActiveUpdates();

//			ValueParseHelper.getNumericValue(updateExpr)
			
			for(int i = 0; i < stateCount; ++i){
				
				
				Iterator<Update> UIter = updates.values().iterator();
				System.out.println("size of updates from the actual state: " + updates.values().size());
				
				double[][] pt; 
				// try to output the state which follows on the first probability of the current state
				while(UIter.hasNext()){
//					pt[][] = UIter.next().getAssignments().getNondeterministicAssignment().get(0).getProbabilisticAssignments()
//							.getProbabilisticAssignment().get(0).getNumericValue();
					
					System.out.println("Probability: " + UIter.next().getAssignments().getNondeterministicAssignment()
							.get(0).getProbabilisticAssignments().getProbabilisticAssignment().get(0).getNumericValue());
						
				}
//				sim.next();
				
			}
	
		} catch (ValidationException e) {
			// Auto-generated catch block
			e.printStackTrace();
		} catch (SimulatorHistoryToShortException e) {
			// Auto-generated catch block
			e.printStackTrace();
		}*/
		
		try {
			
			double[] ps = startOptimizer(counterExample);
			
			for(int i=0;i < ps.length;i++) {
				System.out.print(Math.round(10000000*(ps[i]))/10000000.0+" ");
				System.out.print("\n");
			}
			
		} catch (SimulatorHistoryToShortException | NoDecisionStrategyException
				| IncompleteDecisionException e) {
			// Auto-generated catch block
			e.printStackTrace();
		}
		
		
		System.exit(0);
	
	}
	
	
private static  EList<ProbabilisticAssignment> outputProbAssignsOfHazard(NuSMVCounterExample counterExample) throws ValidationException, SimulatorHistoryToShortException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoDecisionStrategyException, IncompleteDecisionException{
	
	SimulatorHistory simulatorHistory = counterExample.getHistory();
	
	// initialize InterpretedSimulator
	InterpretedSimulator sim = new InterpretedSimulator(counterExample.getSamlSystem());
	sim.setHistory(simulatorHistory);
				
	int hazardLength = sim.getHistory().getKnownStates().size();
	
	int[] path = new int[hazardLength];
	// go back to start State
	
	for(int i = hazardLength-1; i > 0; --i){
		path[i] = sim.getCurrentState().getNumericStateValues().values().iterator().next().intValue();
		sim.back(1);
	}
	path[0] = sim.getCurrentState().getNumericStateValues().values().iterator().next().intValue();
	
	

					
	EList<ProbabilisticAssignment> hazardProbAssigns = new BasicEList<ProbabilisticAssignment>();
	EList<Component> components = sim.getAst().getContent().getComponent();
	List<ProbabilisticAssignment> probAssigns;
	
	// set "decision" just to have it, and read the used probabilites
	Decision decision = new Decision();
	DecisionForForwardIteration dffI = new DecisionForForwardIteration();
	
	// Output hazard Path with used Probabilities (backwards)	
	int step = 1;
	int choice = 0;
	Component actualComponent;
	
	System.out.println("State: " + sim.getCurrentState().getNumericStateValues().values().iterator().next().intValue());
	for(int i = 0; i < hazardLength-1; ++i){
		
		// iterates through all possible probAssigns, until the one which leads to the right next state is found
		while(true){
			dffI.setChoice(choice);
			decision = dffI.makeDecision(sim.getActiveUpdates());
			
			sim.doNext(decision);
			
			if(sim.getCurrentState().getNumericStateValues().values().iterator().next().intValue() != path[step]){
				sim.back(1);
				choice++;
			}
			else{
				break;
			}
		
		}
		choice = 0;
		step++;
		
		//TODO: bei mehreren Components wahrscheinlich immer das letzte... -> Problem
		actualComponent = dffI.getActualComponent();
				
		// get used Probability
		EObject prob = decision.getComponentAssignments(actualComponent).eContainer();
		
		// add Probabilistic Assignments to assign them later to the index of p[]
		hazardProbAssigns.add((ProbabilisticAssignment) prob);
		
		// just for control - output used probability
		Method m = prob.getClass().getMethod("getNumericValue");
		double probability = ((BigDecimal) m.invoke(prob)).doubleValue();
		System.out.println("Used Probability: " + probability);
		System.out.println("State: " + sim.getCurrentState().getNumericStateValues().values().iterator().next().intValue());
		
	}
	
	
/*	for(int i = hazardLength - 1; i > 0; --i){

		
		for(Component component : components){
			
			// get the active updates for every component
			Update curUpdate = sim.getActiveUpdates().get(component);
			
			// get all ProbAssigns of the aktive update of "component"
			probAssigns = EcoreUtil2.getAllContentsOfType(curUpdate, ProbabilisticAssignment.class);
			
			// remove proxy 
			for(int ti = 0; ti < probAssigns.size(); ++ti){
				ProbabilisticAssignment temp = probAssigns.get(ti);
				if(temp.isIgnored()){
					probAssigns.remove(ti);
				}
			}
			
			System.out.println("probAssigns.size(): " + probAssigns.size());
			
			
			for(int ti = probAssigns.size()-1; ti >= 0 ; --ti){
				System.out.println("Zugehörige Wahrscheinlichkeiten: " + probAssigns.get(ti).getNumericValue());
				decision.putComponentAssignments(component, probAssigns.get(ti).getNextStateAssignments());	
			} 
//			decision.putComponentAssignments(component, probAssigns.get(0).getNextStateAssignments());
			
			
			
			sim.doNext(decision);
			
			// get used Probability
			EObject prob = decision.getComponentAssignments(sim.getAst().getContent().getComponent().get(0)).eContainer();
			
			// add Probabilistic Assignments to assign them later to the index of p[]
			hazardProbAssigns.add((ProbabilisticAssignment) prob);
			
			// just for control - output used probability
			Method m = prob.getClass().getMethod("getNumericValue");
			double probability = ((BigDecimal) m.invoke(prob)).doubleValue();
			System.out.println("Used Probability: " + probability);
			System.out.println("current State of the Simulator " + sim.getCurrentState().getNumericStateValues().values().iterator().next());
		}
		
		
	}*/
	return hazardProbAssigns;
	
}

private static double[] startOptimizer(NuSMVCounterExample counterExample) throws ValidationException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException{
		
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		
		// get the dimension of the input and output vectors (#States^2)
		int transitionCount = 0;
		
		
		// get list of all components
		EList<Component> componentList = counterExample.getSamlSystem().getAst().getContent().getComponent();
		
		// get the number of transitions
		for(Component comp : componentList){
			EList<Update> updateListOfCompI = comp.getContent().getUpdate();
			
			for(Update update : updateListOfCompI){

				transitionCount += update.getAssignments().getNondeterministicAssignment().get(0)
									.getProbabilisticAssignments().getProbabilisticAssignment().size();
			}
		}
		int n = transitionCount;
		
		// initialize p, pv and pl
		double p[] = new double[n];
		int pv[] = new int[n];
		int pl[] = new int[n];
		HashMap<ProbabilisticAssignment, Integer> probAssignToIndex = new HashMap<>();
		
		int index = 0;
		for(Component component : componentList){
			EList<Update> updateListOfCompI = component.getContent().getUpdate();

			// put values in p, pv and pl
			for(int i = 0; i < updateListOfCompI.size(); ++i){
				EList<ProbabilisticAssignment> PAList = updateListOfCompI.get(i).getAssignments().getNondeterministicAssignment().get(0)
														.getProbabilisticAssignments().getProbabilisticAssignment(); 
				
				for(ProbabilisticAssignment pa : PAList){
					
					// if more then 1 probabilities are in the list, they are allowed to be changed -> 1
					if(PAList.size() <= 1){
						pl[index] = 0;
					}
					else{
						pl[index] = 1;
					}
					
					// each Transition gets a new distribution
					pv[index] = i+1;
					
					// save the index of every ProbabilisticAssignment (for pt)
					probAssignToIndex.put(pa, index);
					p[index++] = pa.getNumericValue().doubleValue();
				}
			}
		}

		System.out.println("###############");
		String test = "";
		for(int i = 0; i < n; ++i){
			test += pl[i] + " ";
		}
		System.out.println(test);
		System.out.println("###############");
		test = "";
		for(int i = 0; i < n; ++i){
			test += pv[i] + " ";
		}
		System.out.println(test);
		System.out.println("###############");
		test = "";
		for(int i = 0; i < n; ++i){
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
		double[] pm = new double[n];
		for (int i=0; i<n ; i++){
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
		ISTO.Init(n);   	// general dimension for the input and output vectors p, pm, pl, pv and ps
		
		ISTO.setP(p);		// vector with all probabilities from the original model
		ISTO.setPv(pv);		
		ISTO.setPl(pl);
		ISTO.setPm(pm);
		
		ISTO.setPt(pt);
		ISTO.setMaxiter(22);
		ISTO.checkinput();
		ISTO.ExcuteCalculation();
		
		System.out.println(ISTO.getLog());
		return ISTO.getPs();
	}
	
	//returns abstract syntax tree of .saml
	private static SamlSystem parseToSamlSystem(String filePath){
		
		SamlParseHelper parseHelper = (SamlParseHelper) SamlParseHelper.getStandaloneInstance();
		try {
			
			SamlSystem samlSystem = parseHelper.parseURI((new File(filePath).toURI()).toString());
			return samlSystem;
			
		} catch (IOException e1) {
			// Auto-generated catch block
			e1.printStackTrace();
		}
		return null;
		
	}
	
	//parses the Saml-System to SMV and writes it to a .smv file
	private static void translateAccModel(SamlSystem samlSystem){     
		
        ModificationStack modifierStack = new ModificationStack( samlSystem, true, NuSMVTranslator.class );
        try {
        	FileWriter writer = new FileWriter("translatedToSMV.smv");
        	modifierStack.performModifications(writer);
        	writer.close();
        	
        } catch (IOException | SamlException e) {
        	// Auto-generated catch block
        	e.printStackTrace();
        }
  
    }
	
	//model check with parameters -> returns the hazard of given length
	private static String getHazardPath(SamlSystem system, int PathLength) throws InterruptedException, ExecutionException, SamlException{

    	//int to string
		String length = "" + PathLength;
		
		String[] options = {"-bmc", "-bmc_length", length};
		
		NuXMVAdaptor ada = new NuXMVAdaptor("C:/Users/Matthias/Desktop/vecs-installer-win64/VECS/lib/nuxmv/nuXmv.exe", options);
		
//		NuSMVAdaptor ada = new NuSMVAdaptor("C:/Users/Matthias/Desktop/vecs-installer-win64/VECS/lib/nusmv/bin/NuSMV.exe", options);
		
		Future<TranslationResult> futureResult = ada.performTranslationAndModelCheck(system);
		String result = futureResult.get().getResult();
		System.out.println(result);
		
		try {
			FileWriter writer = new FileWriter("HazardPath.txt");
			writer.write(result);
			writer.close();
			
		} catch (IOException e) {
			// Auto-generated catch block
			e.printStackTrace();
		}
		return result;
		
	}
	
}