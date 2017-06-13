package de.ovgu.cse.montecarlosimulator.deploy.runner

import de.ovgu.cse.montecarlosimulator.deploy.AnalyzeResults
import de.ovgu.cse.montecarlosimulator.deploy.EvaluationProperties
import de.ovgu.cse.montecarlosimulator.deploy.ServerSetup
import java.nio.file.Files
import java.nio.file.Paths
import net.gpedro.integrations.slack.SlackMessage

// runnable with: java -jar this.jar "foldername"
class AnalyzeRunner {
	val properties = new EvaluationProperties
	val ServerSetup serverSetup;

	new() {
		serverSetup = new ServerSetup(properties)
	}

	def static void main(String[] args) {
		val runner = new AnalyzeRunner
		runner.runAnalyze(args.get(0))
	}

	def runAnalyze(String foldername) {
		properties.foldername = foldername
		print("Begin to Analyze")
		println("  copy data from ipsums, wait for rsync to complete")
		properties.ipsums.forEach [ ipsum, index |
			val ipsumfolder = properties.getIpsumFolder(ipsum)
			val rsyncOperation = "rsync -rp cse@ipsum" + ipsum + ".cs.ovgu.de:" + ipsumfolder + "/  " + ipsumfolder
			println(rsyncOperation)
			Runtime.getRuntime().exec(#["bash", "-c", rsyncOperation])
		]

		Thread.sleep(150000)
		val analyzer = new AnalyzeResults
		properties.ipsums.forEach [ ipsum, index |
			val ipsumfolder = properties.getIpsumFolder(ipsum)
			analyzer.addResult(ipsumfolder + "/results.csv")
		]

		val csvStringResult = analyzer.analyze
		val pathToResultCSV = Paths.get(foldername + "/result.csv")
		Files.write(pathToResultCSV, csvStringResult.toString.bytes)

		val copyToServerCommand = "cp " + pathToResultCSV + " /var/www/html/montecarlo_results/" + foldername +
			"_results.csv"
		println(copyToServerCommand)
		Runtime.getRuntime().exec(#["bash", "-c", copyToServerCommand])
		properties.slackApi.call(new SlackMessage("tests are finished. results are on sit"))
		properties.slackApi.call(new SlackMessage("sit.ovgu.de/montecarlo_results/" + foldername + "_results.csv"))
		println("finished")
	}
}
