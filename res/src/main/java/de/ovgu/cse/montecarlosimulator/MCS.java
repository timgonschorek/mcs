package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.AdaMax;
import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinition;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.FFB;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.Test;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.saml.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;

import org.apache.commons.math3.util.Pair;






/**
 * \brief Main class of the Importance Sampling MonteCarlo Simulator
 */
public class MCS {
    private SamlSystem activeSamlSystem;
    private int cnt;
    HashMap<String, Integer> pathsMap = new HashMap<>();
    HashMap<String, BigDecimal> pathsProps = new HashMap<>();
    public MCS() {
    }
     public int count =0;
	public int count2 = 0;
	 public int count3 = 0;
	 int tr1_sum = 0;
     int tr2_sum = 0;
     int cb1_sum = 0;

    /**
     * \brief Main sampling method coordinating all relevant steps of the monte carlo simulation.
     * <p>
     * This is the main sampling method of the MonteCarlo Rare Event Simulator. From this method, all important calls
     * are coordinated. This includes:
     *  - load of the {@code SamlSystem} from the passed file path
     *  - generation of the representative paths for the optimization
     *  - the optimization itself
     *  - the simulation of with the given set of the sampled probabilities
     *
     * TODO: kurz erklären, wie hier die Zusammenhänge sind, wann was ausgeführt wir etc.
     *
     * @param _filePath        path to the saml model
     * @param debug            return of the debug output
     * @param generator        generator method implementing the {@ref ISamplePathGenerator} interface
     * @param _pathLength      max length of each simulation run path, i.e., the number of steps simulated
     * @param _noSamplesPerRun number of samples generated per mcs simulation run
     * @param _ciLevel         ci significance level to be used the for the confidence interval computation
     * @param _noRuns          number of mcs simulation runs with _noSamplesPerRun per run
     * @param _minSamplingProb minimal probability that can be set for the optimization
     * @param _t               time used to stop the time for each particular set of the simulation
     */
    public List<List<List<SimulationResult>>> mcs(String _filePath, StringBuilder debug, ISamplePathGenerator generator,
                                      final int _pathLength, final List<Integer> _noSamplesPerRun, final CILevel _ciLevel,
                                      final int _noRuns, final double _minSamplingProb, final Timer _t) throws IOException,
            SamlException {
        return mcs(_filePath, debug, generator, _pathLength, _noSamplesPerRun, _ciLevel, _noRuns, _minSamplingProb, _t, 1, false);
    }

    /**
     * \brief Main sampling method coordinating all relevant steps of the monte carlo simulation.
     * <p>
     * This is the main sampling method of the MonteCarlo Rare Event Simulator. From this method, all important calls
     * are coordinated. This includes:
     *  - load of the {@code SamlSystem} from the passed file path
     *  - generation of the representative paths for the optimization
     *  - the optimization itself
     *  - the simulation of with the given set of sampled probabilities
     *
     * @param _filePath        path to the saml model
     * @param _debug            return of the debug output
     * @param _generator        generator method implementing the {@ref ISamplePathGenerator} interface
     * @param _pathLength      max length of each simulation run path, i.e., the number of steps simulated
     * @param _noSamplesPerRun number of samples generated per mcs simulation run
     * @param _ciLevel         ci significance level to be used the for the confidence interval computation
     * @param _noRuns          number of mcs simulation runs with _noSamplesPerRun per run
     * @param _minSamplingProb minimal probability that can be set for the optimization
     * @param _t               time used to stop the time for each particular set of the simulation
     * @param _noThreads       number of thread uesed for the simulation
     */
    public List<List<List<SimulationResult>>> mcs(String _filePath, StringBuilder _debug, ISamplePathGenerator _generator,
                                      final int _pathLength, final List<Integer> _noSamplesPerRun, final CILevel _ciLevel,
                                      final int _noRuns, final double _minSamplingProb, final Timer _t, int _noThreads, boolean _v)
            throws IOException, SamlException {

        _t.startMCS();

// translate the system
        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(_filePath);
        for(FailureComponent f : org.eclipse.xtext.EcoreUtil2.getAllContentsOfType(activeSamlSystem.getAst(), FailureComponent.class)) {
			System.out.println(f.getName());
		}
        if (!checkForRightSpec(activeSamlSystem)) {
            throw new SamlValidationException("Wrong specification provided!");
        }

        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);
        
//jar
// retrieve information necessary for setting up the optimization heuristic environment as probabilistic assignments,
// the probabilities and the which probabilities can be changed, and what are the min values for the minimization of
// optimized probability
        ProbabilisticAssignmentRetriever r = new ProbabilisticAssignmentRetriever(transformed);
        r.retrieveProbabilisticAssignments();

        _t.startDCCA();
        _t.endDCCA();

// generate the counter example sampling paths
        _t.startPath();
        List<int[]> pt = _generator.getSamplePaths(activeSamlSystem, transformed, r.getProbID(), _debug, false);

        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);

        //Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations(), new
        // BigDecimal("0.000000001"), BigDecimal.ONE.subtract(new BigDecimal("0.000000001")));
        _t.endPath();

        List<BigDecimal> rp = r.getProbabilities();
        BigDecimal[] originProbs = new BigDecimal[rp.size()];
        for (int i=0; i < rp.size(); i++){
            originProbs[i] =rp.get(i);
            System.out.print(rp.get(i).doubleValue() + " ");
        }


        for(int[] path : pt){
            for (int beta : path){
                System.out.print(beta + " ");
            }
            System.out.println(";");
        }

        GoalVarFuncDefinition gvfd = new GoalVarFuncDefinition(originProbs, pt, relPathWeigth);

//execute the optimization
        _t.startOpti();
        List<List<List<SimulationResult>>> simulationResults = new LinkedList<>();

        AdaMax opti = new AdaMax(new BigDecimal("0.2"), new BigDecimal("0.9"), new BigDecimal("0.999"),
                                 new BigDecimal(Double.toString(_minSamplingProb)), originProbs,
                                 r.getCorrelations(), pt, new BigDecimal(Double.toString(_minSamplingProb)), gvfd, _v);

        BigDecimal[] pNew = originProbs.clone();
        opti.optimize(pNew, 50000);
        _t.endOpti();
// VECS -> Generate CutSets -> pass the values for the cut sets -> Simulate with MCS -> pass back rel values cut sets -> create the FT
// start MonteCarlo simulation
        ModelTranslatorStub stub = new ModelTranslatorStub(_filePath);
        List<BigDecimal> pp = new ArrayList<>();

        System.out.println("Final Probs: ");
        for (BigDecimal p : pNew) {
            pp.add(new BigDecimal(String.valueOf(p.doubleValue())));
            System.out.print(p.stripTrailingZeros().toEngineeringString() + " - ");
        }
        System.out.print("\n");
        for (int c = 1; c <= _noRuns; c++) {
            if (_v) {
                System.out.println("***Run " + c);
            }
            _t.startSim();
            //TODO: @Asma, Vedamsh: change call of simulatePar to simulate
            //List<List<SimulationResult>> result = simulatePar(_noSamplesPerRun, _pathLength, _ciLevel, pp, stub, _noThreads);
            List<RelativeCutSetVal> result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, pp, stub);
            int[] CountResult = counterResult();
            //simulationResults.add(result);
            _t.endSim();
        }
        _t.endMCS();

        return simulationResults;
    }

	public List<RelativeCutSetVal> mcsFromEclipse(SamlSystem _samlSystem, StringBuilder _debug,
			ISamplePathGenerator _generator, final int _pathLength, final List<Integer> _noSamplesPerRun,
			final CILevel _ciLevel, final int _noRuns, final double _minSamplingProb, final Timer _t, int _noThreads,
			boolean _v, List<String> _cutSet, double _relativOcc, String _bundleName) throws IOException, SamlException {

		_t.startMCS();

//translate the system
		activeSamlSystem = _samlSystem.clone();
		if (!checkForRightSpec(activeSamlSystem)) {
			throw new SamlValidationException("Wrong specification provided!");
		}
		SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

//jar
//retrieve information necessary for setting up the optimization heuristic environment as probabilistic assignments,
//the probabilities and the which probabilities can be changed, and what are the min values for the minimization of
//optimized probability
		ProbabilisticAssignmentRetriever r = new ProbabilisticAssignmentRetriever(transformed);
		r.retrieveProbabilisticAssignments();

		_t.startDCCA();
		_t.endDCCA();

//generate the counter example sampling paths
		_t.startPath();
		List<int[]> pt = _generator.getSamplePaths(activeSamlSystem, transformed, r.getProbID(), _debug, false);

		BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
		int[] ptrHighestProbPath = new int[1];
//calc the overall probabilistic weight over all paths
		BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);

//Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations(), new
// BigDecimal("0.000000001"), BigDecimal.ONE.subtract(new BigDecimal("0.000000001")));
		_t.endPath();

		List<BigDecimal> rp = r.getProbabilities();
		BigDecimal[] originProbs = new BigDecimal[rp.size()];
		for (int i = 0; i < rp.size(); i++) {
			originProbs[i] = rp.get(i);
			System.out.print(rp.get(i).doubleValue() + " ");
		}

		for (int[] path : pt) {
			for (int beta : path) {
				System.out.print(beta + " ");
			}
			System.out.println(";");
		}

		GoalVarFuncDefinition gvfd = new GoalVarFuncDefinition(originProbs, pt, relPathWeigth);

//execute the optimization
		_t.startOpti();
		List<List<List<SimulationResult>>> simulationResults = new LinkedList<>();

		AdaMax opti = new AdaMax(new BigDecimal("0.2"), new BigDecimal("0.9"), new BigDecimal("0.999"),
				new BigDecimal(Double.toString(_minSamplingProb)), originProbs, r.getCorrelations(), pt,
				new BigDecimal(Double.toString(_minSamplingProb)), gvfd, _v);

		BigDecimal[] pNew = originProbs.clone();
		opti.optimize(pNew, 50000);
		_t.endOpti();
//VECS -> Generate CutSets -> pass the values for the cut sets -> Simulate with MCS -> pass back rel values cut sets -> create the FT
//start MonteCarlo simulation
		ModelTranslatorStub stub = new ModelTranslatorStub(_samlSystem, _bundleName);
		List<BigDecimal> pp = new ArrayList<>();

		System.out.println("Final Probs: ");
		for (BigDecimal p : pNew) {
			pp.add(new BigDecimal(String.valueOf(p.doubleValue())));
			System.out.print(p.stripTrailingZeros().toEngineeringString() + " - ");
		}
		List<RelativeCutSetVal> result = new LinkedList<>();
		System.out.print("\n");
		for (int c = 1; c <= _noRuns; c++) {
			if (_v) {
				System.out.println("***Run " + c);
			}
			_t.startSim();
//TODO: @Asma, Vedamsh: change call of simulatePar to simulate
//List<List<SimulationResult>> result = simulatePar(_noSamplesPerRun, _pathLength, _ciLevel, pp, stub, _noThreads);
//			List<List<SimulationResult>> result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, pp, stub);
			result = (simulate(_noSamplesPerRun, _pathLength, _ciLevel, pp, stub));
			System.out.println(result);

			int[] CountResult = counterResult();
			
			List<String> cutSetResult= gettercutset(_cutSet , _relativOcc);
			
			System.out.println("The Gcutset are" + cutSetResult);
			//simulationResults.add(result);
			_t.endSim();
		}
		_t.endMCS();

		return result;
	}
//	public List<List<SimulationResult>> simulate(final List<Integer> _noSamplesPerRun, final int _lPath, CILevel _ciLvl, List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor) throws IOException, SamlException {
	public List<RelativeCutSetVal> simulate(final List<Integer> _noSamplesPerRun, final int _lPath, CILevel _ciLvl, List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor) throws IOException, SamlException {
		List<RelativeCutSetVal> resultList = new LinkedList<>();
		int countsucess = 0;
    	int countFaliure = 0;
    	int[] counterArray = new int[3];
    	int counter1 = 0;
    	int counter2=0;
    	int counter3=0;
    	
    	
    	
 
    	
    	int SampleSize = _noSamplesPerRun.get(0);
    	
    	SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        System.out.println("sample no: ");
        ArrayList tr1_cb1 =  new ArrayList();
        ArrayList tr1_tr2 =  new ArrayList();
        ArrayList tr2_cb1 =  new ArrayList();
        
        for (int i = 0; i < SampleSize; i++) {
        	counter1 =0;
        	counter2=0;
        	counter3=0;
            System.out.print(i + "\r");
            BigDecimal[] sampled_array = new  BigDecimal[_sampled.size()];
            _sampled.toArray(sampled_array);
            //ISampler path = new Test(sampled_array);//_modelContructor.getPathSamplerClass(_sampled);
            ISampler path = _modelContructor.getPathSamplerClass(_sampled);
            SamplingResult result = path.run(_lPath); 
       
            int[][] stateval = path.getPath();
            // returns all availabe state variables from the model ==> search for the variables contain __fail__
            // path.getStates().keySet();
            System.out.print("Tr1_fail and Tr2_fail -> ");  	
            
            
            
           // for(FailureComponent f : org.eclipse.xtext.EcoreUtil2.getAllContentsOfType(activeSamlSystem.getAst(), FailureComponent.class)) {
           //
           // }
			 for(int k =0 ; k < stateval[path.getStates().get("idx_tr1_fail__fail__state")].length; k++) 
			 { //for(int j = 0; j < stateval.length ; j++) 
				
				if(stateval[path.getStates().get("idx_tr1_fail__fail__state")][k]==1 && stateval[path.getStates().get("idx_tr2_fail__fail__state")][k]==1  ) {
					counter1 =1;
				 
				}
				 System.out.print(stateval[path.getStates().get("idx_tr1_fail__fail__state")][k] + " . " + stateval[path.getStates().get("idx_tr2_fail__fail__state")][k] + " . " );
			 }
			 count = count +counter1; 
			 System.out.print("\n");
			 
			 System.out.print("Tr1_fail and Cb1_fail -> ");
			 
			for(int k =0 ; k < stateval[path.getStates().get("idx_tr1_fail__fail__state")].length; k++) {				 				
			if(stateval[path.getStates().get("idx_tr1_fail__fail__state")][k]==1 && stateval[path.getStates().get("idx_cb1_fail__fail__state")][k]==1  ) {
				counter2 =1;
					  System.out.print(stateval[path.getStates().get("idx_tr1_fail__fail__state")][k] + " . " +stateval[path.getStates().get("idx_cb1_fail__fail__state")][k] + " . "  );
					}
				}
			count2= count2 +counter2;
				System.out.print("\n");		
				
				System.out.print("Tr2_fail and Cb1_fail -> "); 
				for(int k =0 ; k < stateval[path.getStates().get("idx_tr1_fail__fail__state")].length; k++) {				 				
				if(stateval[path.getStates().get("idx_tr2_fail__fail__state")][k]==1 && stateval[path.getStates().get("idx_cb1_fail__fail__state")][k]==1  ) {
						  
					counter3 = 1;
					
						  System.out.print(stateval[path.getStates().get("idx_tr2_fail__fail__state")][k] + " . " +stateval[path.getStates().get("idx_cb1_fail__fail__state")][k] + " . "  );
						   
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
        System.out.println("Total no of inactive faliure states " + countFaliure);
        System.out.println("Size of Tr1 and tr2 ->" + count);
        System.out.println("Size of Tr1 and Cb1 ->" + count2);
        System.out.println("Size of Tr2 and Cb1 ->" + count3);
        
       
        int sum = count + count2+ count3;
        tr1_sum = count + count2;
        tr2_sum = count + count3;
        cb1_sum = count2 + count3;
        
        System.out.println("size of tr1 -> " + tr1_sum );
       
        
        // this is to pair the cutset and count values
        Pair <Integer,String> pair1 = new Pair<>(count,"Tr1 and Tr2");
        Pair <Integer,String> pair2 = new Pair<>(count2,"Tr1 and Cb1");
        Pair <Integer,String> pair3 = new Pair<>(count3,"Tr2 and Cb1");
        
        System.out.println("This is Pair result" + pair1 );
 
      //  List<Spec> Vcutsets = system.getAst().getSpec();
        
        
        for(int p=0;p<=3;p++) {
       resultList.add(new RelativeCutSetVal(List.of("Tr1", "Tr2"), (double)count/(double) sum ));
        }
        System.out.println("the result list is "+ resultList);
        
        //int[] countResult = counterResult(); 
	
       // return null;
       List<List<SimulationResult>> ret = new LinkedList();
       List<SimulationResult> innerRet = new LinkedList();
       innerRet.add(samplingEval.getSimResult(_ciLvl));
       ret.add(innerRet);
       return resultList;
       
    }
	
	public int[] counterResult(){
		
		
		int[] a =new int[3];
		
		a[0] = tr1_sum;
		a[1] = tr2_sum;
		a[2] = cb1_sum;
		
		System.out.print("the arraylist of results are : ");
		System.out.println(Arrays.toString(a));
		return a;
		
	}
    public int[] counterResultDummy(){


        int[] a =new int[3];

        a[0] = 390;
        a[1] = 530;
        a[2]= 18;

        System.out.print("the arraylist of results are : ");
        System.out.println(Arrays.toString(a));
        return a;

    }
	
	public List<String> gettercutset(List<String> _cutSet, double _relativOcc){
		
		RelativeCutSetVal getter = new RelativeCutSetVal(_cutSet, _relativOcc);
		List<String> Gcutset = getter.getCutSets();
		
		
	 return Gcutset;
	}
	
	
    /**
     * \executes a parallel simulation
     *
     * This method is responsible for generating the simulation result. From the {@link ModelTranslatorStub} new
     * instances of the {@code ISampler} object from the {@code ModelTranslatorStub} are generated and the simulation
     * executed. For the simulation, {@code _simThreads} threads are generated for the simulation in parallel.
     *
     * @param _noSamplesPerRun
     * @param _lPath
     * @param _ciLvl
     * @param _sampled
     * @param _modelContructor
     * @param _simThreads
     * @return
     */
    public synchronized List<List<SimulationResult>> simulatePar(final List<Integer> _noSamplesPerRun, final int _lPath, CILevel _ciLvl,
                                        List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor,
                                        int _simThreads) {

        List<List<SamplingEvaluator>> samplingEval = new LinkedList<>();
        int diffBatchSizes = _noSamplesPerRun.size();
        List<List<SimulationResult>> simResults = new LinkedList<>();

        // init all the lists of lists
        for (int i=0; i < diffBatchSizes; i++){
            samplingEval.add(new LinkedList<SamplingEvaluator>());
            samplingEval.get(i).add(new SamplingEvaluator(_sampled));
            simResults.add(new LinkedList<>());
        }

        List<Callable<SamplingResult>> tasks = new ArrayList<Callable<SamplingResult>>();
//        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
//        _sampled.toArray(tmp);
        int sampleNum = _noSamplesPerRun.get(diffBatchSizes-1);
        for (int i = 0; i < sampleNum; i++) {
            Callable<SamplingResult> c = () -> {
//                ISampler path = new FFB(tmp);//_modelContructor.getPathSamplerClass(_sampled);
                ISampler path = _modelContructor.getPathSamplerClass(_sampled);
                SamplingResult ret = path.run(_lPath);
//                if(ret.getProb().compareTo(BigDecimal.ZERO) > 0) {
//                    String ps = ((FFB) path).getPathString();
//                    if (pathsMap.containsKey(ps)) {
//                        pathsMap.put(ps, pathsMap.get(ps) + 1);
//                    }
//                }
                return ret;
            };
            tasks.add(c);
        }

        ExecutorService exec = Executors.newFixedThreadPool(_simThreads);
        int sno = 1;
        int[] ptrSEval = new int[samplingEval.size()]; // zeros as init entries a guaranteed by Java spec
        Integer[] batchSamSize = new Integer[_noSamplesPerRun.size()];
        _noSamplesPerRun.toArray(batchSamSize);
        try {
            List<Future<SamplingResult>> results = exec.invokeAll(tasks);
            for (Future<SamplingResult> fr : results) {
                try {
                    //check if the number of elements for the smallest batch is reached. Therefore, it is important that
                    //that the smallest batch size is a factor of the others
                    if(sno % batchSamSize[0] == 0){
                        samplingEval.get(0).add(new SamplingEvaluator(_sampled));
                        simResults.get(0).add(samplingEval.get(0).get(ptrSEval[0]).getSimResult(_ciLvl));
                        ptrSEval[0]++;
                        for (int i = 1; i < diffBatchSizes-1; i++){
                            if(sno % batchSamSize[i] == 0){
                                simResults.get(i).add(samplingEval.get(i).get(ptrSEval[i]).getSimResult(_ciLvl));
                                samplingEval.get(i).add(new SamplingEvaluator(_sampled));
                                ptrSEval[i]++;
                            }
                        }
                    }
                    for(int i=0; i < diffBatchSizes; i++){
                        samplingEval.get(i).get(ptrSEval[i]).addResult(fr.get());
                    }
                    sno++;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } catch (ExecutionException e) {
                    e.printStackTrace();
                }
            }
            simResults.get(diffBatchSizes-1).add(samplingEval.get(diffBatchSizes-1).get(ptrSEval[diffBatchSizes-1]).getSimResult(_ciLvl));
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            exec.shutdown();
        }

        return simResults;
    }


    /**
     * \brief Checks whether the specification is a bounded finally
     *
     * This method validates whether the first specification of the model is Bounded Finally Specification.
     *
     * @param _system   {@code SamlSystem} to be analyzed
     * @return  true if the specification is a Bounded Finally
     */
    boolean checkForRightSpec(SamlSystem _system) {
        List<Spec> specs = _system.getAst().getSpec();
        System.out.println(specs);
        if (specs.size() > 1) {
            System.err.println("Saml model contains too many specifications!");
            return false;
        }
        if (!(specs.get(0).getContent() instanceof BoundedFinally)) {
            System.err.println("Specification of wrong type. Only bounded finally is supported!");
            return false;
        }
        return true;
    }


    /**
     * \brief generate equal distributed probability array
     *
     * This method generates an array of equally distributed probabilities. The set of probabilities belong to the same
     * probabilistic transition are derived from the correlations array from the probabilistic retriever {@ref r}.
     *
     * @param r {@code ProbabilisticAssignmentRetriever} containing the information derived from the system model
     * @return  array with equally distributed probabilities
     */
    BigDecimal[] setupProbs(ProbabilisticAssignmentRetriever r) {
        ArrayList<BigDecimal> ret = new ArrayList<>();
        int ptr = 0, lastDistNo = r.getCorrelations().get(0), lastProIdx = 0;
        for (int i = 1; i <= r.getCorrelations().size(); i++) {
            if (i != r.getCorrelations().size() && r.getCorrelations().get(i) == lastDistNo) {
                lastDistNo = r.getCorrelations().get(i);
                continue;
            } else {
                double even = (double) 1 / (i - lastProIdx);
                for (; lastProIdx < i; lastProIdx++) {
                    ret.add(new BigDecimal(even));
                }
                if (i < r.getCorrelations().size()) {
                    lastDistNo = r.getCorrelations().get(i);
                }
            }
        }
        BigDecimal[] returnArray = new BigDecimal[ret.size()];
        ret.toArray(returnArray);
        return returnArray;
    }

    void writToFile(String _filePath, Appendable _out) throws IOException {
        Path outPath = Paths.get(_filePath);
        if(Files.notExists(outPath)){
            outPath = Files.createFile(outPath);
        }
        BufferedWriter writer = new BufferedWriter(new FileWriter(outPath.toFile()));

        try {
            writer.write(_out.toString());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NullPointerException e){
            e.printStackTrace();
        }finally {
            writer.close();
        }
    }
}