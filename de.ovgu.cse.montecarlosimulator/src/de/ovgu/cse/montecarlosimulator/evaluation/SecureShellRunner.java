package de.ovgu.cse.montecarlosimulator.evaluation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

public class SecureShellRunner {

	private String _host;
	private String _error;
	private String _output;

	private StringBuilder _sb = new StringBuilder();

	public SecureShellRunner(String host) {
		_host = host;
	}

	public SecureShellRunner appendCommand(String command) {
		return this;
	}

	public void run() throws IOException, InterruptedException {
		final ProcessBuilder pb = new ProcessBuilder("ssh", _host, _sb.toString());
		final Process p = pb.start();

		final BufferedReader errStream = new BufferedReader(new InputStreamReader(p.getErrorStream()));
		final BufferedReader outStream = new BufferedReader(new InputStreamReader(p.getInputStream()));

		_error = readStream(errStream);
		_output = readStream(outStream);

		p.waitFor(10, TimeUnit.SECONDS);
		_sb = new StringBuilder();
	}

	private String readStream(BufferedReader stream) throws IOException {
		StringBuilder content = new StringBuilder();
		String line;
		while ((line = stream.readLine()) != null) {
			content.append(line);
		}
		return content.toString();
	}

	public String getError() {
		return _error;
	}

	public String getOutut() {
		return _output;
	}

}