// ChequeAccount.java
// Represents a cheque account in the bank system

public class ChequeAccount extends Account {
    private double limitPerCheque; // cheque limit (default HKD 10,000)

    public ChequeAccount(int accountNumber, int pin, double availableBalance, double totalBalance, String accountType) {
        super(accountNumber, pin, availableBalance, totalBalance, accountType);
        this.limitPerCheque = 10000; // default limit per cheque (HKD 10,000)
    }

    // getter for cheque limit
    public double getLimitPerCheque() {
        return limitPerCheque;
    }

    // setter for cheque limit
    public void setLimitPerCheque(double limitPerCheque) {
        this.limitPerCheque = limitPerCheque;
    }
}
