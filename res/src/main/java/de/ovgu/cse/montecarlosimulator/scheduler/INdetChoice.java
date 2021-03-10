package de.ovgu.cse.montecarlosimulator.scheduler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

public interface INdetChoice extends Cloneable{
	
	public void makeChoice();
	public int getForId(int id);
}
