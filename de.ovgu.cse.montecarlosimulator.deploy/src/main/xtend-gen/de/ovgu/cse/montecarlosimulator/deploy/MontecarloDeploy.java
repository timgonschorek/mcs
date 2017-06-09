package de.ovgu.cse.montecarlosimulator.deploy;

import com.google.common.base.Objects;
import de.ovgu.cse.montecarlosimulator.deploy.AnalyzeResults;
import de.ovgu.cse.montecarlosimulator.deploy.EvaluationProperties;
import de.ovgu.cse.montecarlosimulator.deploy.ModelSetup;
import de.ovgu.cse.montecarlosimulator.deploy.SecureShellRunner;
import de.ovgu.cse.montecarlosimulator.deploy.ServerSetup;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.gpedro.integrations.slack.SlackMessage;
import org.eclipse.xtext.xbase.lib.Conversions;
import org.eclipse.xtext.xbase.lib.Exceptions;
import org.eclipse.xtext.xbase.lib.Extension;
import org.eclipse.xtext.xbase.lib.InputOutput;
import org.eclipse.xtext.xbase.lib.IterableExtensions;
import org.eclipse.xtext.xbase.lib.Pair;
import org.eclipse.xtext.xbase.lib.Procedures.Procedure2;

/**
 * The deployment environment has to deployed on a machine having ssh access to the test servers.
 * In case of the environment provided at CSE the head node is the sit server while the test servers are the ipsum[1,2,3,4] server.
 * 
 * all test properties have to be applied to a evaluation.properties file.
 */
@SuppressWarnings("all")
public class MontecarloDeploy {
  public static void main(final String[] args) {
    try {
      @Extension
      final EvaluationProperties properties = new EvaluationProperties();
      final ServerSetup serverSetup = new ServerSetup(properties);
      Runtime _runtime = Runtime.getRuntime();
      _runtime.exec(new String[] { "bash", "-c", ("mkdir " + properties.foldername) });
      final List<Pair<StringBuilder, Integer>> ipsumModelScripts = new ArrayList<Pair<StringBuilder, Integer>>();
      final Consumer<String> _function = (String ipsum) -> {
        final StringBuilder script = new StringBuilder();
        String _lineSeparator = System.lineSeparator();
        String _plus = ((((("echo \"running\" >" + properties.testfolder) + "/ipsum") + ipsum) + "/STATUS") + _lineSeparator);
        script.append(_plus);
        Pair<StringBuilder, Integer> _of = Pair.<StringBuilder, Integer>of(script, Integer.valueOf(0));
        ipsumModelScripts.add(_of);
      };
      ((List<String>)Conversions.doWrapArray(properties.ipsums)).forEach(_function);
      InputOutput.<String>println("prepare folder on sit and ipsums");
      serverSetup.prepareFolder();
      InputOutput.<String>println("prepare the script for the models");
      ModelSetup.setUpTestScripts(properties, ipsumModelScripts, properties.foldername);
      InputOutput.<String>println("deploy test script on sit and ipsums");
      serverSetup.deployTestScript(ipsumModelScripts);
      InputOutput.<String>println("wait for rsync to complete");
      Thread.sleep(60000);
      final Procedure2<String, Integer> _function_1 = (String ipsum, Integer index) -> {
        try {
          final String ipsumfolder = properties.getIpsumFolder(ipsum);
          String _format = String.format("cse@ipsum%s.cs.ovgu.de", ipsum);
          final SecureShellRunner ssh = new SecureShellRunner(_format);
          InputOutput.<String>println(("start run on ipsum " + ipsum));
          ssh.appendCommand((("cd " + ipsumfolder) + "; nohup ./run.sh > log.txt &"));
          ssh.run();
        } catch (Throwable _e) {
          throw Exceptions.sneakyThrow(_e);
        }
      };
      IterableExtensions.<String>forEach(((Iterable<String>)Conversions.doWrapArray(properties.ipsums)), _function_1);
      List<String> _list = IterableExtensions.<String>toList(((Iterable<String>)Conversions.doWrapArray(properties.ipsums)));
      String _string = _list.toString();
      String _plus = ("started test runs on ipsums " + _string);
      SlackMessage _slackMessage = new SlackMessage(_plus);
      properties.slackApi.call(_slackMessage);
      boolean running = true;
      while (running) {
        {
          InputOutput.<String>println("sleep and wait for finishing runs");
          Thread.sleep(20000);
          running = false;
          for (int i = 0; (i < ((List<String>)Conversions.doWrapArray(properties.ipsums)).size()); i++) {
            {
              final String ipsum = properties.ipsums[i];
              InputOutput.<String>println(("check run status on ipsum " + ipsum));
              final String ipsumfolder = properties.getIpsumFolder(ipsum);
              String _format = String.format("cse@ipsum%s.cs.ovgu.de", ipsum);
              final SecureShellRunner ssh = new SecureShellRunner(_format);
              ssh.appendCommand((("cd " + ipsumfolder) + "; cat STATUS"));
              ssh.run();
              final String out = ssh.getOutut();
              InputOutput.<String>println(((("  ipsum" + ipsum) + " is ") + out));
              boolean _equals = Objects.equal(out, "running");
              if (_equals) {
                running = true;
              }
            }
          }
        }
      }
      final Procedure2<String, Integer> _function_2 = (String ipsum, Integer index) -> {
        try {
          final String ipsumfolder = properties.getIpsumFolder(ipsum);
          final String rsyncOperation = ((((("rsync -rp cse@ipsum" + ipsum) + ".cs.ovgu.de:") + ipsumfolder) + "/  ") + ipsumfolder);
          InputOutput.<String>println(rsyncOperation);
          Runtime _runtime_1 = Runtime.getRuntime();
          _runtime_1.exec(new String[] { "bash", "-c", rsyncOperation });
        } catch (Throwable _e) {
          throw Exceptions.sneakyThrow(_e);
        }
      };
      IterableExtensions.<String>forEach(((Iterable<String>)Conversions.doWrapArray(properties.ipsums)), _function_2);
      InputOutput.<String>println("wait for rsync to complete");
      Thread.sleep(300000);
      final AnalyzeResults analyzer = new AnalyzeResults();
      final Procedure2<String, Integer> _function_3 = (String ipsum, Integer index) -> {
        final String ipsumfolder = properties.getIpsumFolder(ipsum);
        analyzer.addResult((ipsumfolder + "/results.csv"));
      };
      IterableExtensions.<String>forEach(((Iterable<String>)Conversions.doWrapArray(properties.ipsums)), _function_3);
      final String csvStringResult = analyzer.analyze();
      final Path pathToResultCSV = Paths.get((properties.testfolder + "/result.csv"));
      String _string_1 = csvStringResult.toString();
      byte[] _bytes = _string_1.getBytes();
      Files.write(pathToResultCSV, _bytes);
      final String copyToServerCommand = (((("cp " + pathToResultCSV) + " /var/www/html/montecarlo_results/") + properties.foldername) + 
        "_results.csv");
      InputOutput.<String>println(copyToServerCommand);
      Runtime _runtime_1 = Runtime.getRuntime();
      _runtime_1.exec(new String[] { "bash", "-c", copyToServerCommand });
      SlackMessage _slackMessage_1 = new SlackMessage("tests are finished. results are on sit");
      properties.slackApi.call(_slackMessage_1);
      SlackMessage _slackMessage_2 = new SlackMessage((("sit.ovgu.de/montecarlo_results/" + properties.foldername) + "_results.csv"));
      properties.slackApi.call(_slackMessage_2);
      InputOutput.<String>println("finished");
    } catch (Throwable _e) {
      throw Exceptions.sneakyThrow(_e);
    }
  }
}
