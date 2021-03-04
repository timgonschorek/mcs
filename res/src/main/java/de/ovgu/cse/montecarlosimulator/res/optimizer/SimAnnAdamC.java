package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class SimAnnAdamC implements IOptimizer{

    private int[][] m_paths;
    private int[] m_dist;
    String alpha, beta1, beta2, minBorder, epsilon;
    static {
        try{
            String pathToAdd = System.getProperty("user.dir");
            MethodHandles.Lookup cl = MethodHandles.privateLookupIn(ClassLoader.class, MethodHandles.lookup());
            VarHandle sys_paths = cl.findStaticVarHandle(ClassLoader.class, "usr_paths", String[].class);
            //get array of paths
            final String[] paths = (String[]) sys_paths.get();
    //            System.out.println(paths[0]);
            //add the new path
            final String[] newPaths = Arrays.copyOf(paths, paths.length + 1);
            newPaths[newPaths.length-1] = pathToAdd;
            sys_paths.set(newPaths);
    //            System.out.println(System.getProperty("user.dir"));
    //            System.out.println(System.getProperty("java.library.path"));
            System.setProperty("java.library.path", System.getProperty("java.library.path") + ";" + ".");
    //            System.out.println(System.getProperty("java.library.path"));

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        System.loadLibrary("mcsopti");
    }

    public SimAnnAdamC(String _alpha, String _beta1, String _beta2, String _minBorder,
                         List<Integer> _dist, List<int[]> _paths,
                       String _convergenceEpsilon, boolean _v){
        m_paths = new int[_paths.size()][_paths.get(0).length];
        for(int i=0; i < _paths.size(); i++){
            for(int j=0; j < _paths.get(0).length; j++){
                m_paths[i][j] = _paths.get(i)[j];
            }
        }

        m_dist = new int[_dist.size()];
        int idx = 0;
        for(int val : _dist){
            m_dist[idx++] = val;
        }
        alpha = _alpha;
        beta1 = _beta1;
        beta2 = _beta2;
        minBorder = _minBorder;
        epsilon = _convergenceEpsilon;
    }

    private native String[] get_optimized_probs(int[][] _paths, String probs, String _alpha, String _beta1, String _beta2,
                                                String _epsilon, String _min_border, int[] _dist, int _runs);

    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        String newProbs = _pNew[0].toPlainString();

        for(int i=1; i < _pNew.length; i++){
            newProbs += "," + _pNew[i].toPlainString();
        }

        String[] retVal = get_optimized_probs(m_paths, newProbs, alpha, beta1, beta2, epsilon, minBorder, m_dist, _maxItCnt);

        int idx = 0;
        for(String val : retVal){
//            System.out.println(retVal[idx]);
            _pNew[idx++] = new BigDecimal(val);
        }

        return new BigDecimal(retVal[0]);
    }
}
