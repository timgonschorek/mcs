package de.ovgu.cse.montecarlosimulator.deploy;

import com.google.common.base.Objects;
import de.ovgu.cse.montecarlosimulator.deploy.SecureShellRunner;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import org.apache.commons.io.FileUtils;
import org.eclipse.xtext.xbase.lib.Conversions;
import org.eclipse.xtext.xbase.lib.Exceptions;
import org.eclipse.xtext.xbase.lib.InputOutput;
import org.eclipse.xtext.xbase.lib.IterableExtensions;
import org.eclipse.xtext.xbase.lib.Pair;
import org.eclipse.xtext.xbase.lib.Procedures.Procedure2;

@SuppressWarnings("all")
public class MontecarloDeploy {
  public static void main(final String[] args) {
    try {
      final Properties properties = new Properties();
      FileInputStream _fileInputStream = new FileInputStream("evaluation.properties");
      properties.load(_fileInputStream);
      Object _get = properties.get("ipsum");
      String _string = _get.toString();
      final String[] ipsums = _string.split(",");
      Object _get_1 = properties.get("runs");
      String _string_1 = _get_1.toString();
      final String[] runs = _string_1.split(",");
      Object _get_2 = properties.get("hazards");
      String _string_2 = _get_2.toString();
      final String[] hazards = _string_2.split(",");
      Object _get_3 = properties.get("models");
      String _string_3 = _get_3.toString();
      final String[] models = _string_3.split(",");
      Object _get_4 = properties.get("repeat");
      String _string_4 = _get_4.toString();
      final String[] repeat = _string_4.split(",");
      final Object version = properties.get("version");
      LocalDateTime _now = LocalDateTime.now();
      DateTimeFormatter _ofPattern = DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm_ss");
      String _format = _now.format(_ofPattern);
      String _string_5 = version.toString();
      final String foldername = (_format + _string_5);
      Runtime _runtime = Runtime.getRuntime();
      _runtime.exec(new String[] { "bash", "-c", ("mkdir " + foldername) });
      final List<Pair<StringBuilder, Integer>> ipsumModelScripts = new ArrayList<Pair<StringBuilder, Integer>>();
      final SecureShellRunner ssh = new SecureShellRunner("ipsum1.cs.ovgu.de");
      final Consumer<String> _function = (String ipsum) -> {
        try {
          final StringBuilder script = new StringBuilder();
          final String ipsumfolder = MontecarloDeploy.getIpsumFolder(foldername, ipsum);
          String _lineSeparator = System.lineSeparator();
          String _plus = ("echo \"running\" > STATUS" + _lineSeparator);
          script.append(_plus);
          Pair<StringBuilder, Integer> _of = Pair.<StringBuilder, Integer>of(script, Integer.valueOf(0));
          ipsumModelScripts.add(_of);
          Runtime _runtime_1 = Runtime.getRuntime();
          _runtime_1.exec(new String[] { "bash", "-c", ("mkdir " + ipsumfolder) });
          InputOutput.<String>println(("setup saml models for ipsum" + ipsum));
          File dir = new File(".");
          File[] _listFiles = dir.listFiles();
          for (final File file : _listFiles) {
            {
              String _name = file.getName();
              boolean _endsWith = _name.endsWith(".saml");
              if (_endsWith) {
                String _name_1 = file.getName();
                String _plus_1 = ("  copied " + _name_1);
                String _plus_2 = (_plus_1 + " to folder for ipsum");
                String _plus_3 = (_plus_2 + ipsum);
                InputOutput.<String>println(_plus_3);
                File _file = new File(ipsumfolder);
                FileUtils.copyFileToDirectory(file, _file);
              }
              String _string_6 = version.toString();
              String _plus_4 = ("mcs" + _string_6);
              final String montecarlojar = (_plus_4 + ".jar");
              String _name_2 = file.getName();
              boolean _equals = _name_2.equals(montecarlojar);
              if (_equals) {
                InputOutput.<String>println(((("  copied " + montecarlojar) + " to folder for ipsum") + ipsum));
                File _file_1 = new File(ipsumfolder);
                FileUtils.copyFileToDirectory(file, _file_1);
              }
            }
          }
          InputOutput.<String>println(("create folders on ipsum" + ipsum));
          InputOutput.<String>println((("mkdir " + "/home/cse/montecarlo_deploy/") + foldername));
          ssh.appendCommand((("mkdir " + "/home/cse/montecarlo_deploy/") + foldername));
          String _ipsumFolder = MontecarloDeploy.getIpsumFolder(foldername, ipsum);
          String _plus_1 = ("mkdir " + _ipsumFolder);
          InputOutput.<String>println(_plus_1);
          ssh.appendCommand(("mkdir " + ipsumfolder));
          ssh.appendCommand("exit");
          ssh.run();
        } catch (Throwable _e) {
          throw Exceptions.sneakyThrow(_e);
        }
      };
      ((List<String>)Conversions.doWrapArray(ipsums)).forEach(_function);
      final Consumer<String> _function_1 = (String model) -> {
        Object _get_5 = properties.get((model + ".pathLength"));
        final String pathLength = _get_5.toString();
        final String[] runsModels = MontecarloDeploy.extractInheritableValue(properties, model, runs, "runs");
        final String[] hazardModels = MontecarloDeploy.extractInheritableValue(properties, model, hazards, "hazards");
        final String[] repeatModels = MontecarloDeploy.extractInheritableValue(properties, model, repeat, "repeat");
        final String outputFile = "results.csv";
        for (int i = 0; (i < Integer.parseInt(repeatModels[0])); i++) {
          final Consumer<String> _function_2 = (String run) -> {
            final Consumer<String> _function_3 = (String hazardPathLength) -> {
              final int minimalIpsum = MontecarloDeploy.getMinimalIpsum(ipsumModelScripts);
              Pair<StringBuilder, Integer> _get_6 = ipsumModelScripts.get(minimalIpsum);
              final StringBuilder ipsumScript = _get_6.getKey();
              Pair<StringBuilder, Integer> _get_7 = ipsumModelScripts.get(minimalIpsum);
              Integer _value = _get_7.getValue();
              int _parseInt = Integer.parseInt(run);
              final int ipsumRuns = ((_value).intValue() + _parseInt);
              String _lineSeparator = System.lineSeparator();
              String _format_1 = String.format("java -jar mcs.jar -f %s.saml -n %s -r %s -l %s -o %s; %s", model, hazardPathLength, run, pathLength, outputFile, _lineSeparator);
              ipsumScript.append(_format_1);
              Pair<StringBuilder, Integer> _of = Pair.<StringBuilder, Integer>of(ipsumScript, Integer.valueOf(ipsumRuns));
              ipsumModelScripts.set(minimalIpsum, _of);
            };
            ((List<String>)Conversions.doWrapArray(hazardModels)).forEach(_function_3);
          };
          ((List<String>)Conversions.doWrapArray(runsModels)).forEach(_function_2);
        }
      };
      ((List<String>)Conversions.doWrapArray(models)).forEach(_function_1);
      final Procedure2<String, Integer> _function_2 = (String ipsum, Integer index) -> {
        try {
          Pair<StringBuilder, Integer> _get_5 = ipsumModelScripts.get((index).intValue());
          final StringBuilder script = _get_5.getKey();
          final String ipsumfolder = MontecarloDeploy.getIpsumFolder(foldername, ipsum);
          script.append("echo \"finished\" > STATUS");
          final String pathToModelScript = (ipsumfolder + "/run.sh");
          Path _get_6 = Paths.get(pathToModelScript);
          String _string_6 = script.toString();
          byte[] _bytes = _string_6.getBytes();
          Files.write(_get_6, _bytes);
          final String rsyncOperation = ((("rsync -r " + ipsumfolder) + "/ cse@ipsum1.cs.ovgu.de:") + ipsumfolder);
          InputOutput.<String>println(rsyncOperation);
          Runtime _runtime_1 = Runtime.getRuntime();
          _runtime_1.exec(new String[] { "bash", "-c", rsyncOperation });
        } catch (Throwable _e) {
          throw Exceptions.sneakyThrow(_e);
        }
      };
      IterableExtensions.<String>forEach(((Iterable<String>)Conversions.doWrapArray(ipsums)), _function_2);
      ssh.appendCommand("ls -lt");
      ssh.appendCommand("exit");
      ssh.run();
      String _outut = ssh.getOutut();
      InputOutput.<String>print(_outut);
    } catch (Throwable _e) {
      throw Exceptions.sneakyThrow(_e);
    }
  }
  
  protected static String getIpsumFolder(final String foldername, final String ipsum) {
    return ((("/home/cse/montecarlo_deploy/" + foldername) + "/ipsum") + ipsum);
  }
  
  public static int getMinimalIpsum(final List<Pair<StringBuilder, Integer>> ipsums) {
    final List<Integer> minimumValues = new ArrayList<Integer>();
    minimumValues.add(Integer.valueOf(Integer.MAX_VALUE));
    minimumValues.add(Integer.valueOf(0));
    final Procedure2<Pair<StringBuilder, Integer>, Integer> _function = (Pair<StringBuilder, Integer> ipsum, Integer index) -> {
      Integer _value = ipsum.getValue();
      Integer _get = minimumValues.get(0);
      boolean _lessThan = (_value.compareTo(_get) < 0);
      if (_lessThan) {
        Integer _value_1 = ipsum.getValue();
        minimumValues.set(0, _value_1);
        minimumValues.set(1, index);
      }
    };
    IterableExtensions.<Pair<StringBuilder, Integer>>forEach(ipsums, _function);
    return (minimumValues.get(1)).intValue();
  }
  
  protected static String[] extractInheritableValue(final Properties properties, final String model, final String[] runs, final String type) {
    String[] _xifexpression = null;
    Object _get = properties.get(((model + ".") + type));
    String _string = _get.toString();
    boolean _equals = Objects.equal(_string, "inherit");
    if (_equals) {
      _xifexpression = runs;
    } else {
      Object _get_1 = properties.get(((model + ".") + type));
      String _string_1 = _get_1.toString();
      _xifexpression = _string_1.split(",");
    }
    return _xifexpression;
  }
}
