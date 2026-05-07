import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;

public class ATM extends JFrame {
    private final BankDatabase bankDatabase;
    private final CashDispenser cashDispenser;
    private int accountNumber;
    private int pinAttempts;
    private boolean isCashWithdrawn;
    private JTextField customAmountField;
    private boolean Login = false;
    private GUIUtils guiUtils;

    public ATM() {
        // Initialize BankDatabase and CashDispenser
        bankDatabase = new BankDatabase();
        cashDispenser = new CashDispenser();
        guiUtils = new GUIUtils();
        pinAttempts = 0;
        isCashWithdrawn = false;

        // Set up the frame
        setTitle("ATM System - Account Login");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(Color.BLUE);
        setLayout(null);
        setLocationRelativeTo(null); //set frame to the center of the screen
        GreetingScreen();// Create account number input panel
    }

    public void GreetingScreen() {
        JLabel welcomLabel = new JLabel("Welcome to use this ATM");
        JLabel Insertcard = new JLabel("Please insert your card or Click anywhere to login");

        Insertcard.setBounds(290,300,700,100);
        Insertcard.setFont(new Font(null,Font.PLAIN,20));
        Insertcard.setForeground(Color.yellow);
        add(Insertcard);

        welcomLabel.setBounds(230,250,700,100);
        welcomLabel.setFont(new Font(null,Font.PLAIN,48));
        welcomLabel.setForeground(Color.white);
        add(welcomLabel);

        ClickToLogin();
    }

    private void  ClickToLogin() {
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if(!Login) {
                    guiUtils.resetPanel(getContentPane()); // Use resetPanel to clear the content pane         
                    createAccountNumberPanel();// Proceed to the account number page
                }
            }
        });
    }

    private void createAccountNumberPanel() {
        Login = true;
        JLabel accountNumberLabel = guiUtils.createLabel("Enter Account Number:", 300, 200, 300, 30, new Font("Dialog", Font.PLAIN, 24), Color.WHITE);
        add(accountNumberLabel);

        JTextField accountNumberField = new JTextField();
        accountNumberField.setBounds(300, 250, 400, 40);
        add(accountNumberField);

        JButton LoginExitButton = guiUtils.createButton("Exit", 780, 524, 220, 100, new Color(220,20,60), Color.white);
        add(LoginExitButton);

         //Exit the ATMSystem
         LoginExitButton.addActionListener(new ActionListener() {
            public void actionPerformed (ActionEvent e){
                Login = false;
                isCashWithdrawn = false; 
                guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                GreetingScreen();// Proceed to the Greeting page
                }
                });

        JButton nextButton = guiUtils.createButton("Next", 400, 350, 200, 50,getBackground(), getForeground());
        add(nextButton);

        // Action listener for the Next button
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    accountNumber = Integer.parseInt(accountNumberField.getText());
                    // Authenticate account number in the database
                    if (bankDatabase.getAccount(accountNumber) != null) {
                        showAccountVerifiedScreen();
                    } else {
                        JOptionPane.showMessageDialog(ATM.this, "Invalid Account Number.", "Error", JOptionPane.ERROR_MESSAGE);
                        accountNumberField.setText("");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(ATM.this, "Please enter a valid account number.", "Error", JOptionPane.ERROR_MESSAGE);
                    accountNumberField.setText("");
                }
            }
        });
    }

    private void showAccountVerifiedScreen() {
        setTitle("ATM System - Account Verified");
        getContentPane().removeAll();

        JLabel verifiedLabel = guiUtils.createLabelCenter("Account Number Verified", 300, 300, 400, 50, new Font("Dialog", Font.BOLD, 24), Color.YELLOW);
        add(verifiedLabel);

        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                createPinPanel(); // Proceed to PIN input panel
            }
        });
        timer.setRepeats(false);
        timer.start();
        revalidate();
        repaint();
    }

    private void createPinPanel() {
        JLabel pinLabel = guiUtils.createLabel("Enter PIN:", 300, 200, 300, 30, new Font("Dialog", Font.PLAIN, 24), Color.WHITE);
        add(pinLabel);

        JPasswordField pinField = new JPasswordField();
        pinField.setBounds(300, 250, 400, 40);
        pinField.setEchoChar('*'); // Mask the PIN input
        add(pinField);

        JCheckBox showPinCheckBox = new JCheckBox("Show PIN");
        showPinCheckBox.setBounds(300, 300, 200, 30);
        showPinCheckBox.setForeground(Color.WHITE);
        showPinCheckBox.setOpaque(false);
        add(showPinCheckBox);

        showPinCheckBox.addActionListener(e -> {
            if (showPinCheckBox.isSelected()) {
                pinField.setEchoChar((char) 0); // Show PIN
            } else {
                pinField.setEchoChar('*'); // Mask PIN
            }
        });

        JButton PINExitButton = guiUtils.createButton("Exit", 780,524,220,100,new Color(220,20,60), Color.white);
        add(PINExitButton);

         //Exit the ATMSystem
         PINExitButton.addActionListener(new ActionListener() {
            public void actionPerformed (ActionEvent e){
                Login = false;
                isCashWithdrawn = false;
                guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                GreetingScreen(); // Proceed to the Greeting page
                }
                });

        JButton loginButton = guiUtils.createButton("Login", 400, 350, 200, 50,getBackground(), getForeground());
        add(loginButton);


        // Action listener for the Login button
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int pin = Integer.parseInt(new String(pinField.getPassword()));

                    // Authenticate the PIN
                    if (bankDatabase.authenticateUser(accountNumber, pin)) {
                        showLoginSuccessfulScreen();
                    } else {
                        pinAttempts++;
                        if (pinAttempts < 3) {
                            JOptionPane.showMessageDialog(ATM.this, "Incorrect PIN. Please try again. Attempts left: " + (3 - pinAttempts), "Error", JOptionPane.ERROR_MESSAGE);
                            pinField.setText("");
                        } else {
                            JOptionPane.showMessageDialog(ATM.this, "You have entered an incorrect PIN three times. Restarting...", "Account Locked", JOptionPane.ERROR_MESSAGE);
                            restartLogin(); // Restart the login process
                        }
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(ATM.this, "Please enter a valid PIN.", "Error", JOptionPane.ERROR_MESSAGE);
                    pinField.setText("");
                }
            }
        });
    }

    private void showLoginSuccessfulScreen() {
        setTitle("ATM System - Login Successful");
        // Use resetPanel to clear the content pane
        guiUtils.resetPanel(getContentPane());

        JLabel loginLabel = guiUtils.createLabelCenter("Login Successful", 300, 300, 400, 50, new Font("Dialog", Font.PLAIN, 24), Color.YELLOW);
        add(loginLabel);


        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                MainMenu(); // Proceed to main menu       
            }
        });
        timer.setRepeats(false);
        timer.start();
        revalidate();
        repaint();
    }

    private void restartLogin() {
        guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
        pinAttempts = 0;
        isCashWithdrawn = false;
        Login = false;
        GreetingScreen(); // Proceed to greeting screen     

    }

    public void MainMenu() {
        //Set the Title
        setTitle("ATMSystem_Main Menu");

        //Create Main Menu Message
        JLabel Topic = guiUtils.createLabelCenter("Main Menu", 385, 0, 220, 100, new Font("Dialog", Font.PLAIN, 32), Color.WHITE);
        add(Topic);

        //Create Account Number Message
        JLabel AccountNumber = guiUtils.createLabelCenter("Account Number: " + accountNumber, 390, 150, 220, 100, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
        add(AccountNumber);

        //Create Account Type Message
        JLabel AccountType = guiUtils.createLabelCenter("Account Type: " + bankDatabase.getAccount(accountNumber).getAccountType()+ " Account", 350, 180, 300, 100, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
        add(AccountType);

        //Create the Button
        JButton View_Balance_Button = guiUtils.createButton("View balance",10,344,220,100, getBackground(), getForeground());
        JButton Withdraw_Cash_Button = guiUtils.createButton("Withdraw cash", 10,524,220,100, getBackground(), getForeground());
        JButton Transfer_Fund_Button = guiUtils.createButton("Transfer fund", 780,344,220,100, getBackground(), getForeground());
        JButton Exit_Button = guiUtils.createButton("Exit",780,524,220,100, new Color(220,20,60), Color.white);

        //Go to View Balance
        View_Balance_Button.addActionListener(new ActionListener() {
            public void actionPerformed (ActionEvent e){
                guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                ViewBalanceDialog(); // proceed to View balances pane   
            }
        });

        //Exit the ATMSystem
        Exit_Button.addActionListener(new ActionListener() {
            public void actionPerformed (ActionEvent e){
                getContentPane().removeAll();
                if (isCashWithdrawn) {
                    showCashAndCardRestartingScreen();
                } else {
                    showCardOnlyRestartingScreen();
                }
                Timer timer = new Timer(3000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent evt) {
                        guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                        Login = false;
                        isCashWithdrawn = false;
                        GreetingScreen();// proceed to next transfer amount input screen
                    }
                });
                timer.setRepeats(false);
                timer.start();
                revalidate();
                repaint();
            }
        });

        //Go to Transfer Fund
        Transfer_Fund_Button.addActionListener(new ActionListener() {
            public void actionPerformed (ActionEvent e){
                // Use resetPanel to clear the content pane
                guiUtils.resetPanel(getContentPane());
        
                // Proceed to the WithdrawCashDialog
                createTransferAccountNumberPanel();
            }
        });
        //Go to Withdraw Cash
        Withdraw_Cash_Button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Use resetPanel to clear the content pane
                guiUtils.resetPanel(getContentPane());
        
                // Proceed to the WithdrawCashDialog
                WithdrawCashDialog();
            }
        });

        //Add the Button
        add(View_Balance_Button);
        add(Withdraw_Cash_Button);
        add(Transfer_Fund_Button);
        add(Exit_Button);
    }

    //Create View Balance Dialog
        public void ViewBalanceDialog() {
            //Set the Title
            setTitle("ATMSystem_View Balance");

            //Create Account Number Message
            JLabel AccountNumber = guiUtils.createLabelCenter("Account Number: " + accountNumber, 380, 150, 220, 100, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
            add(AccountNumber);
            
            //Create Available Balance Message
            JLabel Available_Balance = guiUtils.createLabelCenter("Available Balance: " + bankDatabase.getAvailableBalance(accountNumber), 360, 200, 270, 100, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
            add(Available_Balance);

            //Create Total Balance Message
            JLabel Total_Balance = guiUtils.createLabelCenter("Total Balance: "+ bankDatabase.getTotalBalance(accountNumber), 360, 230, 270, 100, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
            add(Total_Balance);

            //Create the Buttons
            JButton Withdraw_Cash_Button = guiUtils.createButton("Withdraw cash", 10,524,220,100, getBackground(), getForeground());
            JButton Transfer_Fund_Button = guiUtils.createButton("Transfer fund", 780,344,220,100, getBackground(), getForeground());
            JButton Exit_Button = guiUtils.createButton("Back to main menu",780,524,220,100, new Color(220,20,60), Color.white);

            //Create the View Balance Message
            JLabel Topic = guiUtils.createLabelCenter("View Balance", 385, 0, 220, 100, new Font("Dialog", Font.PLAIN, 32), Color.WHITE);
            add(Topic);
            
            Exit_Button.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e) {
                    guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                    MainMenu(); // proceed to main menu
                }
            });

            //Go to Transfer Fund
            Transfer_Fund_Button.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e) {
                    guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                    createTransferAccountNumberPanel(); // proceed to transfer fund screen
                }
            });

            //Go to Withdraw Cash
            Withdraw_Cash_Button.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e) {
                    guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                    WithdrawCashDialog(); // proceed to withdraw cash dialog
                }
            });

            //Add the Button in to Dialog
            add(Withdraw_Cash_Button);
            add(Transfer_Fund_Button);
            add(Exit_Button);
        }
    
    //Create Transfer Fund Dialog
    public void createTransferAccountNumberPanel() {
        setTitle("ATMSystem_Transfer Fund");
        getContentPane().removeAll();

        JLabel Topic = guiUtils.createLabelCenter("Transfer Fund", 390, 0, 220, 100, new Font("Dialog", Font.PLAIN, 32), Color.WHITE);
        add(Topic);

        JLabel fromAccountLabel = guiUtils.createLabelCenter("From Account Number: "+ accountNumber, 300, 150, 400, 30, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
        add(fromAccountLabel);

        JLabel destinationAccountLabel = guiUtils.createLabelCenter("Enter To Account Number:", 300, 200, 400, 30, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
        add(destinationAccountLabel);

        JTextField destinationAccountField = new JTextField();
        destinationAccountField.setBounds(300, 250, 400, 40);
        add(destinationAccountField);

        JButton Exit_Button = guiUtils.createButton("Back to main menu", 780,524,220,100,new Color(220,20,60), Color.white);
        add(Exit_Button);

        Exit_Button.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e) {
                guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                MainMenu(); // proceed to main menu
            }
        });
        add(Exit_Button);

        JButton nextButton = guiUtils.createButton("Next", 400, 320, 200, 50,getBackground(), getForeground());
        add(nextButton);

        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int destinationAccountNumber = Integer.parseInt(destinationAccountField.getText());
                    if (bankDatabase.getAccount(destinationAccountNumber) == null) {
                        JOptionPane.showMessageDialog(ATM.this, "Invalid To Account Number.", "Error", JOptionPane.ERROR_MESSAGE);
                        destinationAccountField.setText("");
                    } else if (bankDatabase.getAccount(destinationAccountNumber) == bankDatabase.getAccount(accountNumber)) {
                        JOptionPane.showMessageDialog(ATM.this, "Self-transfer is not allowed. Transfer canceled.", "Error", JOptionPane.ERROR_MESSAGE);
                        destinationAccountField.setText("");
                    } else {
                        guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                        createTransferAmountPanel(destinationAccountNumber);// proceed to next transfer amount input screen
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(ATM.this, "Please enter a valid account number.", "Error", JOptionPane.ERROR_MESSAGE);
                    destinationAccountField.setText("");
                }
            }
        });
    }

    public void createTransferAmountPanel(int destinationAccountNumber) {
        setTitle("ATMSystem_Transfer Fund");
        getContentPane().removeAll();

        JLabel amountLabel = guiUtils.createLabelCenter("Enter Amount to Transfer:", 300, 200, 400, 30, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
        add(amountLabel);

        JTextField amountField = new JTextField();
        amountField.setBounds(300, 250, 400, 40);
        add(amountField);

        JButton transferButton = guiUtils.createButton("Transfer", 400, 320, 200, 50,getBackground(), getForeground());
        add(transferButton);


        transferButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String amountText = amountField.getText();
                    if (!amountText.matches("^\\d+(\\.\\d{1,2})?$")) {
                        throw new NumberFormatException();
                    }
                    double amount = Double.parseDouble(amountText);
                    DecimalFormat df = new DecimalFormat("0.00");
                    amount = Double.parseDouble(df.format(amount));

                    if (amount <= 0) {
                        JOptionPane.showMessageDialog(ATM.this, "Please enter a positive amount.", "Error", JOptionPane.ERROR_MESSAGE);
                        amountField.setText("");
                    } else if (bankDatabase.getAvailableBalance(accountNumber) < amount) {
                        JOptionPane.showMessageDialog(ATM.this, "Insufficient Funds in your account.", "Error", JOptionPane.ERROR_MESSAGE);
                        amountField.setText("");
                    } else {
                        int choice = JOptionPane.showConfirmDialog(ATM.this, "Are you sure you want to transfer HK$" + df.format(amount) + " to account number " + destinationAccountNumber + "?", "Confirm Transfer", JOptionPane.YES_NO_OPTION);
                        if (choice == JOptionPane.YES_OPTION) {
                            bankDatabase.debit(accountNumber, amount);
                            bankDatabase.credit(destinationAccountNumber, amount);
                            JOptionPane.showMessageDialog(ATM.this, "Transfer Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                            MainMenu(); // proceed to main menu
                        }
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(ATM.this, "Please enter a valid amount with no more than two decimal places.", "Error", JOptionPane.ERROR_MESSAGE);
                    amountField.setText("");
                }
            }
        });

        JButton Exit_Button = guiUtils.createButton("Back to main menu", 780,524,220,100,new Color(220,20,60), Color.white);
        add(Exit_Button);

        Exit_Button.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e) {
                guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                MainMenu(); // proceed to main menu
            }
        });
    }

    //Create Withdraw Cash Dialog
        public void WithdrawCashDialog() {
            setTitle("ATMSystem_Withdraw Cash");

            //Create Main Menu Message
            JLabel Topic = guiUtils.createLabelCenter("Withdraw Cash", 390, 0, 220, 100, new Font("Dialog", Font.PLAIN, 32), Color.WHITE);
            add(Topic);

            // Predefined withdrawal options
            JButton button100 = guiUtils.createButton("HK$100", 150, 150, 150, 50, getBackground(), getForeground());
            JButton button200 = guiUtils.createButton("HK$200", 350, 150, 150, 50, getBackground(), getForeground());
            JButton button500 = guiUtils.createButton("HK$500", 550, 150, 150, 50, getBackground(), getForeground());   
            JButton button1000 = guiUtils.createButton("HK$1000",750, 150, 150, 50, getBackground(), getForeground());        
            JButton button1500 = guiUtils.createButton("HK$1500",150, 250, 150, 50, getBackground(), getForeground());
            JButton button2000 = guiUtils.createButton("HK$2000",350, 250, 150, 50, getBackground(), getForeground());
            JButton button3000 = guiUtils.createButton("HK$3000", 550, 250, 150, 50, getBackground(), getForeground());
            JButton button5000 = guiUtils.createButton("HK$5000",750, 250, 150, 50, getBackground(), getForeground());

            add(button100);
            add(button200);
            add(button500);
            add(button1000);   
            add(button1500);
            add(button2000);
            add(button3000);
            add(button5000);

            JLabel AmountLabel = guiUtils.createLabel("Enter custom withdraw amount: ", 300, 350, 400, 30, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
            add(AmountLabel);

            customAmountField = new JTextField();
            customAmountField.setBounds(300, 400, 400, 40);
            add(customAmountField);

            JButton withdrawButton = guiUtils.createButton("Withdraw", 400, 460, 200, 50, getBackground(), getForeground());
            add(withdrawButton);

            JButton confirmButton = guiUtils.createButton("Confirm", 400, 530, 200, 50, getBackground(), getForeground());
            confirmButton.setVisible(false);
            add(confirmButton);

            JLabel statusLabel = guiUtils.createLabel("", 300, 600, 400, 30, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
            add(statusLabel);

            ActionListener predefinedWithdrawListener = new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JButton source = (JButton) e.getSource();
                    int amount = Integer.parseInt(source.getText().replaceAll("[^0-9]", ""));
                    performWithdrawal(amount);
                }
            };

            button100.addActionListener(predefinedWithdrawListener);
            button200.addActionListener(predefinedWithdrawListener);
            button500.addActionListener(predefinedWithdrawListener);
            button1000.addActionListener(predefinedWithdrawListener);
            button2000.addActionListener(predefinedWithdrawListener);
            button1500.addActionListener(predefinedWithdrawListener);
            button3000.addActionListener(predefinedWithdrawListener);
            button5000.addActionListener(predefinedWithdrawListener);

            withdrawButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    try {
                        int amount = Integer.parseInt(customAmountField.getText());
                        performWithdrawal(amount);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(ATM.this, "Please enter a valid amount.", "Error", JOptionPane.ERROR_MESSAGE);
                        customAmountField.setText("");
                    }
                }
            });

            JButton Exit_Button = guiUtils.createButton("Back to main menu", 780,524,220,100,new Color(220,20,60), Color.white);
            add(Exit_Button);
            
            Exit_Button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                    MainMenu(); // proceed to main menu
                }
            });
        }

    private void performWithdrawal(int amount) {
        if (amount <= 0) {
            JOptionPane.showMessageDialog(ATM.this, "Please enter a positive amount.", "Error", JOptionPane.ERROR_MESSAGE);
            customAmountField.setText("");
        } else if (amount % 100 != 0) {
            JOptionPane.showMessageDialog(ATM.this, "Amount must be in multiples of 100.", "Error", JOptionPane.ERROR_MESSAGE);
            customAmountField.setText("");
        } else if (amount > 10000 && bankDatabase.getAccount(accountNumber).getAccountType().equals("Cheque")) {
            JOptionPane.showMessageDialog(ATM.this, "Cannot withdraw more than $10,000 for this account type.", "Error", JOptionPane.ERROR_MESSAGE);
            customAmountField.setText("");
        } else if (cashDispenser.isSufficientCashAvailable(amount)) {
            if (bankDatabase.getAvailableBalance(accountNumber) >= amount) {
                int choice = JOptionPane.showConfirmDialog(ATM.this, "Are you sure you want to withdraw HK$" + amount + "?", "Confirm Withdrawal", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    bankDatabase.debit(accountNumber, amount);
                    cashDispenser.dispenseCash(amount);
                    isCashWithdrawn = true;
                    guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                    ShowUpdatedBalance(amount); // proceed to main menu
                } else {
                    JOptionPane.showMessageDialog(ATM.this, "Withdrawal cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                    customAmountField.setText("");
                }
            } else {
                JOptionPane.showMessageDialog(ATM.this, "Insufficient Funds in your account.", "Error", JOptionPane.ERROR_MESSAGE);
                customAmountField.setText("");
            }
        } else {
            JOptionPane.showMessageDialog(ATM.this, "Insufficient cash available in the ATM.", "Error", JOptionPane.ERROR_MESSAGE);
            customAmountField.setText("");
        }
    }

    private void ShowUpdatedBalance(int withdrawnAmount) {
        setTitle("ATMSystem - Withdrawal Successful");

        JLabel successLabel = guiUtils.createLabelCenter("Withdrawal Successful: HK$" + withdrawnAmount, 300, 100, 400, 50, new Font("Dialog", Font.PLAIN, 24), Color.WHITE);
        add(successLabel);

        JLabel availableBalanceLabel = guiUtils.createLabelCenter("Available Balance: HK$" + bankDatabase.getAvailableBalance(accountNumber), 300, 180, 400, 30, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
        add(availableBalanceLabel);

        JLabel totalBalanceLabel = guiUtils.createLabelCenter("Total Balance: HK$" + bankDatabase.getTotalBalance(accountNumber), 300, 220, 400, 30, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
        add(totalBalanceLabel);

        JLabel continueLabel = guiUtils.createLabelCenter("Would you like to continue using the ATM?", 300, 300, 400, 30, new Font("Dialog", Font.PLAIN, 20), Color.WHITE);
        add(continueLabel);

        JButton continueButton = guiUtils.createButton("Continue Using ATM", 300, 350, 200, 50,Color.GREEN, Color.BLACK);
        add(continueButton);
        continueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                MainMenu(); // proceed to main menu
            }
        });

        JButton withdrawalExitButton = guiUtils.createButton("Exit", 520, 350, 200, 50,new Color(220,20,60), Color.white);
        add(withdrawalExitButton);

        withdrawalExitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCashAndCardRestartingScreen();
                Timer timer = new Timer(3000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent evt) {
                        guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
                        Login = false;
                        isCashWithdrawn = false;
                        GreetingScreen();// proceed to greeting screen
                        
                    }
                });
                timer.setRepeats(false);
                timer.start();
                revalidate();
                repaint();
            }
        });

    }

    private void showCardOnlyRestartingScreen() {
        guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
        JLabel restartingLabel = guiUtils.createLabelCenter("Please take your card. GoodBye!", 100, 300, 800, 50, new Font("Dialog", Font.PLAIN, 24), Color.WHITE);
        add(restartingLabel);
    }

    private void showCashAndCardRestartingScreen() {
        guiUtils.resetPanel(getContentPane());// Use resetPanel to clear the content pane
        JLabel restartingLabel = guiUtils.createLabelCenter("Please take your card and cash. GoodBye!", 100, 300, 800, 50, new Font("Dialog", Font.PLAIN, 24), Color.WHITE);
        add(restartingLabel);
    }
}
