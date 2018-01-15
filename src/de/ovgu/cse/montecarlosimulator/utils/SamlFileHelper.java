package de.ovgu.cse.montecarlosimulator.utils;

import java.io.File;
import java.io.IOException;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.FailureTranslator;

public class SamlFileHelper {
    /**
     * This util method generates a <code>SamlSystem</code> element of the SAML-File at the given path. The path can be
     * an absolut or relative path to the file, containing path as well as file name.
     * @param path  absolut or relative path of the saml file
     * @return  the <code>SamlSystem</code> of the saml model at path
     * @throws IOException  problems with file handling
     * @throws SamlException    problems while generating the <code>SamlSystem</code>
     */
    public static SamlSystem getSamlSystemFromFile(String path) throws IOException, SamlException {
        File file = new File(path);
        IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
        SamlSystem system = parseHelper.parseURI(file.toURI().toString());

        return system;
    }

    public static void  prepareSamlSystem(SamlSystem system) {
        FailureTranslator trans = new FailureTranslator(system);
        StringBuffer transformedSystem = new StringBuffer("");
        if (trans.isNecessary(null)) {
            ModificationStack2 stack = new ModificationStack2(system, Modifier.Names.FAILURE);
            try {
                stack.performModifications(transformedSystem);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (SamlException e) {
                e.printStackTrace();
            }
            System.out.println(transformedSystem);
        }
    }
}
