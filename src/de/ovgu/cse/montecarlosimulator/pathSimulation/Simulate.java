package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.external.modelchecking.TranslationResult;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.nusmv.NuSMVTranslator;
/*
 
1. Dir liegt zum Modell ein Eclipse bekanntes IFile Objekt vor:
    -> SamlSystem system = (SamlSystem) modelFile.getAdapter(SamlSystem.class);
2. Du befindest dich in einer Eclipse Umgebung:
    Injector injector = SamlActivator.getInstance().getInjector(SamlActivator.DE_OVGU_CSE_VECS_SAML_SAML);
    SamlParseHelper parseHelper = (SamlParseHelper) injector.getInstance(IParseHelper.class);
    SamlSystem system = parseHelper.parseURI(new File("pfad/zu/modell").toURI().toString());
3. Du befindest dich nicht in einer Eclipse Umgebung:
    SamlParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
    SamlSystem system = parseHelper.parseURI(new File("pfad/zu/modell").toURI().toString());
 
 */

public class Simulate {
	public static void main(String[] args) throws InterruptedException, ExecutionException{
		System.out.println("Enter Main");
		String filePath = "C:/Users/Matthias/Desktop/vecs-installer-win64/VECS/workspace/montecarlosimulator/src/test/testfiles/test-dirk.saml";
		int Pathlength = 10;
		
		SamlSystem samlSystem = parseToSamlSystem(filePath);
		//ModificationStack ms = translateAccModel(samlSystem);
		getHazardPath(samlSystem, Pathlength);
		
	
	}
	
	//returns abstract syntax tree of .saml
	private static  SamlSystem parseToSamlSystem(String filePath){
		System.out.println("Enter parse to SamlSystem");
		SamlParseHelper parseHelper = (SamlParseHelper) SamlParseHelper.getStandaloneInstance();
		try {
			
			SamlSystem samlSystem = parseHelper.parseURI((new File(filePath).toURI()).toString());
			return samlSystem;
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		return null;
		
	}
	
	//parses the Saml-System to SMV
	private static ModificationStack translateAccModel(SamlSystem samlSystem){     
		System.out.println("Enter translateAccModel");
		
        ModificationStack modifierStack = new ModificationStack( samlSystem, true, NuSMVTranslator.class );
        try {
        	
        	FileWriter writer = new FileWriter("translatedToSMV");
        	modifierStack.performModifications(writer);
        	writer.close();
        	
        	System.out.println("After performModifications");
            
            
        	return modifierStack;
        	
        } catch (IOException | SamlException e) {
        	// TODO Auto-generated catch block
        	e.printStackTrace();
        }
        
		return null;
        
    }
	
	//model check with parameters -> returns the hazard of given length
	private static void getHazardPath(SamlSystem system, int PathLength) throws InterruptedException, ExecutionException{
		System.out.println("Enter getHazardPath");
		
    	//int to string
		String strI = "" + PathLength;
		
		String[] options = {"-bmc", "-bmc_length", strI};
		
		//[Pfadlänge] [Nusmv-Datei]
		NuXMVAdaptor ada = new NuXMVAdaptor("C:/Users/Matthias/Desktop/nuxmv-1.0.1-win-64.tar/nuxmv-1.0.1-win-64/nuxmv-1.0.1-win-64/nuXmv.exe", options);
		
		//NuSMVAdaptor ada = new NuSMVAdaptor("C:/Users/Matthias/Desktop/vecs-installer-win64/VECS/lib/nusmv/bin/NuSMV.exe", options);
		
		Future<TranslationResult> futureResult = ada.performTranslationAndModelCheck(system);
		System.out.println(futureResult.get().resultFileContent);
	}


//    static String readFile(String path, Charset encoding)
//
//    throws IOException
//    {
//    	byte[] encoded = Files.readAllBytes(Paths.get(path));
//    	return new String(encoded, encoding);
//    }

    
//    FileWriter writer = new FileWriter(testFolder + "\\acceptor_" + fileEntry.getName()
//    		.substring(fileEntry.getName().lastIndexOf("_") + 1, fileEntry.getName().lastIndexOf(".saml")) + "_" + i + ".sh");
//    writer.write(content);
//    writer.close();
}