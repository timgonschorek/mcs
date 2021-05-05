package utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SMTInterpolConnectorTest {

    @Test
    void retrieveNondets() {
        String pathFile = "C:\\Users\\timgo\\Desktop\\dustin_test\\example_ba.paths";
        String samlFile = "C:\\Users\\timgo\\Desktop\\dustin_test\\example_ba.saml";

        SamlSystem activeSamlSystem = null;
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(samlFile);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }

        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

// retrieve information necessary for setting up the optimization heuristic environment as probabilistic assignments,
// the probabilities and the which probabilities can be changed, and what are the min values for the minimization of
// optimized probability
        ProbabilisticAssignmentRetriever r = new ProbabilisticAssignmentRetriever(transformed);
        r.retrieveProbabilisticAssignments();
        JsonReader jsonReader = null;
        try {
            jsonReader = new JsonReader(new FileReader(pathFile));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        Gson gson = new GsonBuilder().create();
        JsonPathGenResult p = gson.fromJson(jsonReader, JsonPathGenResult.class);

        SMTInterpolConnector con;

        List<HashMap<HashMap<String, Integer>, List<Integer>>> stateNondetPairs = new ArrayList<>();
        for(HashMap<String, HashMap<Integer, String>> path : p.getPaths()){

            con = new SMTInterpolConnector(transformed, r.getProbID());
            stateNondetPairs.add(con.retrieveNondets(path));
        }

        stateNondetPairs.forEach( pair ->
                {
                    pair.keySet().forEach(k ->
                        {
                            k.keySet().forEach(val -> System.out.print(val + ":" + k.get(val) + ";"));
                            System.out.print(" -> ");
                            pair.get(k).forEach(v -> System.out.print(v + " --- "));
                            System.out.println();
                        });

                    System.out.println(pair);
                });
    }
}