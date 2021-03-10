package de.ovgu.cse.montecarlosimulator.scheduler;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;

import org.eclipse.xtext.util.Pair;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;

/* Seed artifact:

{
  "variableNames" : [
    "FullyquantifiedVariableName1",
    "FullyquantifiedVariableName2"
    ],
  "variableChoiceCounts" : {
    "component1.variable1" :{
      VariableValue1 : NumberOfChoices,
      VariableValue2 : NumberOfChoices
    },
    "component1.variable2" :{
      VariableValue1 : NumberOfChoices,
      VariableValue2 : NumberOfChoices
    }
  },
  "NumberOfComponents" : "NumOfComponents",
  "ComponentNumbersOfChoices":{
    ChoiceNumber1 : ComponentNumber,
    ChoiceNumber2 : ComponentNumber
  }
}

 */

public class Seed {
	public ArrayList<String> variableNames;
	private HashMap<String, HashMap<Integer, Integer>> variableChoiceCounts;
	private int numberOfComponents;
	private HashMap<Integer, Integer> componentNumbersOfChoices;
	
	static public Seed createSeedFromFile(String seedFilePath) throws FileNotFoundException {
		 	JsonReader jsonReader = new JsonReader(new FileReader(seedFilePath));

	        Gson gson = new GsonBuilder().create();
	        Seed seed = gson.fromJson(jsonReader, Seed.class);
	        return seed;
	}
	
	private Seed() {
		numberOfComponents = 0;
		variableChoiceCounts = new HashMap<>();
		componentNumbersOfChoices = new HashMap<>();
		variableNames = new ArrayList<>();
	}

	public int getNumOfChoicesForVariableValue(HashMap<String, Integer> state) {
		int choices = 0;
		
		for (Entry<String, Integer> stateVar : state.entrySet()) {
			if (variableChoiceCounts.get(stateVar.getKey()).containsKey(stateVar.getValue())) {
				choices += variableChoiceCounts.get(stateVar.getKey()).get(stateVar.getValue());
			}
		}
		
		return choices;
	}
	
	public int getComponentNumForChoice(int choice) {
		return componentNumbersOfChoices.get(choice);
	}

	public int getNumOfComponents() {
		return numberOfComponents;
	}

	@Override
	public String toString() {
		String result = "NumberOfComponents: " + this.numberOfComponents + "\n";
		result += "VariableChoiceCounts: " + this.variableChoiceCounts.toString() + "\n";
		result += "CompoentNumberOfChoices: " + this.componentNumbersOfChoices.toString();
		return result;
	}

}
