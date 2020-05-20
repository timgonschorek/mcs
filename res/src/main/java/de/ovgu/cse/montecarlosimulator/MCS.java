package de.ovgu.cse.montecarlosimulator;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.math3.stat.descriptive.moment.Mean;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.Frprmn;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingEvaluator;
//import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.Test;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

/**
 * \brief Main class of the Importance Sampling MonteCarlo Simulator
 */
public class MCS extends Test  {
    private SamlSystem activeSamlSystem;

    public MCS() {
    }
    
    /**
     * \brief Main sampling method coordinating all relevant steps
     *
     * @param _filePath        path to the saml model
     * @param debug            return of the debug output
     * @param generator
     * @param _pathLength
     * @param _noSamplesPerRun
     * @param _ciLevel
     * @param _noRuns
     */
    //TODO: ==> für Optimierung Modell nur einmal laden!!!
    public List<SimulationResult> sampleModelEx(String _filePath, StringBuilder debug, ISamplePathGenerator generator, final int _pathLength, final int _noSamplesPerRun, final CILevel _ciLevel, final int _noRuns, final double _minSamplingProb) throws IOException, SamlException {
        // translate the system
        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(_filePath);
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

// retrieve information necessary for setting up the optimization heuristic environment as probabilistic assignments,
// the probabilities and the which probabilities can be changed, and what are the min values for the minimization of
// optimized probability
        ProbabilisticAssignmentRetriever r = new ProbabilisticAssignmentRetriever(transformed);
        r.retrieveProbabilisticAssignments();

        int arraySize = r.getNumProbabilisticAss();
        List<Integer> correlations = r.getCorrelations();
        ProbabilisticAssignment[] probID = r.getProbID();
//TODO: convert the List<Integer> implementation to int[]
        ArrayList<BigDecimal> pNew = new ArrayList<>();
        for (int i=0; i < arraySize; i++){
            pNew.add(new BigDecimal("0.5"));
        }

// generate the counter example sampling paths
        List<int[]> pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);
        Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations());
        //SimulatedAnealing opti = new SimulatedAnealing(pathWeight, new BigDecimal("0.000000001"), r.getProbabilities(), r.getCorrelations(), pt, relPathWeigth, ptrHighestProbPath[0]);

        opti.optimize(pNew, 1000);

        ModelTranslatorStub stub = new ModelTranslatorStub(_filePath);
// start MonteCarlo simulation
        List<SimulationResult> simulationResults = new LinkedList<>();

// TODO hier parallelisieren
        for (int c = 1; c <= _noRuns; c++) {
            SimulationResult result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, pNew, stub);
//            SimulationResult result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, sampled, stub);
            result.setTrainingPathProb(pathWeight);
            simulationResults.add(result);
        }

        return simulationResults;
    }

    public SimulationResult simulate(final int _noSamplesPerRun, final int _lPath, CILevel _ciLvl, List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor) throws IOException, SamlException {
    	int countsucess = 0;
    	int countFaliure = 0;
    	int counter1 = 0;
    	int counter2=0;
    	int counter3=0;
    	int count =0;
    	int count2 = 0;
    	int count3 = 0;
    	/**
    	HashMap<String, Integer> statess = new HashMap<String, Integer>();
    	
    	statess.put("idx___INITCOMP____state", 0);
    	statess.put("idx_tr1__Tr1", 1);
    	statess.put("idx_tr1__Tr2", 2);
    	statess.put("idx_dbb1__obs", 3);
    	statess.put("idx_cb1__CB1", 4);
    	statess.put("idx_cb1__CB2", 5);
    	statess.put("idx_diesel__st", 6);
    	statess.put("idx_dba1__obs", 7);
    	statess.put("idx_tr1_fail__fail__state", 8);
    	statess.put("idx_tr2_fail__fail__state", 9);
    	statess.put("idx_cb1_fail__fail__state", 10);
    	
    	 Set<Entry< String, Integer> > set = statess.entrySet();
    	 
    	 Iterator<Entry<String, Integer>> f = set.iterator();

         // Display elements

         while(f.hasNext())
         { 
             Entry<String, Integer> me = f.next(); 
          
         }
    	*/
    	
    	SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        System.out.println("sample no: ");
        ArrayList tr1_cb1 =  new ArrayList();
        ArrayList tr1_tr2 =  new ArrayList();
        ArrayList tr2_cb1 =  new ArrayList();
        
        for (int i = 0; i < _noSamplesPerRun; i++) {
        	counter1 =0;
        	counter2=0;
        	counter3=0;
            System.out.print(i + "\r");
            ISampler path = _modelContructor.getPathSamplerClass(_sampled);
            SamplingResult result = path.run(_lPath); 
       
            int[][] stateval = path.getPath();
            
            System.out.print("Tr1_fail and Tr2_fail -> ");  	
			 for(int k =0 ; k < stateval[getStates().get("idx_tr1_fail__fail__state")].length; k++) 
			 { //for(int j = 0; j < stateval.length ; j++) 
				
				if(stateval[getStates().get("idx_tr1_fail__fail__state")][k]==1 && stateval[getStates().get("idx_tr2_fail__fail__state")][k]==1  ) {
					counter1 =1;
				  System.out.print(stateval[getStates().get("idx_tr1_fail__fail__state")][k] + " . " + stateval[getStates().get("idx_tr2_fail__fail__state")][k] + " . " );
				}
			
			 }
			 count = count +counter1; 
			 System.out.print("\n");
			 
			 System.out.print("Tr1_fail and Cb1_fail -> ");
			 
			for(int k =0 ; k < stateval[getStates().get("idx_tr1_fail__fail__state")].length; k++) {				 				
			if(stateval[getStates().get("idx_tr1_fail__fail__state")][k]==1 && stateval[getStates().get("idx_cb1_fail__fail__state")][k]==1  ) {
				counter2 =1;
					  System.out.print(stateval[getStates().get("idx_tr1_fail__fail__state")][k] + " . " +stateval[getStates().get("idx_cb1_fail__fail__state")][k] + " . "  );
					}
				}
			count2= count2 +counter2;
				System.out.print("\n");		
				
				System.out.print("Tr2_fail and Cb1_fail -> "); 
				for(int k =0 ; k < stateval[getStates().get("idx_tr1_fail__fail__state")].length; k++) {				 				
				if(stateval[getStates().get("idx_tr2_fail__fail__state")][k]==1 && stateval[getStates().get("idx_cb1_fail__fail__state")][k]==1  ) {
						  
					counter3 = 1;
					
						  System.out.print(stateval[getStates().get("idx_tr2_fail__fail__state")][k] + " . " +stateval[getStates().get("idx_cb1_fail__fail__state")][k] + " . "  );
						   
						}
					}
				count3= count3+counter3;
					System.out.print("\n");
		
            System.out.println(result.getProb().compareTo(BigDecimal.ZERO) !=0);
            if(result.getProb().compareTo(BigDecimal.ZERO) !=0) {
            
                System.out.println("Faliure state active " + result.getProb());
				countsucess++;
            }
            else {
            	
            	System.out.println("Faliure state inactive " + result.getProb());
				countFaliure++;
            }
            samplingEval.addResult(result);
            System.out.println(path.getPath());
            }
        
        System.out.println("Total no of active faliure states "+ countsucess);
        System.out.println("Total no of inactive faliure states" + countFaliure);
        System.out.println("Size of Tr1 and tr2 ->" + count);
        System.out.println("Size of Tr1 and Cb1 ->" + count2);
        System.out.println("Size of Tr2 and Cb1 ->" + count3);
        return samplingEval.getSimResult(_ciLvl);
    }

}


