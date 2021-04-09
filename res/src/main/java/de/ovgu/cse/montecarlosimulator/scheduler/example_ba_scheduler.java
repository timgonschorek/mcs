package de.ovgu.cse.montecarlosimulator.scheduler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.math3.util.Pair;
import org.eclipse.xtext.util.Triple;

public class example_ba_scheduler implements IOracle {
	
	/*
{
  "Modelname": "example_ba",
  "StateList": {
    "0;0": {
      "choices": [
        [
          0,
          -1
        ],
        [
          1,
          -1
        ]
      ]
    },
    "1;0": {
      "choices": [
        [
          0,
          -1
        ],
        [
          1,
          -1
        ]
      ]
    },
    "1;1": {
      "choices": [
        [
          0,
          0
        ],
        [
          0,
          1
        ],
        [
          1,
          1
        ],
        [
          1,
          0
        ]
      ]
    },
    "1;2": {
      "choices": [
        [
          0,
          -1
        ],
        [
          1,
          -1
        ]
      ]
    }
  }
}
*/

	//String mit Semicolon für Zustände
	
	private HashMap<String, INdetChoice> stateChoiceMap = new HashMap<String, INdetChoice>(5);
	
	public example_ba_scheduler() {
		ArrayList<Pair<BigDecimal, ArrayList<Integer>>> zerozero = new ArrayList<>();
		ArrayList zerozeroList = new ArrayList();
		zerozeroList.add(0);
		zerozero.add(new Pair<>(new BigDecimal(0.334), zerozeroList));
		zerozeroList = new ArrayList();
		zerozeroList.add(1);
		zerozero.add(new Pair<>(new BigDecimal(0.666), zerozeroList));
		ArrayList<Pair<BigDecimal, ArrayList<Integer>>> onezero = new ArrayList<>();
		ArrayList onezeroList = new ArrayList();
		onezeroList.add(2);
		onezero.add(new Pair<>(new BigDecimal(0.25), onezeroList));
		onezeroList = new ArrayList();
		onezeroList.add(3);
		onezero.add(new Pair<>(new BigDecimal(0.75), onezeroList));
		ArrayList<Pair<BigDecimal, ArrayList<Integer>>> oneone = new ArrayList<>();
		ArrayList<Integer> oneoneList = new ArrayList<Integer>();
		//11 -> 11
		oneoneList.add(2);
		oneoneList.add(4);
		oneone.add(new Pair<>(new BigDecimal(0.25), oneoneList));
		//11 -> 12
		oneoneList = new ArrayList<Integer>();
		oneoneList.add(2);
		oneoneList.add(5);
		oneone.add(new Pair<>(new BigDecimal(0.25), oneoneList));
		//11 -> 22
		oneoneList = new ArrayList<Integer>();
		oneoneList.add(3);
		oneoneList.add(5);
		oneone.add(new Pair<>(new BigDecimal(0.25), oneoneList));
		//11 -> 21
		oneoneList = new ArrayList<>();
		oneoneList.add(3);
		oneoneList.add(4);
		oneone.add(new Pair<>(new BigDecimal(0.25), oneoneList));
		ArrayList<Pair<BigDecimal, ArrayList<Integer>>> onetwo = new ArrayList<>();
		ArrayList<Integer> onetwoList = new ArrayList<>();
		//12 -> 11/12
		onetwoList.add(2);
		onetwo.add(new Pair<>(new BigDecimal(0.5), onetwoList));
		//12 -> 21/22
		onetwoList = new ArrayList<>();
		onetwoList.add(3);
		onetwo.add(new Pair<>(new BigDecimal(0.5), onetwoList));
		
		//LinkedHashMap<BigDecimal, ArrayList<Integer>>  twoone;
		stateChoiceMap.put("0;0", new NdetChoiceProblImpl(zerozero));
		stateChoiceMap.put("1;0", new NdetChoiceProblImpl(onezero));
		stateChoiceMap.put("1;1", new NdetChoiceProblImpl(oneone));
		stateChoiceMap.put("1;2", new NdetChoiceProblImpl(onetwo));
	}

	@Override
	public void addCurrentState(String state) {
		// TODO Auto-generated method stub

	}

	@Override
	public INdetChoice getChoiceForState(String state) {
		// TODO Auto-generated method stub
		INdetChoice choice = this.stateChoiceMap.get(state);
		if (choice == null) {
			return new NdetChoiceProblImpl();
		} else { 
			return choice;
		}
	}
	
	@Override
	public String toString() {
		String ret = "";
		
		for (Entry<String, INdetChoice> stateChoice : stateChoiceMap.entrySet()) {
			ret += stateChoice.toString() + "\n";
		}
		return ret;
	}

	@Override
	public IOracle updateOracle(
			List<String> paths, boolean allHazard) {
		// TODO Auto-generated method stub
		return null;
	}



}
