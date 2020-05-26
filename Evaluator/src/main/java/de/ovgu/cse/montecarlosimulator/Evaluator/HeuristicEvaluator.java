<<<<<<< HEAD
package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinition;


import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.stream.Collectors;

import static java.lang.Thread.sleep;

public class HeuristicEvaluator implements IEvaluatorTest {
    private final BigDecimal[] relPathProbwWeights;
    private List<List<List<BigDecimal>>> permuter = new ArrayList<>();
    private List<BigDecimal> probs;
    private List<int[]> witnessPaths = new LinkedList<>();
    private List<Integer> maxElements = new ArrayList<>();
    private String resolution;
    private Semaphore semaphore;
    private Semaphore semaphoreCnt;
    private int cnt = 0;
    private int success;
    private int totalCnt;
    private int ptrHighWitnessPath;


    HeuristicEvaluator(List<Integer> _probCorrespondingAssId, List<BigDecimal> _probs, List<int[]> _witnessPaths,
                       BigDecimal[] _relPathProbwWeights, int _ptrHighWitnessPath, String _probResolution) {
        this(_probCorrespondingAssId, _probs, _probCorrespondingAssId.stream().distinct().collect(Collectors.toList()), _witnessPaths, _relPathProbwWeights, _ptrHighWitnessPath, _probResolution);

    }
        HeuristicEvaluator(List<Integer> _probCorrespondingAssId, List<BigDecimal> _probs, List<Integer> _assIdOfInterest, List<int[]> _witnessPaths,
                BigDecimal[] _relPathProbwWeights, int _ptrHighWitnessPath, String _probResolution) {
        this.probs = _probs;
        this.witnessPaths = _witnessPaths;
        this.relPathProbwWeights = _relPathProbwWeights;
        this.resolution = _probResolution;
        this.semaphore = new Semaphore(1);
        this.semaphoreCnt = new Semaphore(1);
        this.ptrHighWitnessPath = _ptrHighWitnessPath;

        int ptrDistMap = 1;
        int ptrLastNewDist = 0;

        List<List<BigDecimal>> permuterTmp = new ArrayList<>();



        while (ptrDistMap < _probCorrespondingAssId.size()) {
//            while(!_assIdOfInterest.contains(_probCorrespondingAssId.get(ptrDistMap - 1))){
//                ptrLastNewDist = ptrDistMap;
//                ptrDistMap++;
//            }
            if (_probCorrespondingAssId.get(ptrDistMap) > _probCorrespondingAssId.get(ptrDistMap - 1)) {
                int noProbs = ptrDistMap - ptrLastNewDist;
                BigDecimal[] tmpProbs = new BigDecimal[noProbs];
                if(_assIdOfInterest.contains(_probCorrespondingAssId.get(ptrDistMap - 1))) {
                    for (int i = 0; i < noProbs; i++) {
                        tmpProbs[i] = new BigDecimal(resolution);
                    }
                    while (incrementProbArray(tmpProbs)) {
                        List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>();
                        tmpProbList.addAll(Arrays.asList(tmpProbs));
                        permuterTmp.add(tmpProbList);
                    }
                }else{
                    for (int i = 0; i < noProbs; i++) {
                        tmpProbs[i] = this.probs.get(ptrLastNewDist + i);
                    }
                    List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>();
                    tmpProbList.addAll(Arrays.asList(tmpProbs));
                    permuterTmp.add(tmpProbList);
                }
                permuter.add(new ArrayList<>(permuterTmp));
                maxElements.add(permuterTmp.size());
                permuterTmp.clear();
                ptrLastNewDist = ptrDistMap;
                break;
            }
            ptrDistMap++;
        }

        ptrDistMap++;
        while (ptrDistMap < _probCorrespondingAssId.size()) {
//            while(!_assIdOfInterest.contains(_probCorrespondingAssId.get(ptrDistMap - 1)) && ptrDistMap < _probCorrespondingAssId.size()){
//                ptrLastNewDist = ptrDistMap;
//                ptrDistMap++;
//            }
            if (ptrDistMap >= _probCorrespondingAssId.size()){
                break;
            }
            //search for a new distribution id for clustering the probabilistic transitions or we reached the last element
            if (_probCorrespondingAssId.get(ptrDistMap) > _probCorrespondingAssId.get(ptrDistMap - 1)
                    || ptrDistMap + 1 == _probCorrespondingAssId.size()) {

                if (ptrDistMap + 1 == _probCorrespondingAssId.size()) {
                    ptrDistMap++;
                }
                // number of probabilistic transition of the current distribution
                int noProbs = ptrDistMap - ptrLastNewDist;
                BigDecimal[] tmpProbs = new BigDecimal[noProbs];
                if(_assIdOfInterest.contains(_probCorrespondingAssId.get(ptrDistMap - 1))) {
                    for (int i = 0; i < noProbs; i++) {
                        tmpProbs[i] = new BigDecimal(resolution);
                    }
                    while (incrementProbArray(tmpProbs)) {
                        List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>();
                        tmpProbList.addAll(Arrays.asList(tmpProbs));
                        permuterTmp.add(tmpProbList);
                    }
                }else{
                    for (int i = 0; i < noProbs; i++) {
                        tmpProbs[i] = this.probs.get(ptrLastNewDist + i);
                    }
                    List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>();
                    tmpProbList.addAll(Arrays.asList(tmpProbs));
                    permuterTmp.add(tmpProbList);
                }

                ptrLastNewDist = ptrDistMap;
                permuter.add(new ArrayList<>(permuterTmp));
                maxElements.add(permuterTmp.size());
                permuterTmp.clear();
            }
            ptrDistMap++;
        }
          //  permuter.stream().forEach( f -> System.out.print(f));
    }

    protected boolean incrementProbArray(BigDecimal[] _probArray) {
        BigDecimal max =
                BigDecimal.ONE.subtract(new BigDecimal(resolution).multiply(new BigDecimal(_probArray.length - 1)).multiply(BigDecimal.valueOf(0.1)));
        int ptrArray = _probArray.length - 1;
        do {
            if (ptrArray < 0) {
                return false;
            }
            if (_probArray[ptrArray].compareTo(max) <= 0) {
//                if(_probArray[ptrArray].compareTo(BigDecimal.valueOf(0.9)) >= 0)
//                    _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution).multiply(BigDecimal.valueOf(0.1)));
//                else
                    _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution));
            } else {
                _probArray[ptrArray] = new BigDecimal(resolution).multiply(BigDecimal.valueOf(0.1));
                ptrArray = ptrArray - 1;
                if (ptrArray < 0) {
                    return false;
                }
                if(_probArray[ptrArray].compareTo(BigDecimal.valueOf(0.1)) < 0 || _probArray[ptrArray].compareTo(BigDecimal.valueOf(0.9)) >= 0)
                    _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution).multiply(BigDecimal.valueOf(0.1)));
                else
                    _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution));            }
        } while (sumProbArray(_probArray, 0).compareTo(new BigDecimal("1")) > 0);
        _probArray[_probArray.length - 1] = new BigDecimal("1").subtract(sumProbArray(_probArray, 1));
        return true;
    }

    private static BigDecimal sumProbArray(BigDecimal[] _probArray, int _tailOffset) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = 0; i < _probArray.length - _tailOffset; i++) {
            sum = sum.add(_probArray[i]);
        }
        return sum;
    }

    @Override
    public boolean startTest(Appendable _out) {
        int it = 0, batchCnt = 0;
        totalCnt = 1;
        List<List<BigDecimal>> permBatch = new LinkedList<>();
        List<BigDecimal> permCollector = new LinkedList<>();
        int permk = permuter.size();
        int [] permHelper = new int[permk];
        for(int i=0; i < permHelper.length; i++){
            permHelper[i] = 0;
            totalCnt *= maxElements.get(i);
        }

        int incPtr = 0;
        for(int i=0; i < totalCnt; i++ ){
            for (int k=0; k < permk; k++){
                permCollector.addAll(permuter.get(k).get(permHelper[k]));
                if(k==incPtr){
                    if (permHelper[k] < maxElements.get(k)-1){
                        permHelper[k]++;
                        incPtr=0;
                    }
                    else {
                        if (incPtr < permk -1){
                            incPtr++;
                            permHelper[k] = 0;
                        }else{
                            return true;
                        }
                    }
                }
            }
            permBatch.add(new LinkedList<>(permCollector));
            permCollector = new LinkedList<>();

            if (i % 1000000 == 0 || i + 2 == totalCnt){
//                for (List<BigDecimal> testProbs : permBatch){
//                    System.out.print("Probs: [");
//                    for(BigDecimal tmpprob : testProbs){
//                        System.out.print(tmpprob);
//                        System.out.print(", ");
//                    }
//                    System.out.println("]");
//                }
//                System.out.println("Batch no " + batchCnt++);
//                System.out.println(permBatch.size());
                permBatch.parallelStream().forEach(p -> {
                    try {
                        runFct(p, _out);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                });
                try {
                    sleep(30000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                permBatch.clear();

            }
        }
        return true;
    }

    public void runFct(List<BigDecimal> _testProbs, Appendable _out) throws IOException {
        BigDecimal varFctVal = GoalVarFuncDefinition.funVariance(probs,
                                                                 _testProbs,
                                                                 witnessPaths, relPathProbwWeights);
//        System.out.println(varFctVal.toEngineeringString());

        StringBuilder resultString = new StringBuilder();
        BigDecimal highestPathProb = PathHelper.calcPathWeight(witnessPaths.get(ptrHighWitnessPath), _testProbs);
//        if (highestPathProb.compareTo(BigDecimal.valueOf(0.000000001)) < 0)
//            return;
//        {
//            success++;
        resultString.append(varFctVal.setScale(21, RoundingMode.HALF_DOWN)).append(",");
        resultString.append(highestPathProb.setScale(21, RoundingMode.HALF_DOWN));
        for (BigDecimal it2 : _testProbs) {
            resultString.append(",").append(it2.toEngineeringString());
        }
        resultString.append(System.lineSeparator());
        _out.append(resultString);
//        }

        try {
            semaphoreCnt.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        cnt++;
        System.out.print(success + "(" + cnt + ")\\" + totalCnt + "\r");
        semaphoreCnt.release();

    }

}
=======
package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinition;


import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.stream.Collectors;

import static java.lang.Thread.sleep;

public class HeuristicEvaluator implements IEvaluatorTest {
    private final BigDecimal[] relPathProbwWeights;
    private List<List<List<BigDecimal>>> permuter = new ArrayList<>();
    private List<BigDecimal> probs;
    private List<int[]> witnessPaths = new LinkedList<>();
    private List<Integer> maxElements = new ArrayList<>();
    private String resolution;
    private Semaphore semaphore;
    private Semaphore semaphoreCnt;
    private int cnt = 0;
    private int success;
    private int totalCnt;
    private int ptrHighWitnessPath;


    HeuristicEvaluator(List<Integer> _probCorrespondingAssId, List<BigDecimal> _probs, List<int[]> _witnessPaths,
                       BigDecimal[] _relPathProbwWeights, int _ptrHighWitnessPath, String _probResolution) {
        this(_probCorrespondingAssId, _probs, _probCorrespondingAssId.stream().distinct().collect(Collectors.toList()), _witnessPaths, _relPathProbwWeights, _ptrHighWitnessPath, _probResolution);

    }
        HeuristicEvaluator(List<Integer> _probCorrespondingAssId, List<BigDecimal> _probs, List<Integer> _assIdOfInterest, List<int[]> _witnessPaths,
                BigDecimal[] _relPathProbwWeights, int _ptrHighWitnessPath, String _probResolution) {
        this.probs = _probs;
        this.witnessPaths = _witnessPaths;
        this.relPathProbwWeights = _relPathProbwWeights;
        this.resolution = _probResolution;
        this.semaphore = new Semaphore(1);
        this.semaphoreCnt = new Semaphore(1);
        this.ptrHighWitnessPath = _ptrHighWitnessPath;

        int ptrDistMap = 1;
        int ptrLastNewDist = 0;

        List<List<BigDecimal>> permuterTmp = new ArrayList<>();



        while (ptrDistMap < _probCorrespondingAssId.size()) {
//            while(!_assIdOfInterest.contains(_probCorrespondingAssId.get(ptrDistMap - 1))){
//                ptrLastNewDist = ptrDistMap;
//                ptrDistMap++;
//            }
            if (_probCorrespondingAssId.get(ptrDistMap) > _probCorrespondingAssId.get(ptrDistMap - 1)) {
                int noProbs = ptrDistMap - ptrLastNewDist;
                BigDecimal[] tmpProbs = new BigDecimal[noProbs];
                if(_assIdOfInterest.contains(_probCorrespondingAssId.get(ptrDistMap - 1))) {
                    for (int i = 0; i < noProbs; i++) {
                        tmpProbs[i] = new BigDecimal(resolution);
                    }
                    while (incrementProbArray(tmpProbs)) {
                        List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>();
                        tmpProbList.addAll(Arrays.asList(tmpProbs));
                        permuterTmp.add(tmpProbList);
                    }
                }else{
                    for (int i = 0; i < noProbs; i++) {
                        tmpProbs[i] = this.probs.get(ptrLastNewDist + i);
                    }
                    List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>();
                    tmpProbList.addAll(Arrays.asList(tmpProbs));
                    permuterTmp.add(tmpProbList);
                }
                permuter.add(new ArrayList<>(permuterTmp));
                maxElements.add(permuterTmp.size());
                permuterTmp.clear();
                ptrLastNewDist = ptrDistMap;
                break;
            }
            ptrDistMap++;
        }

        ptrDistMap++;
        while (ptrDistMap < _probCorrespondingAssId.size()) {
//            while(!_assIdOfInterest.contains(_probCorrespondingAssId.get(ptrDistMap - 1)) && ptrDistMap < _probCorrespondingAssId.size()){
//                ptrLastNewDist = ptrDistMap;
//                ptrDistMap++;
//            }
            if (ptrDistMap >= _probCorrespondingAssId.size()){
                break;
            }
            //search for a new distribution id for clustering the probabilistic transitions or we reached the last element
            if (_probCorrespondingAssId.get(ptrDistMap) > _probCorrespondingAssId.get(ptrDistMap - 1)
                    || ptrDistMap + 1 == _probCorrespondingAssId.size()) {

                if (ptrDistMap + 1 == _probCorrespondingAssId.size()) {
                    ptrDistMap++;
                }
                // number of probabilistic transition of the current distribution
                int noProbs = ptrDistMap - ptrLastNewDist;
                BigDecimal[] tmpProbs = new BigDecimal[noProbs];
                if(_assIdOfInterest.contains(_probCorrespondingAssId.get(ptrDistMap - 1))) {
                    for (int i = 0; i < noProbs; i++) {
                        tmpProbs[i] = new BigDecimal(resolution);
                    }
                    while (incrementProbArray(tmpProbs)) {
                        List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>();
                        tmpProbList.addAll(Arrays.asList(tmpProbs));
                        permuterTmp.add(tmpProbList);
                    }
                }else{
                    for (int i = 0; i < noProbs; i++) {
                        tmpProbs[i] = this.probs.get(ptrLastNewDist + i);
                    }
                    List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>();
                    tmpProbList.addAll(Arrays.asList(tmpProbs));
                    permuterTmp.add(tmpProbList);
                }

                ptrLastNewDist = ptrDistMap;
                permuter.add(new ArrayList<>(permuterTmp));
                maxElements.add(permuterTmp.size());
                permuterTmp.clear();
            }
            ptrDistMap++;
        }
          //  permuter.stream().forEach( f -> System.out.print(f));
    }

    protected boolean incrementProbArray(BigDecimal[] _probArray) {
        BigDecimal max =
                BigDecimal.ONE.subtract(new BigDecimal(resolution).multiply(new BigDecimal(_probArray.length - 1)).multiply(BigDecimal.valueOf(0.1)));
        int ptrArray = _probArray.length - 1;
        do {
            if (ptrArray < 0) {
                return false;
            }
            if (_probArray[ptrArray].compareTo(max) <= 0) {
//                if(_probArray[ptrArray].compareTo(BigDecimal.valueOf(0.9)) >= 0)
//                    _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution).multiply(BigDecimal.valueOf(0.1)));
//                else
                    _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution));
            } else {
                _probArray[ptrArray] = new BigDecimal(resolution).multiply(BigDecimal.valueOf(0.1));
                ptrArray = ptrArray - 1;
                if (ptrArray < 0) {
                    return false;
                }
                if(_probArray[ptrArray].compareTo(BigDecimal.valueOf(0.1)) < 0 || _probArray[ptrArray].compareTo(BigDecimal.valueOf(0.9)) >= 0)
                    _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution).multiply(BigDecimal.valueOf(0.1)));
                else
                    _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution));            }
        } while (sumProbArray(_probArray, 0).compareTo(new BigDecimal("1")) > 0);
        _probArray[_probArray.length - 1] = new BigDecimal("1").subtract(sumProbArray(_probArray, 1));
        return true;
    }

    private static BigDecimal sumProbArray(BigDecimal[] _probArray, int _tailOffset) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = 0; i < _probArray.length - _tailOffset; i++) {
            sum = sum.add(_probArray[i]);
        }
        return sum;
    }

    @Override
    public boolean startTest(Appendable _out) {
        int it = 0, batchCnt = 0;
        totalCnt = 1;
        List<List<BigDecimal>> permBatch = new LinkedList<>();
        List<BigDecimal> permCollector = new LinkedList<>();
        int permk = permuter.size();
        int [] permHelper = new int[permk];
        for(int i=0; i < permHelper.length; i++){
            permHelper[i] = 0;
            totalCnt *= maxElements.get(i);
        }

        int incPtr = 0;
        for(int i=0; i < totalCnt; i++ ){
            for (int k=0; k < permk; k++){
                permCollector.addAll(permuter.get(k).get(permHelper[k]));
                if(k==incPtr){
                    if (permHelper[k] < maxElements.get(k)-1){
                        permHelper[k]++;
                        incPtr=0;
                    }
                    else {
                        if (incPtr < permk -1){
                            incPtr++;
                            permHelper[k] = 0;
                        }else{
                            return true;
                        }
                    }
                }
            }
            permBatch.add(new LinkedList<>(permCollector));
            permCollector = new LinkedList<>();

            if (i % 1000000 == 0 || i + 2 == totalCnt){
//                for (List<BigDecimal> testProbs : permBatch){
//                    System.out.print("Probs: [");
//                    for(BigDecimal tmpprob : testProbs){
//                        System.out.print(tmpprob);
//                        System.out.print(", ");
//                    }
//                    System.out.println("]");
//                }
//                System.out.println("Batch no " + batchCnt++);
//                System.out.println(permBatch.size());
                permBatch.parallelStream().forEach(p -> {
                    try {
                        runFct(p, _out);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                });
                try {
                    sleep(30000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                permBatch.clear();

            }
        }
        return true;
    }

    public void runFct(List<BigDecimal> _testProbs, Appendable _out) throws IOException {
        BigDecimal varFctVal = GoalVarFuncDefinition.funVarianceTest(probs,
                                                                 _testProbs,
                                                                 witnessPaths, relPathProbwWeights);
//        System.out.println(varFctVal.toEngineeringString());

        StringBuilder resultString = new StringBuilder();
        BigDecimal highestPathProb = PathHelper.calcPathWeight(witnessPaths.get(ptrHighWitnessPath), _testProbs);
//        if (highestPathProb.compareTo(BigDecimal.valueOf(0.000000001)) < 0)
//            return;
//        {
//            success++;
        resultString.append(varFctVal.setScale(21, RoundingMode.HALF_DOWN)).append(",");
        resultString.append(highestPathProb.setScale(21, RoundingMode.HALF_DOWN));
        for (BigDecimal it2 : _testProbs) {
            resultString.append(",").append(it2.toEngineeringString());
        }
        resultString.append(System.lineSeparator());
        _out.append(resultString);
//        }

        try {
            semaphoreCnt.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        cnt++;
        System.out.print(success + "(" + cnt + ")\\" + totalCnt + "\r");
        semaphoreCnt.release();

    }

}
>>>>>>> refs/remotes/origin/develop
 