package de.ovgu.cse.montecarlosimulator.utils;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.*;
import org.eclipse.xtext.EcoreUtil2;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * \brief Helper class for retrieving all necessary information of <code>ProbabilisticAssignments<\code> contained in a
 * model under test.
 * 
 * 
 * @author Tim Gonschorek
 *
 */
public class ProbabilisticAssignmentRetriever {
    /** number of 'real' probabilistic assignments for defining all array sizes*/
	private int arraySize;
	/** Index pointer for the current probabilstic assignments*/
	private int trIdx = 1; // we have to start with one since this is required by the ISTO
    private List<ProbabilisticAssignments> tmpProbAsS;
    /** generated probabilistic assignments */
    private List<ProbabilisticAssignment> realProbs;
    /** the indices of <code>correlations<\code>, <code>probabilities<\code>, and <code>probID<\code> correlates, i.e.,
     *  identify the same <code>ProbabilsiticAssignments<\code> */
    /** all <code>ProbabilisticAssignment<\code> that belongs to the same <code>ProbabilisticAssignments<\code> node, 
     *  i.e, sums up to one get the same value as entry*/
    private List<Integer> correlations;
    /** probability values of the correlating <code>ProbabilisticAssignment<\code> elements */
    private List<BigDecimal> probabilities;
    /** get <code>ProbabilisticAssignment<\code> from the index */
    private ProbabilisticAssignment[] probID;
    private List<NondeterministicAssignments> tmpNDetAsS;
    private NondeterministicAssignment[] NDetID;
    private List<NondeterministicAssignment> realNDets;
    private Map<String, List<NondeterministicAssignment>> componentNDetAssignments;
    private Map<String, List<Integer>> componentNDetID;
    private String[] componentID;
    private Map<String, ArrayList<ArrayList<Integer>>> componentWiseNDetID;
    private int componentCount;
    /**
     * 
     * @param transformed <code>SamlSystem<\code> where to compute the information from
     */
    public ProbabilisticAssignmentRetriever(SamlSystem transformed){
        //count the number of probabilistic transitions that are really part of the model but not a wrapper for parenthesis
        this.arraySize = 0; //EcoreUtil2.getAllContentsOfType(transformed.getAst(), ProbabilisticAssignmentImpl.class).size();
        this.tmpProbAsS = EcoreUtil2.getAllContentsOfType(transformed.getAst(), ProbabilisticAssignments.class);
        this.realProbs = new ArrayList<>();
        this.correlations = new ArrayList<>();
        this.probabilities = new ArrayList<>();
        this.tmpNDetAsS = EcoreUtil2.getAllContentsOfType(transformed.getAst(), NondeterministicAssignments.class);
        this.realNDets = new ArrayList<>();
        
        this.componentNDetAssignments = new HashMap<String, List<NondeterministicAssignment>>();
        this.componentNDetID = new HashMap<String, List<Integer>>();
        this.componentWiseNDetID = new HashMap<String, ArrayList<ArrayList<Integer>>>();
        componentCount = transformed.getAst().getContent().getComponent().size();
    }

    
    /**
     * \brief fills all the relevant arrays with the information derived from the <code>SamlSystem<\code>
     */
    public void retrieveProbabilisticAssignments(){
        int k = 0;

        //retreieve information on probabilistic assignments from the system model
        for(ProbabilisticAssignments tmpProbA : this.tmpProbAsS){
            if(!tmpProbA.isIgnored()){
                for (ProbabilisticAssignment tmpProb : tmpProbA.getProbabilisticAssignment()) {
                    if(!tmpProb.isIgnored() && ValueParseHelper.getProbabilityValue(tmpProb).compareTo(BigDecimal.ONE) < 0
                            && ValueParseHelper.getProbabilityValue(tmpProb).compareTo(BigDecimal.ZERO) > 0) {
                        realProbs.add(tmpProb);
                        StringBuffer tmp = new StringBuffer();
//                        try {
//                            //SamlAstHelper.serializeSamlAst(tmpProb, tmp);
//                            //System.out.println(tmp);
//                        } catch (IOException e) {
//                            e.printStackTrace();
//                        }
                        correlations.add(this.trIdx);
                        probabilities.add(ValueParseHelper.getProbabilityValue(tmpProb));
                        this.arraySize++;
                        k++;
                    }
                }
                this.trIdx++;
            }
        }

        this.probID = new ProbabilisticAssignment[arraySize];//realProbs.toArray(new ProbabilisticAssignment[arraySize]);
        k = 0;
        for (ProbabilisticAssignment p: this.realProbs) {
            this.probID[k++] = p;
        }
    }
    public void retrieveNondeterministicAssignments() {
    int k = 0;
    int j = 0;
    int w = 0;
    boolean w_first = true;
    componentID = new String[componentCount];
    for (NondeterministicAssignments tmpNDetA : tmpNDetAsS) {
    	
		
    	if (!tmpNDetA.isIgnored()) {
    		w=0;
    		w_first = true;
    		for (NondeterministicAssignment tmpNDet : tmpNDetA.getNondeterministicAssignment()) {
    			
    			if (tmpNDet.isIgnored()) {
    				IgnorableNode tmp = (IgnorableNode)tmpNDet.getRelayTarget();
    				while (tmp.isIgnored()) {
    					tmp = (IgnorableNode) tmp.getRelayTarget();
    				}
    				tmpNDet = (NondeterministicAssignment) tmp;
    			}
    			if (!tmpNDet.isIgnored()) {
    				realNDets.add(tmpNDet);

    				
    				String component = SamlAstHelper.getFQN(tmpNDet);
    				
    				//TODO: componentNDetAssignments und componentWiseNDetID aufspalten
    				if (this.componentNDetAssignments.containsKey(component)) {
    					componentNDetAssignments.get(component).add(tmpNDet);
    					componentNDetID.get(component).add(k);
    					componentWiseNDetID.get(component).get(componentWiseNDetID.get(component).size()-1).add(w);
    				} else {
    					
    					componentNDetAssignments.put(component, new ArrayList<NondeterministicAssignment>());
    					componentNDetAssignments.get(component).add(tmpNDet);
    					componentNDetID.put(component, new ArrayList<Integer>());
    					componentNDetID.get(component).add(k);
    					if (w_first) {
    						componentWiseNDetID.put(component, new ArrayList<ArrayList<Integer>>());
    						w_first = false;
    					}
    					componentWiseNDetID.get(component).add(new ArrayList<Integer>());
    					componentWiseNDetID.get(component).get(componentWiseNDetID.get(component).size()-1).add(w);
    					componentID[j] = component;
    					j++;
    					
    				}
    				k++;
    				w++;
    			}
    		}
    	}     	
    }
    NDetID = new NondeterministicAssignment[k];
    for (int i = 0; i < k; i++) {
    	NDetID[i] = realNDets.get(i);
    }
    
    
    }

    public int getNumProbabilisticAss(){
        return this.arraySize;
    }

    public List<ProbabilisticAssignment> getRealProbs(){
        return this.realProbs;
    }

    public ProbabilisticAssignment[] getProbID(){
        return this.probID;
    }

    public List<BigDecimal> getProbabilities(){
        return this.probabilities;
    }

    public List<Integer> getCorrelations(){
        return this.correlations;
    }

	public NondeterministicAssignment[] getNDetID() {
//		return (NondeterministicAssignment[]) this.realNDet.toArray();
		return NDetID;
	}
	
	public List<List<NondeterministicAssignment>> getComponentAssignments(){
		List<List<NondeterministicAssignment>> result = new ArrayList<>();
		for (int i = 0; i < componentCount; i++) {
			result.add(componentNDetAssignments.get(componentID[i]));
		}
		return result;
	}
	
	public List<List<Integer>> getComponentAssignmentID(){
		List<List<Integer>> result = new ArrayList<>();
		for (int i = 0; i < componentCount; i++) {
			result.add(componentNDetID.get(componentID[i]));
		}
		return result;
	}

	public Map<String, List<Integer>> getComponentNDetID() {
		return componentNDetID;
	}
	
	public Map<String, ArrayList<ArrayList<Integer>>> getComponentWiseNDetID(){
		return componentWiseNDetID;
	}
}
