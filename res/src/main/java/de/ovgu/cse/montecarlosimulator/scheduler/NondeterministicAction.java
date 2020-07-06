package de.ovgu.cse.montecarlosimulator.scheduler;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.eclipse.xtext.util.Pair;
import org.eclipse.xtext.util.Tuples;

import com.google.common.collect.Sets;

import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignment;

public class NondeterministicAction implements Serializable{
	
	private transient List<NondeterministicAssignment>  assignments = null;
	private List<Integer> ids;
	private String id;
	
//	@Override
//	private void writeObject(ObjectOutputStream outputStream) throws IOException {
//		outputStream.writeObject(ids);
//		outputStream.writeObject(id);
//	}
//	
//	private void readObject( ObjectInputStream inputStream) throws ClassNotFoundException, IOException {
//		id = (String) inputStream.readObject();
//		ids = (List<Integer>) inputStream.readObject();
//		assignments = null;
//	}
	public void addNondeterministicAssignments(List<NondeterministicAssignment> _assignments) {
		if (assignments == null && _assignments != null) {
			assignments = new ArrayList<>();
			for (int i : ids) {
				assignments.add(_assignments.get(i));
			}
		}
	}
	
	public void removeNondeterministicAssignments() {
		this.assignments = null;
	}
	
	//componentwise input to create actions that only have one assignment per component
	public static List<NondeterministicAction> getAllActions(List<List<NondeterministicAssignment>> assignments, List<List<Integer>> ids){
		
		List<List<NondeterministicAssignment>> actionAssignments = allProducts(assignments);
		List<List<Integer>> actionIDs = allProducts(ids);
		
		List <NondeterministicAction> result = new ArrayList<>();
		
		for (int i =0; i < actionAssignments.size(); i++) {
			result.add(new NondeterministicAction(actionAssignments.get(i), actionIDs.get(i)));
		}
//		for (int i = 0; i < assignments.size(); i++) {
//			for (int j = 0; j < assignments.get(i).size(); j++) {
//				List<NondeterministicAssignment> act = new ArrayList<>();
//				List<Integer> id = new ArrayList<Integer>();
//				act.add(assignments.get(i).get(j));
//				id.add(ids.get(i).get(j));
//				NondeterministicAction action = new NondeterministicAction(act, id);
//				if (!result.contains(action)) {
//					result.add(action);
//				}
//			}
//		}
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
	
	private static <T> List<List<T>> allProducts(List<List<T>> lists){
		List<List<T>> resultLists = new ArrayList<>();
		
//		if (lists.size() >= 2) {
//			resultLists.addAll(lists); //single items
//		}
		
		List<List<List<T>>> allList = powerSet(lists);
		for (List<List<T>> singleList : allList) {
			for (List<T> combination : cartesianProduct(singleList)) {
				if (!combination.isEmpty()) resultLists.add(combination);
			}
		}
		return resultLists;
	}
	
	private static <T> List<List<T>> powerSet(List<T> originalSet) {
	    List<List<T>> sets = new ArrayList<>();
	    if (originalSet.isEmpty()) {
	        sets.add(new ArrayList<T>());
	        return sets;
	    }
	    List<T> list = new ArrayList<T>(originalSet);
	    T head = list.get(0);
	    List<T> rest = new ArrayList<T>(list.subList(1, list.size())); 
	    for (List<T> set : powerSet(rest)) {
	        List<T> newSet = new ArrayList<T>();
	        newSet.add(head);
	        newSet.addAll(set);
	        sets.add(newSet);
	        sets.add(set);
	    }       
	    return sets;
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
		
		this.SortAssignments();
	}
	
	private void SortAssignments() {
		List<Pair<Integer, NondeterministicAssignment>> pairs = new ArrayList<>();
		for (int id : ids) {
			pairs.add(Tuples.create(id, assignments.get(ids.indexOf(id))));
		}
		
		Collections.sort(pairs, Comparator.comparing((Pair<Integer, NondeterministicAssignment> pair)->pair.getFirst()));
		
		assignments = new ArrayList<>();
		ids = new ArrayList<>();
		
		for (Pair<Integer, NondeterministicAssignment> pair : pairs) {
			ids.add(pair.getFirst());
			assignments.add(pair.getSecond());
		}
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
//		return this.assignments.containsAll(act.assignments) && act.assignments.containsAll(this.assignments);
		return this.ids.size() == act.ids.size() && this.ids.containsAll(act.ids);
	}
	
	@Override
	public String toString() {
		StringBuilder build = new StringBuilder();
		
		build.append(this.getID());
		build.append(":");
		if (this.assignments != null) {
			for (NondeterministicAssignment ass : this.assignments) {
				try {
					build.append(SamlAstHelper.getFQN(ass));
					SamlAstHelper.serializeSamlAst(ass.getProbabilisticAssignments(), build);
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				build.append(" ");
			}
		}
		return (build.toString().trim());
	}

	public List<NondeterministicAssignment> getAssignments() {
		return assignments;
	}

	public List<Integer> getIds() {
		return ids;
	}
	
	
}
