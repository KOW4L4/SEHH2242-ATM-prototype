// CashDispenser.java
// Represents the cash dispenser of the ATM

public class CashDispenser 
{
   // the default initial count of each type of dollar notes
   private final static int INITIAL_COUNT = 500;
   private int count100; // number of $100 dollar notes remaining
   private int count500; // number of $500 dollar notes remaining
   private int count1000; // number of $1000 dollar notes remaining
   
   // no-argument CashDispenser constructor initializes counts to default
   public CashDispenser()
   {
      count100 = INITIAL_COUNT; // set count for $100 dollar notes
      count500 = INITIAL_COUNT; // set count for $500 dollar notes
      count1000 = INITIAL_COUNT; // set count for $1000 dollar notes
   } // end CashDispenser constructor

   // simulates dispensing of specified amount of cash
   public void dispenseCash(int amount)
   {
      // Logic to dispense the correct dollar notes based on amount
      if (amount % 1000 == 0) {
         int billsRequired = amount / 1000;
         count1000 -= billsRequired;
      } else if (amount % 500 == 0) {
         int billsRequired = amount / 500;
         count500 -= billsRequired;
      } else if (amount % 100 == 0) {
         int billsRequired = amount / 100;
         count100 -= billsRequired;
      }
   } // end method dispenseCash

   // indicates whether cash dispenser can dispense desired amount
   public boolean isSufficientCashAvailable(int amount)
   {
      // Logic to check if sufficient dollar notes are available for the requested amount
      if (amount % 1000 == 0) 
      {
         int billsRequired = amount / 1000;
         return (count1000 >= billsRequired);
      } 
      else if (amount % 500 == 0) 
      {
         int billsRequired = amount / 500;
         return (count500 >= billsRequired);
      } 
      else if (amount % 100 == 0) 
      {
         int billsRequired = amount / 100;
         return (count100 >= billsRequired);
      }

      return false; // not a valid denomination will return false

   } // end method isSufficientCashAvailable
} // end class CashDispenser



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