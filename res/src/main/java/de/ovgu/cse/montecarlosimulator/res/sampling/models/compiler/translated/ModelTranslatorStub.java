package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.eclipse.core.runtime.Platform;
import org.eclipse.osgi.internal.loader.EquinoxClassLoader;
import org.eclipse.osgi.internal.loader.classpath.ClasspathEntry;
import org.osgi.framework.Bundle;

import javax.tools.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * \brief Dynamic class loader for java simulation code derived from the passed saml model
 */
public class ModelTranslatorStub {
    static Constructor<?> m_cons;
    public ModelTranslatorStub(String _pathToModel) throws IOException, SamlException {
    	StringBuffer javaCode = SamlFileHelper.getSimulationJavaCode(_pathToModel);
        System.out.println(javaCode);
        // create an empty source file
        File sourceFile = File.createTempFile("PathSampler", ".java");
        // generate the source code, using the source filename as the class name
        String classname = sourceFile.getName().split("\\.")[0];
        // write the source code into the source file
        FileWriter writer = new FileWriter(sourceFile);
        writer.write(String.format(javaCode.toString(), classname, classname));
        writer.close();
        // compile the source file
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
        File parentDirectory = sourceFile.getParentFile();
        fileManager.setLocation(StandardLocation.CLASS_OUTPUT, Arrays.asList(parentDirectory));
        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(Arrays.asList(sourceFile));
        Boolean t = compiler.getTask(null, fileManager, null, null, null, compilationUnits).call();
        fileManager.close();
        System.out.println(t);
        // load the compiled class
        URLClassLoader classLoader = URLClassLoader.newInstance(new URL[]{parentDirectory.toURI().toURL()});
        Class<?> helloClass = null;
        try {
            helloClass = classLoader.loadClass("de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated." + classname);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        this.m_cons = null;

        try {
            this.m_cons = helloClass.getConstructor(new Class[]{BigDecimal[].class});
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }    }

	public ModelTranslatorStub(SamlSystem _samlSystem, String _bundleName) throws IOException, SamlException {
 
    	StringBuffer javaCode = SamlFileHelper.getSimulationJavaCode(_samlSystem);
        System.out.println(javaCode);
        // create an empty source file
        File sourceFile = File.createTempFile("PathSampler", ".java");
        // generate the source code, using the source filename as the class name
        String classname = sourceFile.getName().split("\\.")[0];
        // write the source code into the source file
        FileWriter writer = new FileWriter(sourceFile);
        writer.write(String.format(javaCode.toString(), classname, classname));
        writer.close();
        // compile the source file
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
        Class<?> helloClass = null;

        if(_bundleName.isEmpty()){
            File parentDirectory = sourceFile.getParentFile();
            fileManager.setLocation(StandardLocation.CLASS_OUTPUT, Arrays.asList(parentDirectory));
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(Arrays.asList(sourceFile));
            Boolean t = compiler.getTask(null, fileManager, null, null , null, compilationUnits).call();

            // load the compiled class
            URLClassLoader classLoader = URLClassLoader.newInstance(new URL[]{parentDirectory.toURI().toURL()});

            try {
                helloClass = classLoader.loadClass("de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated." + classname);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
        else{
            Bundle bundle = Platform.getBundle(_bundleName);
            File p = new File(bundle.getLocation());
            String mcs_path = p.getPath();
            mcs_path = mcs_path.substring(mcs_path.indexOf("file:\\")+6);
            java.nio.file.Path usr_dir = Paths.get(mcs_path);
            fileManager.setLocation(StandardLocation.CLASS_OUTPUT, Arrays.asList(usr_dir.toFile()));
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(Arrays.asList(sourceFile));
            Boolean t = compiler.getTask(null, fileManager, null, Arrays.asList("-classpath", "\".;" + mcs_path+"/lib/mcs.jar") , null, compilationUnits).call();
            // load the compiled class
            try {
                helloClass = bundle.loadClass("de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated." + classname);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
        this.m_cons = null;

        try {
            this.m_cons = helloClass.getConstructor(new Class[]{BigDecimal[].class});
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        fileManager.close();

    }

    private static final Class[] parameters = new Class[]{URL.class};

    public static void addURL(URL u) throws IOException {

        URLClassLoader sysloader = (URLClassLoader) ClassLoader.getSystemClassLoader();
        Class sysclass = URLClassLoader.class;

        try {
            Method method = sysclass.getDeclaredMethod("addURL", parameters);
            method.setAccessible(true);
            method.invoke(sysloader, new Object[]{u});
        } catch (Throwable t) {
            t.printStackTrace();
            throw new IOException("Error, could not add URL to system classloader");
        }//end try catch

    }//end method

     public ISampler getPathSamplerClass(List<BigDecimal> _sampled) throws IOException, SamlException {

        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
        try {
            Object o = m_cons.newInstance(new Object[]{_sampled.toArray(tmp)});
            return  (ISampler)o;
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException e) {
            e.printStackTrace();
        }
        return null;
    }
}