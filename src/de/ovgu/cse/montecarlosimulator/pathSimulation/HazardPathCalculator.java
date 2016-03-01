package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import org.eclipse.emf.common.util.EList;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlAstNotAvailable;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.SamlTransformationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.ModelCheckingTool;
import de.ovgu.cse.vecs.saml.external.modelchecking.TranslationResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlFactoryHelper;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;
import de.ovgu.cse.vecs.saml.modification.translation.saml.SamlTranslator;
import de.ovgu.cse.vecs.saml.saml.Comparison;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.Expression;
import de.ovgu.cse.vecs.saml.saml.NamespaceReference;
import de.ovgu.cse.vecs.saml.saml.Next;
import de.ovgu.cse.vecs.saml.saml.Or;
import de.ovgu.cse.vecs.saml.saml.RelationalOperator;
import de.ovgu.cse.vecs.saml.saml.SamlFactory;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.saml.VariableQualifier;
import de.ovgu.cse.vecs.saml.saml.VariableReference;
import de.ovgu.cse.vecs.saml.saml.impl.NumberLiteralImpl;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class HazardPathCalculator {
	final SamlSystem samlSystem;
	final int Pathlength;
	final String nusmvPath = ConfigPathHelper.getNuxmvPath("config.xml");
	
	public HazardPathCalculator(SamlSystem system, int pathLength) {
		this.samlSystem = system;
		this.Pathlength = pathLength;
	}

	public NuSMVCounterExample getHazardPath() throws SamlFabricationException{
		List<NuSMVCounterExample> rtn = new ArrayList<>();
		
		for (int i=1; i<10; i++) {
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
			List<Expression> stateList = new ArrayList<>();
			List<SimulatorHistoryState> trace = counterExample.getHistory().getCurrentState().getTrace();
			for (int j=0; j<counterExample.getHistory().getKnownStates().size(); j++) {
				SimulatorHistoryState state = trace.get(j);
				if (j > 0) {
					extractState(stateList, j, state);
				}
			}
			
			extractState(stateList, counterExample.getHistory().getKnownStates().size(), counterExample.getHistory().getCurrentState());
			
			Expression cnt = samlSystem.getAst().getSpec().get(0).getContent();
			Expression cnf = SamlFactoryHelper.createCNF(stateList);
			Or or = SamlFactory.eINSTANCE.createOr();
			or.setLeft(cnt);
			or.setRight(cnf);
			
			samlSystem.getAst().getSpec().get(0).setContent(or);
			StateMachine sm = samlSystem.getAst();
			SamlTranslator trans = new SamlTranslator(null);
			StringBuffer out = new StringBuffer("");
			
			try {
				trans.translate(samlSystem.getAst(), out);
			} catch (SamlTransformationException  | SamlAstNotAvailable | IOException e) {
				e.printStackTrace();
			}
			
			rtn.add(counterExample);
		}
		
		
		return rtn.get(0);
	}

	private void extractState(List<Expression> stateList, int j, SimulatorHistoryState state)
			throws SamlFabricationException {
		Next next = SamlFactory.eINSTANCE.createNext();
		Next prevNext = next;
		for (int k=0; k<j-1; k++) {
			Next newNext = SamlFactory.eINSTANCE.createNext();
			prevNext.setFormula(newNext);
			prevNext = newNext;
		}
		
		List<Expression> declerationList = new ArrayList<>();
		for (Entry<Declaration, BigDecimal> entry : state.getNumericStateValues().entrySet()) {
			Comparison comp = SamlFactory.eINSTANCE.createComparison();
			comp.setRelation(RelationalOperator.EQUALS);
			
			VariableReference varRef = SamlFactory.eINSTANCE.createVariableReference();
			varRef.setRef(entry.getKey());
			
			VariableQualifier varQual = SamlFactory.eINSTANCE.createVariableQualifier();
			varQual.setElement(varRef);
			
			NamespaceReference nameRef = SamlFactory.eINSTANCE.createNamespaceReference();
			//nameRef.s
			EList<NamespaceReference> x = varQual.getNamespace();
			NumberLiteralImpl number = SamlFactoryHelper.createNumber(entry.getValue());
			
			comp.setLeft(varQual);
			comp.setRight(number);
			declerationList.add(comp);
		}
		Expression declCNF = SamlFactoryHelper.createCNF(declerationList);
		prevNext.setFormula(declCNF);
		
		stateList.add(next);
	}
	
	private String getHazardPath(SamlSystem system, int PathLength){

    	//int to string
		String length = "" + PathLength;
		
		String[] options = {"-bmc", "-bmc_length", length};
		
		ModelCheckingTool ada = new ModelCheckingTool(
				new NuXMVAdaptor(nusmvPath, options));
				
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
