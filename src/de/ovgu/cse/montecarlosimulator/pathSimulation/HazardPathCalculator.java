package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.external.modelchecking.ModelCheckingTool;
import de.ovgu.cse.vecs.saml.external.modelchecking.TranslationResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack;
import de.ovgu.cse.vecs.saml.modification.translation.nusmv.NuSMVTranslator;

public class HazardPathCalculator {
	final SamlSystem samlSystem;
	final int Pathlength;
	final String nusmvPath = ConfigPathHelper.getNuxmvPath("config.xml");
	
	public HazardPathCalculator(SamlSystem system, int pathLength) {
		this.samlSystem = system;
		this.Pathlength = pathLength;
	}
	
	/**
	 * Modelchecks a SamlSystem with Nuxmv
	 * @return Counterexample of the model - specification 
	 */
	public NuSMVCounterExample getHazardPath(){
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
		
		return counterExample;
	}
	
	//parses the Saml-System to SMV and writes it to a .smv file
	private void translateAccModel(SamlSystem samlSystem){     
		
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
	
	private String getHazardPath(SamlSystem system, int PathLength){

    	//int to string
		String length = "" + PathLength;
		
		String[] options = {"-bmc", "-bmc_length", length};
		
		ModelCheckingTool ada = new ModelCheckingTool(new NuXMVAdaptor(nusmvPath, options));
		
		
//		NuSMVAdaptor ada = new NuSMVAdaptor("C:/Users/Matthias/Desktop/vecs-installer-win64/VECS/lib/nusmv/bin/NuSMV.exe", options);
		
		Future<TranslationResult> futureResult = ada.performTranslationAndModelCheck(system);
		String result = "";
		try {
			result = futureResult.get().getResult();
			System.out.println(result);
			
			// output the counter example to file
			FileWriter writer = new FileWriter("HazardPath.txt");
			writer.write(result);
			writer.close();
			
			return result;
		} catch (SamlException | InterruptedException | ExecutionException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return result;
		
	}
}
