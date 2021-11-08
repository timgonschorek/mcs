package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Frprmn extends Dlinemethod{//} implements IOptimizer{

    private int iter;
    BigDecimal fret;
    BigDecimal ftol = new BigDecimal("1e-64");
    List<BigDecimal> pp;
    List<int[]> witnessPaths;

    BigDecimal m_minBorder;
    BigDecimal m_maxBorder;

    GoalVarFuncDefinition m_gvfd;

    public Frprmn(){
        this.m_probWeight = BigDecimal.ZERO;
    }

    public Frprmn(BigDecimal _probWeight, final BigDecimal[] _relPathWeigth, List<BigDecimal> _pp, List<int[]> _witnessPaths,
                  List<Integer> _p_distMap, BigDecimal _minBorder, BigDecimal _maxBorder, GoalVarFuncDefinition _gvfd) {
        this.m_probWeight = _probWeight;
        this.m_relPathProbWeight = _relPathWeigth;
        this.pp = _pp;
        this.witnessPaths = _witnessPaths;
        this.p_distMap = _p_distMap;
        this.m_minBorder = _minBorder;
        this.m_maxBorder= _maxBorder;
        this.m_gvfd = _gvfd;
        this.m_lastDistPtr = deriveLastDistIdx(_p_distMap);
    }

    private List<Integer> deriveLastDistIdx(List<Integer> pDistMap_){
        List<Integer> lstDistIdx = new ArrayList<>();
        int idx_cnt = 0;
        int lstidx = pDistMap_.get(0);

        for (int idx : pDistMap_){
            if(idx != lstidx){
                lstidx = idx;
                lstDistIdx.add(idx_cnt-1);
            }
            idx_cnt++;
        }
        lstDistIdx.add(pDistMap_.size()-1);

        return lstDistIdx;
    }


    public BigDecimal optimize(List<BigDecimal> _pNew, int _maxItCnt) {
//        double annealingTemp = m_probWeight.doubleValue() / Math.log((double)1/(double)0.9);
        double annealingTemp = m_probWeight.doubleValue() * 0.1;
        int ITMAX = _maxItCnt;
        BigDecimal EPS = new BigDecimal("1e-64");
        BigDecimal GTOL = new BigDecimal("1e-64");
        BigDecimal gg, dgg;
        int n = pp.size();
        p = new LinkedList<>(pp);
//        p = initVector(p_distMap);


        BigDecimal[] g = new BigDecimal[n];
        BigDecimal[] h = new BigDecimal[n];

        xi = new BigDecimal[n];
        BigDecimal fp = BigDecimal.ZERO;//this.m_gvfd.funVariance(pp, p, witnessPaths, this.m_relPathProbWeight);
        xi = this.m_gvfd.dfunVariance2(p, witnessPaths, m_lastDistPtr);

        for(int i=0; i < n; i++){
            g[i] = xi[i].negate();
            xi[i] = h[i] = g[i];
        }

        //SimulatedAnealing simAn = new SimulatedAnealing(this.m_probWeight, new BigDecimal("10e-9"), pp, p_distMap, witnessPaths, this.m_relPathProbWeight,1 , this.m_gvfd);

        for(int its=0; its<ITMAX; its++){
            iter = its;

            //execute the line minimization on xi
            //fret = simAn.optimize(p,100);
            System.out.println("***Iteration: " + its + " **************************");
            //p.stream().forEach(e -> System.out.print(e + "\t"));
            //System.out.println();
            fret = linmin(witnessPaths, m_minBorder, m_maxBorder, m_gvfd);

            p.stream().forEach(e -> System.out.print(e.toEngineeringString() + "\t"));
            System.out.println();
            // 2*(neuer Wert - alter Wert) <= e-8 * ( neuer Wert + alter Wert + EPS
            if(new BigDecimal(2).multiply(fret.subtract(fp).abs()).compareTo(ftol.multiply(fret.abs().add(fp.abs()).add(EPS))) < 1){
                _pNew.clear();
                _pNew.addAll(p);
                return fp;
            }

            fp=fret;
            xi = this.m_gvfd.dfunVariance2(p, witnessPaths, m_lastDistPtr);


            BigDecimal test = BigDecimal.ZERO;
            BigDecimal den = fp.max(BigDecimal.ONE);

            for(int i=0; i < n; i++) {
                BigDecimal temp = xi[i].abs().multiply(p.get(i).abs().max(BigDecimal.ONE)).divide(den,MathContext.DECIMAL64);
                if (temp.compareTo(test) > 0) {
                    test = temp;
                }
            }
            if(test.compareTo(GTOL) < 0){
                _pNew.clear();
                _pNew.addAll(p);
                return fp;
            }

            // searching in the neighborhood

            // ==> update xi
            dgg =gg = BigDecimal.ZERO;
            for (int i=0; i < n; i++){
                gg = gg.add(g[i].multiply(g[i]));
                dgg = dgg.add(xi[i].add(g[i])).multiply(xi[i]);
            }
            if(gg.compareTo(BigDecimal.ZERO) == 0){
                _pNew.clear();
                _pNew.addAll(p);
                return fp;
            }
            BigDecimal gam = dgg.divide(gg, MathContext.DECIMAL64);

            for(int i=0; i <n;i++){
                g[i] = xi[i].negate();
                xi[i] = h[i] = g[i].add(gam.multiply(h[i]));
            }
            // <== update xi

            //update temperature
        }
        System.out.println("Too many iterations! Death!!!");
        _pNew.clear();
        _pNew.addAll(p);
        return fp;
    }


    private List<BigDecimal> initVector(List<Integer> _distMap){
        ArrayList<BigDecimal> pTmp = new ArrayList<BigDecimal>(_distMap.size());
        int distId = 1;
        int ptr_distStart  = 0;
        for(int i=0; i <= _distMap.size(); i++){
            if(i == _distMap.size() || _distMap.get(i) != distId){
                BigDecimal normVal = BigDecimal.ONE.divide(new BigDecimal( i - ptr_distStart),MathContext.DECIMAL64); //mean value of derivatives
                for(; ptr_distStart < i; ptr_distStart++){
                    pTmp.add(normVal.add(BigDecimal.ZERO));
                }
                if (i<p_distMap.size())
                    distId = p_distMap.get(i);
            }
        }
        return pTmp;
    }
}