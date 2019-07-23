package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.optimizer.GoalVarFuncDefinition;


import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class HeuristicEvaluator implements IEvaluatorTest {
    private List<List<BigDecimal>> permuter = new LinkedList<>();
    private List<BigDecimal> probs;
    private List<int[]> witnessPaths = new LinkedList<>();
    private BigDecimal[] relPathProbwWeights;
    private String resolution;
    private Semaphore semaphore;
    private Semaphore semaphoreCnt;
    private int cnt = 0;
    private int totalCnt;
    private int ptrHighWitnessPath;


    HeuristicEvaluator(List<Integer> _probCorrespondingAssId, List<BigDecimal> _probs, List<int[]> _witnessPaths,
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
        List<List<BigDecimal>> permuterTmp = new LinkedList<>();

        while (ptrDistMap < _probCorrespondingAssId.size()) {
            if (_probCorrespondingAssId.get(ptrDistMap) > _probCorrespondingAssId.get(ptrDistMap - 1)) {
                int noProbs = ptrDistMap - ptrLastNewDist;
                BigDecimal[] tmpProbs = new BigDecimal[noProbs];
                for (int i = 0; i < noProbs; i++) {
                    tmpProbs[i] = new BigDecimal(resolution);
                }
                while (incrementProbArray(tmpProbs)) {
                    permuter.add(new LinkedList<BigDecimal>(Arrays.asList(tmpProbs)));
                }
                ptrLastNewDist = ptrDistMap;
                break;
            }
            ptrDistMap++;
        }

        ptrDistMap++;
        while (ptrDistMap < _probCorrespondingAssId.size()) {
            if (_probCorrespondingAssId.get(ptrDistMap) > _probCorrespondingAssId.get(ptrDistMap - 1)
                    || ptrDistMap + 1 == _probCorrespondingAssId.size()) {
                if (ptrDistMap + 1 == _probCorrespondingAssId.size()) {
                    ptrDistMap++;
                }
                int noProbs = ptrDistMap - ptrLastNewDist;
                BigDecimal[] tmpProbs = new BigDecimal[noProbs];
                for (int i = 0; i < noProbs; i++) {
                    tmpProbs[i] = new BigDecimal(resolution);
                }
                while (incrementProbArray(tmpProbs)) {
                    for (List<BigDecimal> probVector : permuter) {
                        List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>(probVector);
                        tmpProbList.addAll(Arrays.asList(tmpProbs));
                        permuterTmp.add(tmpProbList);
                    }
                }
                ptrLastNewDist = ptrDistMap;
                permuter.clear();
                permuter.addAll(permuterTmp);
                permuterTmp.clear();
            }
            ptrDistMap++;
        }
    }

    protected boolean incrementProbArray(BigDecimal[] _probArray) {
        BigDecimal max =
                BigDecimal.ONE.subtract(new BigDecimal(resolution).multiply(new BigDecimal(_probArray.length - 1)));

        int ptrArray = _probArray.length - 1;
        do {
            if (ptrArray < 0) {
                return false;
            }
            if (_probArray[ptrArray].compareTo(max) <= 0) {
                _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution));
            } else {
                _probArray[ptrArray] = new BigDecimal(resolution);
                ptrArray = ptrArray - 1;
                if (ptrArray < 0) {
                    return false;
                }
                _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal(resolution));
            }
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
        int it = 0;
        totalCnt = permuter.size();

        permuter.parallelStream().forEach(p -> {
            try {
                runFct(p, _out);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        return true;
    }

    public void runFct(List<BigDecimal> _testProbs, Appendable _out) throws IOException {
        BigDecimal varFctVal = GoalVarFuncDefinition.funVariance(probs,
                                                                 _testProbs,
                                                                 witnessPaths, relPathProbwWeights);

        BigDecimal highestPathProb = PathHelper.calcPathWeight(witnessPaths.get(ptrHighWitnessPath), _testProbs);

        try {
            semaphore.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        {
            _out.append(varFctVal.toEngineeringString()).append(",");
            _out.append(highestPathProb.toEngineeringString());
            for (BigDecimal it2 : _testProbs) {
                _out.append(",").append(it2.toEngineeringString());
            }
            _out.append(System.lineSeparator());
        }
        semaphore.release();
        try {
            semaphoreCnt.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        cnt++;
        System.out.print(cnt + "\\" + totalCnt + "\r");
        semaphoreCnt.release();
    }

}
