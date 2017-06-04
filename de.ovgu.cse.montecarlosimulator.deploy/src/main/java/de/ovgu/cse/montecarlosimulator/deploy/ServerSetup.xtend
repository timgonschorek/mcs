package de.ovgu.cse.montecarlosimulator.deploy

import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.attribute.PosixFilePermission
import java.util.ArrayList
import java.util.HashSet
import java.util.List
import java.util.Set
import org.apache.commons.io.FileUtils

class ServerSetup {
	final extension val EvaluationProperties properties;

	new(EvaluationProperties p) {
		properties = p
	}

	public def void prepareFolder() {
		Runtime.getRuntime().exec(#["bash", "-c", "mkdir " + foldername])
		val List<Pair<StringBuilder, Integer>> ipsumModelScripts = new ArrayList

		println("prepare folder on sit and ipsums")
		var File dir = new File(".")
		for (File file : dir.listFiles()) {
			if (file.name.endsWith(".saml") || file.name.equals(montecarlojar) || file.name.endsWith(".xml")) {
				println("  copied " + file.name + " to test folder " + foldername)
				FileUtils.copyFileToDirectory(file, new File(testfolder))
				setPermissions(Paths.get(foldername + "/" + file.name))
			}
		}

		// prepare folders on ipsum
		ipsums.forEach [ ipsum |
			val script = new StringBuilder
			val ipsumfolder = getIpsumFolder(ipsum)
			script.append('echo "running" >' + testfolder + '/ipsum' + ipsum + '/STATUS' + System.lineSeparator)
			ipsumModelScripts += Pair.of(script, 0)
			Runtime.getRuntime().exec(#["bash", "-c", "mkdir " + ipsumfolder])
			for (File file : new File(".").listFiles()) {
				if (file.name.endsWith((".xml"))) {
					println("  copied " + file.name + " to folder for ipsum" + ipsum)
					FileUtils.copyFileToDirectory(file, new File(ipsumfolder))
				}
			}
			val SecureShellRunner ssh = new SecureShellRunner(String.format("cse@ipsum%s.cs.ovgu.de", ipsum))
			println(
				"create folders on ipsum" + ipsum
			)
			println("  mkdir " + "/home/cse/montecarlo_deploy/" + foldername)
			ssh.appendCommand("mkdir " + "/home/cse/montecarlo_deploy/" + foldername + ";")
			println("  mkdir " + ipsumfolder)
			ssh.appendCommand("mkdir " + ipsumfolder)
			ssh.run()
		]
	}

	protected def void setPermissions(Path file) {
		println("  add permisions to " + file)
		var Set<PosixFilePermission> perms = new HashSet()
		perms.add(PosixFilePermission.OWNER_READ)
		perms.add(PosixFilePermission.OWNER_WRITE)
		perms.add(PosixFilePermission.OWNER_EXECUTE)
		perms.add(PosixFilePermission.OTHERS_READ)
		perms.add(PosixFilePermission.OTHERS_WRITE)
		perms.add(PosixFilePermission.OWNER_EXECUTE)
		perms.add(PosixFilePermission.GROUP_READ)
		perms.add(PosixFilePermission.GROUP_WRITE)
		perms.add(PosixFilePermission.GROUP_EXECUTE)
		Files.setPosixFilePermissions(file, perms)
	}

	def deployTestScript(java.util.List<Pair<StringBuilder, Integer>> ipsumModelScripts) {
		ipsums.forEach [ ipsum, index |
			val script = ipsumModelScripts.get(index).key
			val ipsumfolder = getIpsumFolder(ipsum)
			script.append('echo "finished" > ' + testfolder + '/ipsum' + ipsum + '/STATUS');
			val pathToModelScript = Paths.get(ipsumfolder + "/run.sh")
			Files.write(pathToModelScript, script.toString.bytes)
			setPermissions(pathToModelScript)
			println("  chmod 775 " + pathToModelScript)
			Runtime.getRuntime().exec("chmod 775 " + pathToModelScript);

			val rsyncOperation = "rsync -rp " + ipsumfolder + "/ cse@ipsum " + ipsum + ".cs.ovgu.de:" + ipsumfolder
			println("  " + rsyncOperation)
			Runtime.getRuntime().exec(#["bash", "-c", rsyncOperation])
			val rsyncOperation2 = "rsync -rp " + testfolder + "/ cse@ipsum" + ipsum + ".cs.ovgu.de:" + testfolder
			println("  " + rsyncOperation2)
			Runtime.getRuntime().exec(#["bash", "-c", rsyncOperation2])

		]
	}

}
