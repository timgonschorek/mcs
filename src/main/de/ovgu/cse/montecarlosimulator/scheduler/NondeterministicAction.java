package de.ovgu.cse.montecarlosimulator.scheduler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.google.common.collect.Sets;

import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignment;

public class NondeterministicAction {
	
	List<NondeterministicAssignment> assignments;
	List<Integer> ids;
	String id;
	
	//componentwise input
	public static List<NondeterministicAction> getAllActions(List<List<NondeterministicAssignment>> assignments, List<List<Integer>> ids){
		
		List<List<NondeterministicAssignment>> actionAssignments = cartesianProduct(assignments);
		List<List<Integer>> actionIDs = cartesianProduct(ids);
		
		List <NondeterministicAction> result = new ArrayList<>();
		
		for (int i =0; i < actionAssignments.size(); i++) {
			result.add(new NondeterministicAction(actionAssignments.get(i), actionIDs.get(i)));
		}
		for (int i = 0; i < assignments.size(); i++) {
			for (int j = 0; j < assignments.get(i).size(); j++) {
				List<NondeterministicAssignment> act = new ArrayList<>();//.add(assignments.get(i).get(j));
				List<Integer> id = new ArrayList<Integer>();//.add(ids.get(i).get(j));
				act.add(assignments.get(i).get(j));
				id.add(ids.get(i).get(j));
				result.add(new NondeterministicAction(act, id));
			}
		}
		return result;
		
	}
	
	public static List<String> getAllActionIDs(List<List<NondeterministicAssignment>> assignments, List<List<Integer>> ids){
		
		List<NondeterministicAction> actions = getAllActions(assignments, ids);
		
		List<String> result = new ArrayList<>();
		
		for (NondeterministicAction act : actions) {
			result.add(act.getID());
		}
		return result;
	}
	
	private static <T> List<List<T>> cartesianProduct(List<List<T>> lists) {
	    List<List<T>> resultLists = new ArrayList<List<T>>();
	    if (lists.size() == 0) {
	        resultLists.add(new ArrayList<T>());
	        return resultLists;
	    } else {
	        List<T> firstList = lists.get(0);
	        List<List<T>> remainingLists = cartesianProduct(lists.subList(1, lists.size()));
	        for (T condition : firstList) {
	            for (List<T> remainingList : remainingLists) {
	                ArrayList<T> resultList = new ArrayList<T>();
	                resultList.add(condition);
	                resultList.addAll(remainingList);
	                resultLists.add(resultList);
	            }
	        }
	    }
	    return resultLists;
	}
	
	public NondeterministicAction(List<NondeterministicAssignment> assignments, List<Integer> ids) {
		this.assignments = assignments;
		this.ids = ids;
	}
	
	public String getID() {
		if (this.id == null) {
			String textID = "-";
			for (int id : this.ids) {
				textID += Integer.toString(id);
				textID += "-";
			}
			this.id = textID;
		}
		return this.id;
	}
	
	public static String getID(List<Integer> ids) {
		String textID = "-";
		for (int id : ids) {
			textID += Integer.toString(id);
			textID += "-";
		}
		return textID;
	}
	
	@Override
	public boolean equals(Object obj) {
		try {
			return this.equals((NondeterministicAction)obj);
		} catch (ClassCastException e){
			return false;
		}
	}
	
	public boolean equals(NondeterministicAction act) {
		return this.assignments.containsAll(act.assignments) && act.assignments.containsAll(this.assignments);
	}
	
	@Override
	public String toString() {
		StringBuilder build = new StringBuilder();
		
		build.append(this.getID());
		build.append(":\n");
		for (NondeterministicAssignment ass : this.assignments) {
			try {
				build.append(SamlAstHelper.getFQN(ass));
				SamlAstHelper.serializeSamlAst(ass.getProbabilisticAssignments(), build);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			build.append("\n");
		}
		return build.toString().trim();
	}
	
	
}
