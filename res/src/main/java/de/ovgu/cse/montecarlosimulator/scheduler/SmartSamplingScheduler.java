//package de.ovgu.cse.montecarlosimulator.scheduler;
//
//import java.math.BigInteger;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Random;
//import java.util.TreeSet;
//
//import de.ovgu.cse.vecs.saml.SamlSystem;
//import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignment;
//
////TODO: make superclass / interface for scheduler 
//public class SmartSamplingScheduler extends MonteCarloScheduler{
//	
//	
//	public SmartSamplingScheduler(float greed, float history, List<NondeterministicAssignment> assignments,
//			List<Integer> assignmentIDs, SamlSystem system) {
//		super(greed, history, assignments, assignmentIDs, system);
//		// TODO Auto-generated constructor stub
//		this.initialSeed = new BigInteger(String.valueOf(new Random().nextLong()));
//		this.lastSeed = initialSeed;
//	}
//
//	
////	public SmartSamplingScheduler(String seed, ) {
////		super(0.5, 0.5, )
////		this.initialSeed = new BigInteger(seed);
////	}
//	
//	private BigInteger initialSeed;
//	private boolean first = true;
//	private BigInteger lastSeed;
//	private BigInteger m = new BigInteger("179427947");
//
////	public SmartSamplingScheduler( int initialSeed) {
////		this.initialSeed = initialSeed;
////	}
//	
//	
//	@Override
//	public Map<List<Integer>, Double> getActiveActions(List<List<Byte>> state){
//		//TODO: cache states and actions
//		//TODO: resolve choice of action and return it
//		
//		Map<List<Integer>, Double> actions = super.getActiveActions(state);
//		
//		if (actions.isEmpty()) {
//			this.hashState(state);
//			return null;
//		}
//		
//		Random rand = new Random(hashState(state));
//		int choice = rand.nextInt(actions.size());
//		Map<List<Integer>, Double> result = new HashMap<List<Integer>, Double>();
//		List<Integer>[] actionSet = (List<Integer>[]) new TreeSet<List<Integer>>(actions.keySet()).toArray();
//		result.put(actionSet[choice], 1d);
//		return result;
//		
//	}
//	
//	private long hashState(List<List<Byte>> state) {
//		List<Byte> _state = new ArrayList<>();
//		for (List<Byte> val : state) {
//			_state.addAll(val);
//		}
////		
////		BigInteger current = lastSeed.add(new BigInteger(String.valueOf(state.size())))
//		BigInteger bi = new BigInteger(String.valueOf(_state.size() * 8)); // total number of bits used for state;
//		BigInteger vi = new BigInteger(String.valueOf(state.size()));
//		
//		BigInteger hi1_mod = lastHash(bi);
//		
//		BigInteger result = hi1_mod.add(vi.mod(m));
//		result = result.mod(m);
//		lastSeed = result;
//		return result.longValue();
//		
//	}
//
//	private BigInteger lastHash(BigInteger j) {
//		//(hi-1 * 2^j) mod m = (hi-1*2^j-1)mod m + (hi-1*2^j-1)mod m 
//		
//		if (j.compareTo(BigInteger.ZERO) > 0) {
//			return lastHash(j.subtract(BigInteger.ONE)).add(lastHash(j.subtract(BigInteger.ONE)));
//		}
//		
//		return lastSeed.multiply(new BigInteger("2").pow(0)).mod(m);
//		
//		
//		
//	}
//	
//	@Override
//	public String toString() {
//		return this.initialSeed.toString() + "\n" + m.toString();
//		
//	}
//}
