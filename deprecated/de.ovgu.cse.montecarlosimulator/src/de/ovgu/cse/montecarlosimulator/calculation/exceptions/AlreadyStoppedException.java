package de.ovgu.cse.montecarlosimulator.calculation.exceptions;

public class AlreadyStoppedException extends Exception {

	private static final long serialVersionUID = 4139113251821696579L;

	public AlreadyStoppedException() {
	}

	@Override
	public String toString() {
		return "Thread was already stopped!";
	}
}
