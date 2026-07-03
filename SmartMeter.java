public class SmartMeter {
    // (i) Private fields as specified
    private String meterId;
    private double creditBalance;
    private boolean valveOpen;

    // (ii) Constructor initializing parameters and establishing an open valve
    public SmartMeter(String meterId, double openingBalance) {
        this.meterId = meterId;
        this.creditBalance = openingBalance;
        this.valveOpen = true;
    }

    // (iii) Method to top up credit and reset mechanical valve state if closed
    public double loadToken(double amount) {
        if (amount > 0) {
            this.creditBalance += amount;
            this.valveOpen = true; // Re-opens the valve if it was closed
        }
        return this.creditBalance;
    }

    // (iv) Processes consumption, calculates cost, and handles automatic safety cutoff
    public boolean recordConsumption(double litres) {
        // If the valve is closed or balance is already zero, block water output immediately
        if (!this.valveOpen || this.creditBalance <= 0) {
            return false; 
        }

        // Each litre costs UGX 50
        double transactionCost = litres * 50.0;
        this.creditBalance -= transactionCost;

        // Condition check: if credit reaches or falls below zero, cap at 0 and shut valve
        if (this.creditBalance <= 0) {
            this.creditBalance = 0.0;
            this.valveOpen = false;
        }

        return true; // Water was successfully dispensed during this event
    }

    // Public encapsulation getters for explicit testing validation
    public String getMeterId() {
        return meterId;
    }

    public double getCreditBalance() {
        return creditBalance;
    }

    public boolean isValveOpen() {
        return valveOpen;
    }
}