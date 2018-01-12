package de.ovgu.cse.montecarlosimulator.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.FailureTranslator;

public class SamlFileImportHelper {
    public static SamlSystem getSamlSystemFromFile(String path) throws IOException, SamlException {
        File file = new File(path);
        IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
        SamlSystem system = parseHelper.parseURI(file.toURI()
                .toString());
        StringBuffer transformedSystem = new StringBuffer("");
//        FailureTranslator trans = new FailureTranslator(system);
//        if (trans.isNecessary(null)) {
//            ModificationStack2 stack = new ModificationStack2(system, Modifier.Names.FAILURE);
//            stack.performModifications(transformedSystem);
//            system = parseHelper.parseStringAssumingNoImports(transformedSystem.toString());
//            System.out.println(transformedSystem);
//        }
        return system;
    }

    public static List<List<String>> collectHazards(String filePath, String glue) {
        return collectHazards(new File(filePath), glue);
    }

    public static List<List<String>> collectHazards(File filePath, String glue) {
        final List<List<String>> hazards = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            for (String line; (line = reader.readLine()) != null;) {
                hazards.add(parseHazard(line, glue));

            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to collect hazards from file!");
        }
        return hazards;
    }

    public static List<List<String>> collectHazards(File filePath) {
        return collectHazards(filePath, " ");
    }

    private static List<String> parseHazard(String line, String glue) {
        final List<String> hazard = new ArrayList<>();
        for (String prob : line.split(glue)) {
            hazard.add(prob);
        }
        return hazard;
    }

    public static BigDecimal[] collectModifiedProbabilities(String filePath, String glue) {
        final List<BigDecimal> modifiedProbabilities = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(new File(filePath)))) {
            for (String line; (line = reader.readLine()) != null;) {
                for (String prob : line.split(glue)) {
                    modifiedProbabilities.add(new BigDecimal(prob));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to collect hazards from file!");
        }
        return modifiedProbabilities.toArray(new BigDecimal[modifiedProbabilities.size()]);
    }
}
