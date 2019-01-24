package de.ovgu.cse.montecarlosimulator.de.ovgu.cse.montecarlosimulator.de.ovgu.cse.montecarlosimulator.evaluation;

import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LoadPathsPermute extends LoadPaths {
    private List<String[]> m_tmp;
    /**
     * \brief basic constructor
     *
     * @param _inputFile file path to counter example file
     */
    public LoadPathsPermute(String _inputFile) throws IOException {
        super(_inputFile);
        this.m_tmp = getPaths();
    }

    public void permutePathsFromInput(int _blacklist){
        List<String[]> permutedPaths = new ArrayList<>();
        for (int i = 0; i<m_tmp.size(); i++){
            double pow = Math.pow(2, i);
            if ((_blacklist & ((int)pow)) == ((int)pow)){
                permutedPaths.add(this.m_tmp.get(i));
            }
        }
        super.setPaths(permutedPaths);
    }
    public List<String[]> getPathsTest(){
        return super.getPaths();
    }
}
