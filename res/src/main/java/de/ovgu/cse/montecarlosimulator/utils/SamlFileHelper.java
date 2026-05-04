package de.ovgu.cse.montecarlosimulator.utils;

import com.google.inject.Inject;
import de.ovgu.cse.vecs.saml.SamlStandaloneSetup;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.external.jniAdaptor.JniAdaptor;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.FailureTranslator;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.impl.ProbabilisticAssignmentImpl;
import org.eclipse.xtext.EcoreUtil2;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;

public class SamlFileHelper {
    /**
     * This util method generates a <code>SamlSystem</code> element of the SAML-File at the given path. The path can be
     * an absolut or relative path to the file, containing path as well as file name.
     * @param path  absolut or relative path of the saml file
     * @return  the <code>SamlSystem</code> of the saml model at path
     * @throws IOException  problems with file handling
     * @throws SamlException    problems while generating the <code>SamlSystem</code>
     */
    @Inject
    static IParseHelper parseHelper;
    public static SamlSystem getSamlSystemFromFile(String path) throws IOException, SamlException {
        File file = new File(path);
        if(!SamlStandaloneSetup.alreadySetUp())
            parseHelper = SamlParseHelper.getStandaloneInstance();

        SamlSystem system = parseHelper.parseURI(file.toURI().toString());

        return system;
    }

    public static SamlSystem getSamlSystemFromStream(InputStream s_) throws IOException, SamlException {
        if(!SamlStandaloneSetup.alreadySetUp())
            parseHelper = SamlParseHelper.getStandaloneInstance();

        SamlSystem system = parseHelper.parseStream(s_);

        return system;
    }

    /**
     * This method is responsible for the preparation of the <code>SamlSystem</code>. Therefore, it transforms the given
     * saml system on a level that is processable by the followed methods. This includes the transformation of the system
     * into a handable format (no open imports, no interfaces, no failure components etc. ==> in particular we use the
     * OptiBWMCJNI transformer).
     *
     * @param system
     */
    public static SamlSystem prepareSamlSystem(SamlSystem system) {
        FailureTranslator trans = new FailureTranslator(system);
        StringBuffer transformedSystem = new StringBuffer("");
        if (trans.isNecessary(null)) {
            ModificationStack2 stack = new ModificationStack2(system, Modifier.Names.BWMCJNI);
            //TODO: den transformer anpassen und einen passenden Modifier OptiBMCJNI erstellen
            try {
                stack.performModifications(transformedSystem);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (SamlException e) {
                e.printStackTrace();
            }
            return stack.getLastSamlSystem();
        }
        return system;
    }

    /**
     * This method is used to generate a JSON representation of the passed <code>SamlSystem</code>
     * {@link SamlFileHelper#prepareSamlSystemAsJSON(SamlSystem)}. This JSON representation is intended to be used in
     * connection with the BWMC path generator.
     *
     * @param _system
     */
    public static String prepareSamlSystemAsJSON(SamlSystem _system) {
        StringBuffer transformedSystem = new StringBuffer("");
        int arraySize = EcoreUtil2.getAllContentsOfType(_system.getAst(), ProbabilisticAssignmentImpl.class).size();

        return JniAdaptor.getModelAsJsonStringFromSamlSystem(_system, new BigDecimal[arraySize], new int[arraySize],
                new int[arraySize], new ProbabilisticAssignment[arraySize]);
    }


    /**
     * Generates the ready to use <code>SamlSystem</code> for the ongoing processment. It loads the file and transfroms
     * the saml model into a processable language level.
     *
     * @param filePath  path to the file to be processed.
     * @return
     */
    public SamlSystem loadFile(String filePath){
        SamlSystem activeSamlSystem = null;
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }
        SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        return activeSamlSystem;
    }

    public static StringBuffer getSimulationCode(String _filePath, Modifier.Names _modifier) throws IOException, SamlException {
        SamlSystem system = getSamlSystemFromFile(_filePath);
        StringBuffer transformedSystem = new StringBuffer();

        ModificationStack2 stack = new ModificationStack2(system, _modifier);
        stack.performModifications(transformedSystem);

        return transformedSystem;
    }
}
