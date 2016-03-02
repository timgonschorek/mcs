package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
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
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;

public class HazardPathCalculator {
	final SamlSystem samlSystem;
	final int pathLength;
	final String nusmvPath = ConfigPathHelper.getNuxmvPath("config.xml");
	
	public HazardPathCalculator(SamlSystem system, int pathLength) {
		this.samlSystem = system;
		this.pathLength = pathLength;
	}

	public NuSMVCounterExample getHazardPath() throws SamlFabricationException{
		List<NuSMVCounterExample> rtn = new ArrayList<>();
		
		SamlLogger.SIMULATOR.info("Begin Search For CounterExamples");
		for (int i=1; i<10; i++) {
			NuSMVCounterExample counterExample = getCounterExample();
			if (counterExample == null) {
				SamlLogger.SIMULATOR.info("No COunterExample Found, Stop Searching for CE");
				break;
			}
			SpecRevisor.reviseAst(counterExample, samlSystem);
			rtn.add(counterExample);
		}
		
		return rtn.get(0);
	}

	private NuSMVCounterExample getCounterExample() {
		// use nuxmv and bounded model checking
		String result = getHazardPath(samlSystem, pathLength);
		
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
		} else { 
			return null;
		}
		return counterExample;
	}
	
	private String getHazardPath(SamlSystem system, int PathLength){

    	//int to string
		String length = "" + PathLength;
		
		String[] options = {"-bmc", "-bmc_length", length};
		
		ModelCheckingTool ada = new ModelCheckingTool(
				new NuXMVAdaptor(nusmvPath, options, false));
				
		Future<TranslationResult> futureResult = ada.performTranslationAndModelCheck(system);
		String result = "";
		try {
			result = futureResult.get().getResult();
			System.out.println(result);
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
