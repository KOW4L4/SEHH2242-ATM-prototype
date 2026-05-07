// BankDatabase.java
// Represents the bank account information database 

public class BankDatabase
{
   private Account accounts[]; // array of Accounts
   
   // no-argument BankDatabase constructor initializes accounts
   public BankDatabase()
   {
      accounts = new Account[ 3 ]; // just 3 accounts for testing
      accounts[ 0 ] = new ChequeAccount( 12345, 54321, 20000.0, 22000.0 , "Cheque");
      accounts[ 1 ] = new SavingAccount( 98765, 56789, 15000, 15000, "Saving" );  
      accounts[ 2 ] = new Account( 11111, 22222, 18000.50, 18000.50, "General");  

   } // end no-argument BankDatabase constructor
   
   // retrieve Account object containing specified account number
   Account getAccount( int accountNumber )
   {
      // loop through accounts searching for matching account number
      for ( Account account : accounts )
      {
         // return current account if match found
         if ( account.getAccountNumber() == accountNumber )
            return account;
      } // end for

      return null; // if no matching account was found, return null
   } // end method getAccount

   // check if an account number exists in the database to decide continue or re-enter
   public boolean isAccountExist(int accountNumber) 
   {
      // Loop through all accounts to see if one matches the account number
      for (Account account : accounts) {
          if (account.getAccountNumber() == accountNumber) {
              return true; // Account found
          }
      }
      return false; // Account not found
    }

   // determine whether user-specified account number and PIN match
   // those of an account in the database
   public boolean authenticateUser( int userAccountNumber, int userPIN )
   {
      // attempt to retrieve the account with the account number
      Account userAccount = getAccount( userAccountNumber );

      // if account exists, return result of Account method validatePIN
      if ( userAccount != null )
         return userAccount.validatePIN( userPIN );
      else
         return false; // account number not found, so return false
   } // end method authenticateUser

   // return available balance of Account with specified account number
   public double getAvailableBalance( int accountNumber )
   {
      Account account = getAccount(accountNumber);
      return (account != null) ? account.getAvailableBalance() : 0;
   } // end method getAvailableBalance

   // return total balance of Account with specified account number
   public double getTotalBalance( int accountNumber )
   {
      Account account = getAccount(accountNumber);
      return (account != null) ? account.getTotalBalance() : 0;
   } // end method getTotalBalance

   // credit an amount to Account with specified account number
   public void credit( int accountNumber, double amount )
   {
      Account account = getAccount(accountNumber);
      if (account != null) {
         account.credit(amount); // add to the available and total balance
      }
   } // end method credit

   // debit an amount from of Account with specified account number
   public void debit( int accountNumber, double amount )
   {
      Account account = getAccount(accountNumber);
      if (account != null) {
         account.debit(amount); // reduce the available and total balance
      }
   } // end method debit
} // end class BankDatabase



/**************************************************************************
 * (C) Copyright 1992-2007 by Deitel & Associates, Inc. and               *
 * Pearson Education, Inc. All Rights Reserved.                           *
 *                                                                        *
 * DISCLAIMER: The authors and publisher of this book have used their     *
 * best efforts in preparing the book. These efforts include the          *
 * development, research, and testing of the theories and programs        *
 * to determine their effectiveness. The authors and publisher make       *
 * no warranty of any kind, expressed or implied, with regard to these    *
 * programs or to the documentation contained in these books. The authors *
 * and publisher shall not be liable in any event for incidental or       *
 * consequential damages in connection with, or arising out of, the       *
 * furnishing, performance, or use of these programs.                     *
 *************************************************************************/