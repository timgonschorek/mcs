package de.ovgu.cse.montecarlosimulator.scheduler;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;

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
	private HashMap<String, Pair<Integer, Integer>> variableChoiceCounts;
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
		// TODO replace placeholder with actual code
		int choices = 0;
		switch (state.get("main.state")) {
		case 0:
			choices += 2;
			break;
		case 1:
			choices += 2;
			break;
		default:
			break;
		}
		switch (state.get("other.state")) {
		case 1:
			choices += 2;
			break;
		default:
			break;
		}
		
		return choices;
	}
	
	public int getComponentNumForChoice(int choice) {
		if (choice <= 3) 
			return 0;
		else
			return 1;
	}

	public int getNumOfComponents() {
		// TODO Auto-generated method stub
		return 2;
	}

	@Override
	public String toString() {
		String result = "NumberOfComponents: " + this.numberOfComponents + "\n";
		result += "VariableChoiceCounts: " + this.variableChoiceCounts.toString() + "\n";
		result += "CompoentNumberOfChoices: " + this.componentNumbersOfChoices.toString();
		return result;
	}

}
