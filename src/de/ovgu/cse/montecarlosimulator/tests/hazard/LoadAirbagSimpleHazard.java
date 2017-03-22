package de.ovgu.cse.montecarlosimulator.tests.hazard;

public class LoadAirbagSimpleHazard extends LoadFQNHazardTest {
    public LoadAirbagSimpleHazard() {
        super("src/testfiles/airbag.saml", "src/testfiles/airbag.hazard");
    }
}
