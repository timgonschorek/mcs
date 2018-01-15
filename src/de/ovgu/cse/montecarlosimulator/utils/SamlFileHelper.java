package de.ovgu.cse.montecarlosimulator.utils;

import java.io.File;
import java.io.IOException;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;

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
        StringBuffer transformedSystem = new StringBuffer("");

        return system;
    }

}
