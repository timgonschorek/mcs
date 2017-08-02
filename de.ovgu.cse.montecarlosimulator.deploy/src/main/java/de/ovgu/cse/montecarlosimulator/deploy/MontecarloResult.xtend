package de.ovgu.cse.montecarlosimulator.deploy

class MontecarloResult {
	public val String modelName;
	public val int hazards;
	public val int runs;
	public val int length;
	
	new(String modelName, int hazards, int runs, int length) {
		this.modelName = modelName
		this.hazards = hazards
		this.runs = runs
		this.length = length
	}
	
	override hashCode() {
		(modelName + hazards + runs).hashCode
	}
	
	override equals(Object o) {
		if (!(o instanceof MontecarloResult))  {
			return false
		}
		val otherObject = o as MontecarloResult
		return otherObject.modelName == modelName && otherObject.runs == runs && otherObject.hazards == hazards && otherObject.length == length
	}
	
	def String toCSV() {
		return modelName + ";" + hazards + ";" + runs + ";" + length
	}
}