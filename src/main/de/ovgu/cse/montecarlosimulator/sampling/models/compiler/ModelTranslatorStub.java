package de.ovgu.cse.montecarlosimulator.sampling.models.compiler;

import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;

import javax.tools.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;


public class ModelTranslatorStub {
    StringBuffer m_javaCode;
    public ModelTranslatorStub(String _pathToModel) throws IOException, SamlException {
        StringBuffer javaCode = SamlFileHelper.getSimulationJavaCode(_pathToModel);

        // create an empty source file
        File sourceFile = File.createTempFile("PathSampler", ".java");
        sourceFile.deleteOnExit();

        // generate the source code, using the source filename as the class name
        String classname = sourceFile.getName().split("\\.")[0];

        // write the source code into the source file
        FileWriter writer = new FileWriter(sourceFile);
        writer.write(javaCode.toString());
        writer.close();

        // compile the source file
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
        File parentDirectory = sourceFile.getParentFile();
        fileManager.setLocation(StandardLocation.CLASS_OUTPUT, Arrays.asList(parentDirectory));
        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(Arrays.asList(sourceFile));
        compiler.getTask(null, fileManager, null, null, null, compilationUnits).call();
        fileManager.close();

        // load the compiled class
        URLClassLoader classLoader = URLClassLoader.newInstance(new URL[] { parentDirectory.toURI().toURL() });
        Class<?> helloClass = null;
        try {
            helloClass = classLoader.loadClass(classname);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        // call a method on the loaded class
        Method helloMethod = null;
        try {
            helloMethod = helloClass.getDeclaredMethod("PathSampler");
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        try {
            BigDecimal[] _sampled = {new BigDecimal("0.5"), new BigDecimal("0.5") ,new BigDecimal("0.5"),new BigDecimal("0.5"),new BigDecimal("0.5"),new BigDecimal("0.5")};
            helloMethod.invoke(helloClass.newInstance(), _sampled);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (InstantiationException e) {
            e.printStackTrace();
        }
    }
}
