package app;

import domain.Account;
import service.BankService;
import service.impl.BankServiceImpl;

import java.util.Scanner;

public class main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankServiceImpl();
        boolean running = true;
        System.out.println("welcome to console bank");
        while (running) {
            System.out.println("""
                          1) Open Account
                          2) Deposit
                          3) Withdraw
                          4) Transfer 
                          5) Account Statement
                          6) List Accounts
                          7) Search Accounts by Customer Name
                          0) Exit 
                    """);
            System.out.println("CHOOSE:");
            String choice = scanner.nextLine().trim();
            System.out.println("CHOOSE:" + choice);

         switch (choice){
             case "1"-> openAccount(scanner,bankService);
             case "2"-> deposit(scanner,bankService);
             case "3"-> withdraw(scanner,bankService);
             case "4"-> transfer(scanner,bankService);
             case "5"-> statement(scanner,bankService);
             case "6"-> listAccount(scanner,bankService);
             case "7"-> SearchAccounts(scanner,bankService);
             case "0" ->running=false;


         }




        }

    }
    private  static void openAccount(Scanner scanner,BankService  bankService){
        System.out.println("customer name: ");
        String name = scanner.nextLine().trim();
        System.out.println("customer email: ");
        String email = scanner.nextLine().trim();
        System.out.println("Account Type ( SAVINGS / CURRENT ): ");
        String type = scanner.nextLine().trim();
        System.out.println("Initial Deposit(Optional blank for 0): ");
          String amountstr = scanner.nextLine().trim();
        if (amountstr.isBlank()) amountstr ="0";
          Double initial = Double.valueOf(amountstr);
          String  accountNumber = bankService.openAccount(name,email,type);
          if(initial > 0)
              bankService.deposit(accountNumber,initial,"initial deposit");
        System.out.println("Account opened: " +  accountNumber);


    }
    private static void deposit(Scanner scanner,BankService bankService){
        System.out.println("Account Number: ");
      String accountNumber = scanner.nextLine().trim();
        System.out.println("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.deposit(accountNumber,amount,"Deposit");
        System.out.println("Deposit");
    }
    private static  void withdraw(Scanner scanner,BankService bankService){
        System.out.println("Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.withdraw(accountNumber,amount,"withdrawl");
        System.out.println("withdrawn");


    }
    private static void  transfer(Scanner scanner,BankService bankService){
        System.out.println(" From Account : ");
        String from = scanner.nextLine().trim();
        System.out.println("To Account: ");
        String to = scanner.nextLine().trim();
        System.out.println("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.transfer(from, to,amount,"Transfer");

    }
    private static void statement(Scanner scanner,BankService bankService){
        System.out.println(" Account Number : ");
        String account = scanner.nextLine().trim();
             bankService.getStatements(account).forEach(t ->{
                 System.out.println(t.getTimestamp() + " | " + t.getType() + " | " + t.getAmount() + " | " + t.getNote());
             });
    }
    private static void listAccount (Scanner scanner,BankService bankService){

        bankService.listAccounts().forEach(a->{
            System.out.println(a.getAccountNumber()+ " | " + a.getAccountType()+ " | " + a.getBalance());
        });

    }
    private static void SearchAccounts(Scanner scanner, BankService bankservice ){
        System.out.println("customer name contains:");
        String q= scanner.nextLine().trim();


    }
}