package de.ovgu.cse.montecarlosimulator.tests.hazard;

public class LoadPowerSupplyHazard extends LoadFQNHazardTest {
    public LoadPowerSupplyHazard() {
        super("src/testfiles/power_supply.saml", "src/testfiles/test.hazard");
    }
}
