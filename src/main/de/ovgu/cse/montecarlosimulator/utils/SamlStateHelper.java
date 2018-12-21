package de.ovgu.cse.montecarlosimulator.utils;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.ovgu.cse.satdcca.utils.SamlModelHelper;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.EnumerationElement;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class SamlStateHelper {
	
	public static List<Byte> getStateVector(SimulatorHistoryState state) {
		
		Map<Declaration, BigDecimal> numValues = state.getNumericStateValues();
		Map<Declaration, EnumerationElement> EnumValues = state.getEnumStateValues();
		
		List<Declaration> sortedNumDecs = asSortedList(numValues.keySet());
		List<Declaration> sortedEnumDecs = asSortedList(EnumValues.keySet());
		
		List<byte[]> vector = new ArrayList<byte[]>();
//		ByteBuffer buf = ByteBuffer.allocateDirect((sortedNumDecs.size() + sortedEnumDecs.size()) * 4);
		
		for (Declaration dec : sortedNumDecs) {
			vector.add(numValues.get(dec).toBigInteger().toByteArray());
			
		}
		for (Declaration dec : sortedEnumDecs) {
			vector.add(EnumValues.get(dec).getEnumerationValue().toString().getBytes());
		}
		
		
//		BitSet value = new BitSet();
		List<Byte> value = new ArrayList<Byte>();
		
		for (byte[] val : vector) {
			for (int i = 0; i < val.length; i++) {
				value.add(val[i]);
			}
		}
		
		
		return value;
	}
	
	private static List<Declaration> asSortedList(Collection<Declaration> c){
		List<Declaration> list = new ArrayList<Declaration>(c);
		list.sort(new Comparator<Declaration>() {
			public int compare(Declaration dec1, Declaration dec2) {return SamlAstHelper.getFQN(dec1).compareTo(SamlAstHelper.getFQN(dec2));}});
//		java.util.Collections.sort(list);
		return list;
	}

}
