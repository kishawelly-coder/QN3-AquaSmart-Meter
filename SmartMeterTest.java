public class SmartMeterTest {

    public static void main(String[] args) {
        SmartMeterTest t = new SmartMeterTest();
        t.testLoadTokenReopensClosedValve();
        t.testConsumptionBeyondAvailableCreditClosesValve();
        System.out.println("All tests passed");
    }

    public void testLoadTokenReopensClosedValve() {
        // Arrange: Instantiate a meter and drain credit completely to trip the shut-off
        // valve
        SmartMeter meter = new SmartMeter("SM-KAL-001", 50.0);
        meter.recordConsumption(1.0); // Cost = UGX 50. Balance hits 0, valve closes.

        assertFalse(meter.isValveOpen(), "Sanity check: Valve must be closed when credit drops to 0");

        // Act: Load a fresh token
        meter.loadToken(1000.0);

        // Assert: Ensure valve state successfully flips back to open
        assertTrue(meter.isValveOpen(), "Loading a token must automatically re-open a closed valve.");
        assertEquals(1000.0, meter.getCreditBalance(), 0.001);
    }

    public void testConsumptionBeyondAvailableCreditClosesValve() {
        // Arrange: Instantiate a meter with a clear baseline balance (e.g., UGX 100)
        SmartMeter meter = new SmartMeter("SM-KAL-002", 100.0);

        // Act: Request consumption that exceeds current credit value (3 litres * 50 =
        // UGX 150)
        boolean waterDispensed = meter.recordConsumption(3.0);

        // Assert: Confirm the cutoff routine behaves as intended
        assertTrue(waterDispensed, "Initial water should dispense on the cutoff event transaction loop.");
        assertEquals(0.0, meter.getCreditBalance(), 0.001, "Credit balance must be reset cleanly to 0.");
        assertFalse(meter.isValveOpen(),
                "Mechanical valve must lock closed when consumption drives credit to or below zero.");
    }

    private void assertFalse(boolean condition, String message) {
        if (condition)
            throw new AssertionError(message);
    }

    private void assertEquals(double expected, double actual, double delta) {
        if (!(Math.abs(expected - actual) <= delta))
            throw new AssertionError("Expected: " + expected + " but was: " + actual);
    }

    private void assertEquals(double expected, double actual, double delta, String message) {
        if (!(Math.abs(expected - actual) <= delta))
            throw new AssertionError(message + " (Expected: " + expected + " but was: " + actual + ")");
    }

    private void assertTrue(boolean condition, String message) {
        if (!condition)
            throw new AssertionError(message);
    }
}