// SavingAccount.java
// Represents a saving account in the bank system

public class SavingAccount extends Account {
   private double interestRate; // interest rate for saving accounts (0.5% default)

   public SavingAccount(int accountNumber, int pin, double availableBalance, double totalBalance, String accountType) {
      super(accountNumber, pin, availableBalance, totalBalance, accountType);
      this.interestRate = 0.5; // default interest rate (0.5%)
   }

   // getter for interest rate
   public double getInterestRate() {
      return interestRate;
   }

   // setter for interest rate
   public void setInterestRate(double interestRate) {
      this.interestRate = interestRate;
   }
}
