package de.ovgu.cse.montecarlosimulator.deploy

import java.nio.file.Files
import java.nio.file.Paths
import java.util.ArrayList
import java.util.List
import net.gpedro.integrations.slack.SlackMessage

/**
 * The deployment environment has to deployed on a machine having ssh access to the test servers. 
 * In case of the environment provided at CSE the head node is the sit server while the test servers are the ipsum[1,2,3,4] server.
 * 
 * all test properties have to be applied to a evaluation.properties file. 
 */
class MontecarloDeploy {
	def static void main(String[] args) {
		val extension properties = new EvaluationProperties
		val ServerSetup serverSetup = new ServerSetup(properties)

		Runtime.getRuntime().exec(#["bash", "-c", "mkdir " + foldername])
		val List<Pair<StringBuilder, Integer>> ipsumModelScripts = new ArrayList
		// prepare folders on ipsum
		ipsums.forEach [ ipsum |
			val script = new StringBuilder
			script.append('echo "running" >' + testfolder + '/ipsum' + ipsum + '/STATUS' + System.lineSeparator)
			ipsumModelScripts += Pair.of(script, 0)
		]

		println("prepare folder on sit and ipsums")
		serverSetup.prepareFolder()
		
		println("prepare the script for the models")
		ModelSetup.setUpTestScripts(properties, ipsumModelScripts, foldername)
		
		println("deploy test script on sit and ipsums")
		serverSetup.deployTestScript(ipsumModelScripts)

		println("wait for rsync to complete")
		Thread.sleep(60000)
		ipsums.forEach [ ipsum, index |
			val ipsumfolder = getIpsumFolder(ipsum)
			val SecureShellRunner ssh = new SecureShellRunner(String.format("cse@ipsum%s.cs.ovgu.de", ipsum))
			println("start run on ipsum " + ipsum)
			ssh.appendCommand("cd " + ipsumfolder + "; nohup ./run.sh > log.txt &");
			ssh.run();
		]
		slackApi.call(new SlackMessage("started test runs on ipsums " + ipsums.toList.toString))

		var running = true
		while (running) {
			println("sleep and wait for finishing runs")
			Thread.sleep(20000)
			running = false
			for (var i = 0; i < ipsums.size; i++) {
				val ipsum = ipsums.get(i)
				println("check run status on ipsum " + ipsum)
				val ipsumfolder = getIpsumFolder(ipsum)
				val SecureShellRunner ssh = new SecureShellRunner(String.format("cse@ipsum%s.cs.ovgu.de", ipsum))
				ssh.appendCommand("cd " + ipsumfolder + "; cat STATUS")
				ssh.run()
				val out = ssh.outut
				println("  ipsum" + ipsum + " is " + out)
				if (out == "running") {
					running = true
				}
			}
		}

		ipsums.forEach [ ipsum, index |
			val ipsumfolder = getIpsumFolder(ipsum)
			val rsyncOperation = "rsync -rp cse@ipsum" + ipsum + ".cs.ovgu.de:" + ipsumfolder + "/  " + ipsumfolder
			println(rsyncOperation)
			Runtime.getRuntime().exec(#["bash", "-c", rsyncOperation])
		]

		println("wait for rsync to complete")
		Thread.sleep(300000)
		val analyzer = new AnalyzeResults
		ipsums.forEach [ ipsum, index |
			val ipsumfolder = getIpsumFolder(ipsum)
			analyzer.addResult(ipsumfolder + "/results.csv")
		]

		val csvStringResult = analyzer.analyze
		val pathToResultCSV = Paths.get(testfolder + "/result.csv")
		Files.write(pathToResultCSV, csvStringResult.toString.bytes)

		val copyToServerCommand = "cp " + pathToResultCSV + " /var/www/html/montecarlo_results/" + foldername +
			"_results.csv"
		println(copyToServerCommand)
		Runtime.getRuntime().exec(#["bash", "-c", copyToServerCommand])
		slackApi.call(new SlackMessage("tests are finished. results are on sit"))
		slackApi.call(new SlackMessage("sit.ovgu.de/montecarlo_results/" + foldername + "_results.csv"))
		println("finished")

	// done: 1) create scripts
	// done: 2) move saml files to ipsum folders
	// done: 3) deploy scripts to ipsums
	// done 4) start scripts on ipsums
	// done 5) poll every 2 minutes
	// done 5.1) status reports to slack
	// done 6) if finished move results to head
	// done 6) analyze results
	// 7) move results to webserver
	// 8) slack
	}







}
