package de.ovgu.cse.montecarlosimulator.sampling;

import de.ovgu.cse.vecs.saml.SamlSystem;

/**
 * The scope of this class is to implement a general sampling object that takes a saml system and generates a set of
 * paths from this <code>SamlSystem</code>
 */
public class Sampler {
    private SamlSystem m_samlSystem;

    public Sampler(SamlSystem samlSystem){
        this.m_samlSystem = samlSystem;
    }

    public void generateSamplePath(int pathLength){

    }
}
