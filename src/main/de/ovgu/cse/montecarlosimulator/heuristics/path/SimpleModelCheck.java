package de.ovgu.cse.montecarlosimulator.heuristics.path;

import de.ovgu.cse.montecarlosimulator.scheduler.NondeterministicAction;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.montecarlosimulator.utils.SamlStateHelper;
import de.ovgu.cse.satdcca.SatDcca;
import de.ovgu.cse.satdcca.utils.SamlModelHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlEnvironmentException;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.ModelCheckingAdapter;
import de.ovgu.cse.vecs.saml.external.modelchecking.prism.PrismAdaptor;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.FailureTranslator;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.junit4.util.ParseHelper;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.bean.CsvToBeanBuilder;

public class SimpleModelCheck implements ISamplePathGenerator{
	public enum ToolOption{
		NUXMV,
		PRISM,
		VECS
	}
	private String toolPath;
	private SatDcca.ToolOption tool;
	

    public SimpleModelCheck(SamlSystem system, String toolPath, SatDcca.ToolOption tool){
    	this.tool = tool;
    	this.toolPath = toolPath;
    }


    @Override
    public List<List<Integer>> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID,  NondeterministicAssignment[] ndetID, NondeterministicAction[] nactID, StringBuilder debug, boolean printPath) {
        try {
			NuSMVCounterExample result = sampleSinglePath(activeSamlSystem, transformed, debug);
			SMTInterpolConnector con = new SMTInterpolConnector(transformed, probID, ndetID, nactID);
//			System.out.println(con.retrieveProbAssignments(result));
			System.out.println(con.retrieveNDetAssignments(result));
			System.out.println(con.retrieveNDetActions(result));
			System.out.println("retrieved all assignments");
			for (ProbabilisticAssignment probAssign : probID) {
//				System.out.println(probAssign.toString());
				System.out.println(SamlAstHelper.getFQN(probAssign));
				System.out.println(SamlAstHelper.getFQN(probAssign.getRelayTarget()));
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
        
    	return null;
    }
    
    private NuSMVCounterExample sampleSinglePath(SamlSystem activeSamlSystem, SamlSystem transformed, StringBuilder debug) {
    	ModelCheckingAdapter adaptor = null;
    	StringBuffer model = null;
    	switch (tool) {
    	case NUXMV:
    		
    		adaptor = new NuXMVAdaptor(toolPath, new String[0] , true);
    		model = SamlModelHelper.getSmvCode(transformed);
    		break;
    	case PRISM:
    		String[] options = {"-simpath", "10,sep=comma", "stdout", "-simsamples", "100"};
    		adaptor = new PrismAdaptor(toolPath, options);
    		model = getPrismCode(transformed);
    		break;
		default:
			throw new SamlEnvironmentException("Trying to use nonexistent modelchecking tool");
    	}
		
    	String rawOut;
    	List<String> specs = new ArrayList<String>();
    	try {
			 rawOut = adaptor.performModelCheck(model.toString(), specs);
		} catch (SamlTransformationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
    	NuSMVCounterExample ce = null;
    	try {
			ce = parsePrismOutputToNuSMV(activeSamlSystem, rawOut);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	
    	
    	
    	
    	
    	
    	
//    	System.out.println(rawOut);
//    	BufferedReader br = new BufferedReader(new StringReader(rawOut));
//
//        ParsedNuSMVOutput out = new ParsedNuSMVOutput(br, activeSamlSystem);
//        
//        return out.getResults().get(0);
    	return ce;
    	
    }
    
    private NuSMVCounterExample parsePrismOutputToNuSMV(SamlSystem activeSamlSystem, String result) throws Exception {
    	String path =result.substring(result.indexOf("action"), result.lastIndexOf("Generated"));
//    	System.out.println(path);
    	path = path.trim();
    	CSVReader reader = new CSVReader(new StringReader(path));
    	List<String[]> values = null;
    	try {
			values = reader.readAll();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
//			return null;
		}
    	try {
			reader.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	
    	String[] header = values.remove(0);
    	List<List<Integer>> int_path = new ArrayList<List<Integer>>();  
    	for (String[] s : values) {
    		List<Integer> state = new ArrayList<Integer>();
    		for (int i = 2; i < s.length; i++) {
    			state.add(Integer.parseInt(s[i]));
    		}
    		int_path.add(state);
    	}
    	System.out.println(int_path.toString());
    	List<Declaration> decs = new ArrayList<Declaration>();
    	List<Declaration> allDeclarations = EcoreUtil2.getAllContentsOfType(activeSamlSystem.getAst(), Declaration.class);
    	List<String> decNames = new ArrayList<String>();
    	for (Declaration dec : allDeclarations) {
    		decNames.add(SamlAstHelper.getFQN(dec));	
    	}
    	for (int i = 2; i < header.length; i++) {
    		String originalName = header[i].replace("__PRISM__", ".");
    		int index = decNames.indexOf(originalName);
    		if (index == -1) {
    			throw new Exception("declaration " + originalName + " not in ast");
    		}
    		decs.add(allDeclarations.get(index));
    	}
    	NuSMVCounterExample ce = new NuSMVCounterExample("", activeSamlSystem);
    	for (List<Integer> stateVars : int_path) {
    		ce.createNextState();
    		for (int i = 0; i<stateVars.size(); i++) {
    			ce.set(decs.get(i), new BigDecimal(stateVars.get(i)));
    		}
    	}
    	return ce;
    }
    
    public static StringBuffer getPrismCode(SamlSystem system) {
        StringBuffer transformedSystem = new StringBuffer("");
        ModificationStack2 stack = new ModificationStack2(system, Modifier.Names.PRISM);

        try {
            stack.performModifications(transformedSystem);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }

        return transformedSystem;
    }
}
