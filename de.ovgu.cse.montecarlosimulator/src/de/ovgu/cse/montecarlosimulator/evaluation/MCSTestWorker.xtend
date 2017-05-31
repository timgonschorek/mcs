package de.ovgu.cse.montecarlosimulator.evaluation

import java.io.FileInputStream
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Properties

class MCSTestWorker {
	def static void main(String[] args) {
		val properties = new Properties
		properties.load(new FileInputStream("evaluation.properties"));
		val ipsums = properties.get("ipsum").toString.split(",")
		val runs = properties.get("runs").toString.split(",")
		val hazards = properties.get("hazards").toString.split(",")
		val models = properties.get("models").toString.split(",")
		val repeat = properties.get("repeat").toString.split(",")
		val version = properties.get("version").toString.split(",")
		val foldername = LocalDateTime.now.format(DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm_ss")) + version.toString
		
		Runtime.getRuntime().exec(#["bash", "-c", "mkdir " + foldername])
		
		models.forEach [ model |
			val script = new StringBuilder
			val pathLength = properties.get(model + ".pathLength").toString
			val runsModels = extractInheritableValue(properties, model, runs, "runs")
			val hazardModels = extractInheritableValue(properties, model, hazards, "hazards")
			val repeatModels = extractInheritableValue(properties, model, repeat, "repeat")
			val outputFile = "results.csv"
			script.append('echo "running" > STATUS' + System.lineSeparator);
			for (var i = 0; i < Integer.parseInt(repeatModels.get(0)); i++) {
				runsModels.forEach [ run |
					hazardModels.forEach [ hazardPathLength |
						script.append(
							String.format("java -jar mcs.jar -f %s.saml -n %s -r %s -l %s -o %s %s", model,
								hazardPathLength, run, pathLength, outputFile, System.lineSeparator))
					]
				]
			}
			script.append('echo "finished" > STATUS');
			print(script)
			
			val pathToModelScript = "/home/cse/montecarlo_deploy/" + foldername + "/" + model + ".sh"
			Files.write(Paths.get(pathToModelScript), script.toString.bytes)
		]

		

		val SecureShellRunner ssh = new SecureShellRunner("cse@ipsum1.cs.ovgu.de")
		ssh.appendCommand("ls -ltr")
		ssh.run()
	}

	protected def static String[] extractInheritableValue(Properties properties, String model, String[] runs,
		String type) {
		if (properties.get(model + "." + type).toString == "inherit")
			runs
		else
			properties.get(model + "." + type).toString.split(",")
	}
}
