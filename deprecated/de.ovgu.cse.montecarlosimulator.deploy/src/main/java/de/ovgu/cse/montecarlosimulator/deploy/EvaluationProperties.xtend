package de.ovgu.cse.montecarlosimulator.deploy

import java.io.FileInputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Properties
import net.gpedro.integrations.slack.SlackApi

class EvaluationProperties {
	public final val Properties properties;
	public final val String[] models;
	public final val String version;
	public final val String montecarlojar;
	public final val String[] runs;
	public final val String[] hazards;
	public final val String[] repeat;
	public final val String[] ipsums;
	public final val String testfolder;
	public final val String pathLogging;
	public final val String main_folder;
	public var String foldername;
	public final val SlackApi slackApi;

	new() {
		properties = new Properties
		properties.load(new FileInputStream("evaluation.properties"));
		models = properties.get("models").toString.split(",")
		main_folder = properties.get("folder").toString
		version = properties.get("version").toString
		montecarlojar = "mcs_" + version.toString + ".jar"
		runs = properties.get("runs").toString.split(",")
		hazards = properties.get("hazards").toString.split(",")
		repeat = properties.get("repeat").toString.split(",")
		ipsums = properties.get("ipsum").toString.split(",")
		pathLogging = properties.get("pathLogging").toString
		foldername = LocalDateTime.now.format(DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm_ss")) + version.toString
		testfolder = getTestFolder(foldername)
		slackApi = new SlackApi("https://hooks.slack.com/services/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")
	}

	private def String getTestFolder(String foldername) {
		"/home/cse/" + main_folder + "/" + foldername
	}

	public def String getIpsumFolder(String ipsum) {
		"/home/cse/" + main_folder + "/" + foldername + "/ipsum" + ipsum
	}
}
