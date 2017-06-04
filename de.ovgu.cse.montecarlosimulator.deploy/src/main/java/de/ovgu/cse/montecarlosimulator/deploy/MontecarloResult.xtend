package de.ovgu.cse.montecarlosimulator.deploy

class MontecarloResult {
	public val String modelName;
	public val int hazards;
	public val int runs;
	
	new(String modelName, int hazards, int runs) {
		this.modelName = modelName
		this.hazards = hazards
		this.runs = runs
	}
	
	override hashCode() {
		(modelName + hazards + runs).hashCode
	}
	
	override equals(Object o) {
		if (!(o instanceof MontecarloResult))  {
			return false
		}
		val otherObject = o as MontecarloResult
		return otherObject.modelName == modelName && otherObject.runs == runs && otherObject.hazards == hazards
	}
	
	def String toCSV() {
		return modelName + ";" + hazards + ";" + runs
	}
}