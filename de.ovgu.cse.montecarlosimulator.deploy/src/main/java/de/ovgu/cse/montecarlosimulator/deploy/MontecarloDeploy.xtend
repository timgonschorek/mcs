package de.ovgu.cse.montecarlosimulator.deploy

import java.io.File
import java.io.FileInputStream
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.ArrayList
import java.util.List
import java.util.Properties
import org.apache.commons.io.FileUtils

class MontecarloDeploy {
	def static void main(String[] args) {
		val properties = new Properties
		properties.load(new FileInputStream("evaluation.properties"));
		val ipsums = properties.get("ipsum").toString.split(",")
		val runs = properties.get("runs").toString.split(",")
		val hazards = properties.get("hazards").toString.split(",")
		val models = properties.get("models").toString.split(",")
		val repeat = properties.get("repeat").toString.split(",")
		val version = properties.get("version")
		val foldername = LocalDateTime.now.format(DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm_ss")) + version.toString

		Runtime.getRuntime().exec(#["bash", "-c", "mkdir " + foldername])

		val List<Pair<StringBuilder, Integer>> ipsumModelScripts = new ArrayList
		val SecureShellRunner ssh = new SecureShellRunner("ipsum1.cs.ovgu.de")
		ipsums.forEach [ ipsum |
			val script = new StringBuilder
			val ipsumfolder = getIpsumFolder(foldername, ipsum)
			script.append('echo "running" > STATUS' + System.lineSeparator)
			ipsumModelScripts += Pair.of(script, 0)
			Runtime.getRuntime().exec(#["bash", "-c", "mkdir " + ipsumfolder])

			println("setup saml models for ipsum" + ipsum)
			var File dir = new File(".")
			for (File file : dir.listFiles()) {
				if (file.name.endsWith((".saml"))) {
					println("  copied " + file.name + " to folder for ipsum" + ipsum)
					FileUtils.copyFileToDirectory(file, new File(ipsumfolder))
				}
				val montecarlojar = "mcs" + version.toString + ".jar"
				if (file.name.equals((montecarlojar))) {
					println("  copied " + montecarlojar + " to folder for ipsum" + ipsum)
					FileUtils.copyFileToDirectory(file, new File(ipsumfolder))
				}
			}

			println("create folders on ipsum" + ipsum)
			println("mkdir " + "/home/cse/montecarlo_deploy/" + foldername)
			ssh.appendCommand("mkdir " + "/home/cse/montecarlo_deploy/" + foldername)
			println("mkdir " + getIpsumFolder(foldername, ipsum))
			ssh.appendCommand("mkdir " + ipsumfolder)
			ssh.appendCommand("exit")
			ssh.run()
		]

		models.forEach [ model |
			val pathLength = properties.get(model + ".pathLength").toString
			val runsModels = extractInheritableValue(properties, model, runs, "runs")
			val hazardModels = extractInheritableValue(properties, model, hazards, "hazards")
			val repeatModels = extractInheritableValue(properties, model, repeat, "repeat")
			val outputFile = "results.csv"
			for (var i = 0; i < Integer.parseInt(repeatModels.get(0)); i++) {
				runsModels.forEach [ run |
					hazardModels.forEach [ hazardPathLength |
						val minimalIpsum = getMinimalIpsum(ipsumModelScripts)
						val ipsumScript = ipsumModelScripts.get(minimalIpsum).key
						val ipsumRuns = ipsumModelScripts.get(minimalIpsum).value + Integer.parseInt(run)
						ipsumScript.append(
							String.format("java -jar mcs.jar -f %s.saml -n %s -r %s -l %s -o %s; %s", model,
								hazardPathLength, run, pathLength, outputFile, System.lineSeparator))
						ipsumModelScripts.set(minimalIpsum, Pair.of(ipsumScript, ipsumRuns))
					]
				]
			}
		]

		ipsums.forEach [ ipsum, index |
			val script = ipsumModelScripts.get(index).key
			val ipsumfolder = getIpsumFolder(foldername, ipsum)
			script.append('echo "finished" > STATUS');
			val pathToModelScript = ipsumfolder + "/run.sh"
			Files.write(Paths.get(pathToModelScript), script.toString.bytes)

			val rsyncOperation = "rsync -r " + ipsumfolder + "/ cse@ipsum1.cs.ovgu.de:" + ipsumfolder
			println(rsyncOperation)
			Runtime.getRuntime().exec(#["bash", "-c", rsyncOperation])
		]

		ssh.appendCommand("ls -lt")
		ssh.appendCommand("exit")
		ssh.run()
		print(ssh.outut)

	// done: 1) create scripts
	// done: 2) move saml files to ipsum folders
	// done: 3) deploy scripts to ipsums
	// 4) start scripts on ipsums
	// 5) poll every 2 minutes
	// 5.1) status reports to slack
	// 6) if finished move results to head
	// 6) analyze results
	// 7) move results to webserver
	// 8) slack
	}

	protected def static String getIpsumFolder(String foldername, String ipsum) {
		"/home/cse/montecarlo_deploy/" + foldername + "/ipsum" + ipsum
	}

	def static int getMinimalIpsum(List<Pair<StringBuilder, Integer>> ipsums) {
		val List<Integer> minimumValues = new ArrayList
		minimumValues += Integer.MAX_VALUE // minimum
		minimumValues += 0 // minimum index
		ipsums.forEach [ ipsum, index |
			if (ipsum.value < minimumValues.get(0)) {
				minimumValues.set(0, ipsum.value)
				minimumValues.set(1, index)
			}
		]
		return minimumValues.get(1)
	}

	protected def static String[] extractInheritableValue(Properties properties, String model, String[] runs,
		String type) {
		if (properties.get(model + "." + type).toString == "inherit")
			runs
		else
			properties.get(model + "." + type).toString.split(",")
	}
}
