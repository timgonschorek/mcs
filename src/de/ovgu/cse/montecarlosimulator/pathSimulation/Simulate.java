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
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import org.eclipse.emf.common.util.BasicEList;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

import de.ovgu.cse.montecarlosimulator.ImportanceSamplingTransitionOptimizer;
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
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.Formula;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;


/**
 * 
 * @author Matthias Schildwaechter
 *
 */

public class Simulate {
	public static void main(String[] args) throws InterruptedException, ExecutionException, SamlException, IOException, IncompleteDecisionException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoDecisionStrategyException, SimulatorHistoryToShortException{
		
//        String filePath = "src/test/testfiles/test-dirk.saml";        
//		String filePath = "src/test/testfiles/WhiteBoardExample.saml";
		String filePath = "C:/Users/Matthias/Desktop/vecs-installer-win64/VECS/workspace/saml_elbtunnel/elbtunnel.saml";

		int Pathlength = 10;
		
		// reads the file Path and parses it to a Saml System
		SamlSystem samlSystem = parseToSamlSystem(filePath);
		
		// gen smv file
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
		SimulatorHistory simHist = counterExample.getHistory();
		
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
	
// compares the reached state (from simulator) and the wanted state (Hazard) and sets the wanted adaptions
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
	
private static  EList<ProbabilisticAssignment> outputProbAssignsOfHazard(NuSMVCounterExample counterExample) throws ValidationException, SimulatorHistoryToShortException, IncompleteDecisionException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException{
	
	// initialize InterpretedSimulator
	SimulatorHistory simHist = counterExample.getHistory();
	InterpretedSimulator sim = new InterpretedSimulator(counterExample.getSamlSystem());
	sim.setHistory(simHist);
	// get the length of the hazard path
	int hazardLength = sim.getHistory().getKnownStates().size();
	 
	// get the States of the Hazard path (history did not work as expected)
	List<SimulatorHistoryState> trace = new LinkedList<SimulatorHistoryState>();
	for(int i = hazardLength-2; i >= 0; --i){
		trace.add(sim.getCurrentState());
		if(i == 0){
			break;
		}
		sim.back(1);
	}
	Collections.reverse(trace);
	
	// For control: Output Trace
	int index = 0;
	String values = "Trace: \n";
	for (SimulatorHistoryState state : trace){
		values = "State "+ index + ": \n";
		Set<Declaration> itDec = state.getNumericStateValues().keySet();
		for(Declaration d : itDec){
			values += "decl= " + d.getName() + " value= " +state.getNumericStateValues().get(d) + " \n ";
		}
		values += System.lineSeparator();
		System.out.println(values);
		index++;
		values = "";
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
	for(int i = 0; i < hazardLength-2; ++i){
		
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
				System.out.println("######### passed ######### State: " + i + "#######");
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
			Method isIgnored = prob.getClass().getMethod("isIgnored");
			if((boolean) isIgnored.invoke(prob)){
				System.out.println("Used Probability: " + 1.0);
			}else{
				Method m = prob.getClass().getMethod("getNumericValue");
				double probability = ((BigDecimal) m.invoke(prob)).doubleValue();
				System.out.println("Used Probability: " + probability);
			}

		}

		dffI.clearComponentList();
	}
	
	return hazardProbAssigns;	
}

private static double[] startOptimizer(NuSMVCounterExample counterExample) throws ValidationException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException, NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException{
		
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		
		// get the dimension of the input and output vectors (#States^2)
		int transitionCount = 0;
		
		
		// get list of all components
		List<Component> componentList = EcoreUtil2.getAllContentsOfType(counterExample.getSamlSystem().getAst(), Component.class);
		
		// get the number of transitions
		for(Component comp : componentList){
			EList<Update> updateListOfCompI = comp.getContent().getUpdate();
			
			for(Update update : updateListOfCompI){
				// count all probAssigns (if they are ignored they only get counted, if they are the only one)
//				transitionCount += EcoreUtil2.getAllContentsOfType(update, ProbabilisticAssignment.class).size();
				List<ProbabilisticAssignment> probAssignsOfUpdate = EcoreUtil2.getAllContentsOfType(update, ProbabilisticAssignment.class);
				if(probAssignsOfUpdate.size() > 1){
					for(ProbabilisticAssignment pa : probAssignsOfUpdate){
						if(!pa.isIgnored() && pa.getNumericValue().doubleValue() != 0.0){ //TODO: 0.0 rauslassen?
							transitionCount++;
						}
					}
				}
				else{
					transitionCount++;
				}
			}
		}
		
System.out.println("Transition Count: " + transitionCount);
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
		
		// init p-vectors
		for(Component component : componentList){
			EList<Update> updateListOfCompI = component.getContent().getUpdate();

			// put values in p, pv and pl
			for(int i = 0; i < updateListOfCompI.size(); ++i){
				// get all probAssigns of the Update of one component
				List<ProbabilisticAssignment> PAList = EcoreUtil2.getAllContentsOfType(updateListOfCompI.get(i), ProbabilisticAssignment.class);
				
				distr++;
				for(ProbabilisticAssignment pa : PAList){
					
					
					// if more then 1 probabilities are in the list, they are allowed to be changed -> 1
					if(PAList.size() == 1){
						pl[index] = 0;
						
						// each Transition gets a new distribution
						pv[index] = distr;
						
						if(pa.isIgnored()){
							p[index] = 1.0;
						}
						else{
							p[index] = pa.getNumericValue().doubleValue();
						}
						
						// save the index of every ProbabilisticAssignment (for pt)
						probAssignToIndex.put(pa, index);
						
						index++;
						
					}
					// except it is ignored
					else if(!pa.isIgnored()){
						if(pa.getNumericValue().doubleValue() == 0.0){
							System.out.println("Has Probs with 0.0: " + NodeModelUtils.getTokenText(NodeModelUtils.getNode(updateListOfCompI.get(i))) + " i: " + i);
							continue;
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

/*
					if((pa.getNextStateAssignments() == null)){
						p[index] = pa.getNumericValue().doubleValue();
					}
					else if(PAList.size() == 1){    // if a proxy probAssign is reached, and it's the only one
						
						p[index] = 1;				 
					}
					else {							// else
						p[index] = 0;				
						pl[index] = 0;
					} */
					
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
			pm[i]=0.000001;								//TODO: needed to be smaler then 4.0E-5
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