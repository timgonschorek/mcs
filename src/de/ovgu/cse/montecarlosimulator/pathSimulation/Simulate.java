package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.EcoreUtil2;

import com.sun.javafx.collections.MappingChange.Map;

import de.ovgu.cse.montecarlosimulator.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.TranslationResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.NuSMVAdaptor;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.nusmv.NuSMVTranslator;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Expression;
import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;
import de.ovgu.cse.vecs.saml.simulator.history.UnknownSimulatorHistoryStateException;


/**
 * 
 * @author Matthias Schildwaechter
 *
 */

public class Simulate {
	public static void main(String[] args) throws InterruptedException, ExecutionException, SamlException, IOException{
		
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
		SimulatorHistory simulatorHistory = counterExample.getHistory();
		
		//##############################################################
		//TESTING
		System.out.println("component count: " + samlSystem.getAst().getContent().getComponent().size());
		System.out.println("update count: " + samlSystem.getAst().getContent().getComponent().get(0).getContent().getUpdate().size());
		
		try {
			// initialize InterpretedSimulator
			InterpretedSimulator sim = new InterpretedSimulator(counterExample.getSamlSystem());
			sim.setHistory(counterExample.getHistory());
			
			// set the actual state to the first one
			int stateCount = sim.getHistory().getKnownStates().size();
			sim.back(stateCount-1);
			
			sim.syncHistoryToAst();
			
			System.out.println("current " + sim.getCurrentState().getNumericStateValues());
			
			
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
				sim.next(1);
				
				
			}
	
		} catch (ValidationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SimulatorHistoryToShortException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoDecisionStrategyException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IncompleteDecisionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		
		// output the path of the simulator History (the counter example)
		Iterator<SimulatorHistoryState> iter = simulatorHistory.getKnownStates().iterator();
		while(iter.hasNext()){
			Iterator<BigDecimal> iter2 = iter.next().getNumericStateValues().values().iterator();
			while(iter2.hasNext())
			System.out.println(iter2.next());
		}
		
		// output the probabilities and try to output the following states (list with one element -> null, just like at the simulator)
		EList<Update> updateList = counterExample.getSamlSystem().getAst().getContent().
				getComponent().get(0).getContent().getUpdate();
		
		for(int i = 0; i < updateList.size(); ++i){
			EList<ProbabilisticAssignment> PAList = updateList.get(i).getAssignments().getNondeterministicAssignment().get(0)
					.getProbabilisticAssignments().getProbabilisticAssignment(); 
			
			System.out.println("Count: " + PAList.size());
			
			for(int j = 0; j < PAList.size(); ++j){
				
				System.out.println("Probability: " + PAList.get(j).getNumericValue().doubleValue());
			}
		}
		
//		startOptimizer(counterExample);
		
		
		System.exit(0);
	
	}
	private static ImportanceSamplingTransitionOptimizer startOptimizer(NuSMVCounterExample counterExample) throws ValidationException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException{
		
		ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
		
		// get the dimension of the input and output vectors (#States^2)
		int stateCount = counterExample.getHistory().getKnownStates().size();
		int n = (int) Math.pow(stateCount, 2);
		
		// initialize p and pl with Zero
		double p[] = new double[n];
		int pl[] = new int[n];
		
		for(int i = 0; i < p.length; ++i){
			p[i] = 0.0;
			pl[i] = 0;
		}
		
		// ValueParseHelper for parsing the expression to the following state number
		ValueParseHelper valueParser = new ValueParseHelper();
		
		// get EList of all states -> the transition-rules from this states contain the probabilities
		EList<Update> updateList = counterExample.getSamlSystem().getAst().getContent().
				getComponent().get(0).getContent().getUpdate();
		
		// Initialize Simulator to get the states numbers
		InterpretedSimulator sim = new InterpretedSimulator(counterExample.getSamlSystem());
		sim.setHistory(counterExample.getHistory());
			
		// go to state zero
		sim.back(stateCount-1);

		
		for(int i = 0; i < updateList.size(); ++i){
			
			// get EList of the transition Rules from the ith state
			EList<ProbabilisticAssignment> PAList = updateList.get(i).getAssignments().getNondeterministicAssignment().get(0)
					.getProbabilisticAssignments().getProbabilisticAssignment();	
			
			// next state, except the first is active
			if(i != 0){
				sim.next();
				sim.syncHistoryToAst();
			}
			
			// get active Updates
			java.util.Map<Component, Update> updates = sim.getActiveUpdates();
			Iterator<Update> UpdateIterator = updates.values().iterator();
			
			for(int j = 0; j < PAList.size(); ++j){
				
				// get the number to which state the probability leads
//				Expression expr = PAList.get(j).getNextStateAssignments().getNextStateAssignment().get(0).getValue();
//				int stateNumber = valueParser.getNumericValue(expr).intValue();
				int stateNumber = UpdateIterator.next().g;
				
				// write the probability to the right position e.g. a probability leads from state 2 to 3
				// then this probability is written to p[14]
				p[i * updateList.size() + stateNumber] = PAList.get(j).getNumericValue().doubleValue();
				
				// writes a 1 to the position of a transition
				pl[i * updateList.size() + stateNumber] = 1;
				
			}
				
		}	
		
		/*
		 * 
		 * all those indices with probabilities from the same
		 * distribution have the same integer value in this vector
		 * the numbers starting with 1 up to the numbers of
		 * distributions must used
		 * 
		*/	
		int pv[] = new int[n];
		for(int i = 0; i < stateCount; ++i){
			for(int j = 0; j < stateCount; ++j){
				p[i * stateCount + j] = i;
			}
		}
		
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
		
		
		int[][] pt = new int[7][];	
		
		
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
		return ISTO;
	}
	
	//returns abstract syntax tree of .saml
	private static SamlSystem parseToSamlSystem(String filePath){
		
		SamlParseHelper parseHelper = (SamlParseHelper) SamlParseHelper.getStandaloneInstance();
		try {
			
			SamlSystem samlSystem = parseHelper.parseURI((new File(filePath).toURI()).toString());
			return samlSystem;
			
		} catch (IOException e1) {
			// TODO Auto-generated catch block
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
        	// TODO Auto-generated catch block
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
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return result;
		
	}
	
}