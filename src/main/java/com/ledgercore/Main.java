package com.ledgercore;

import com.ledgercore.dao.AccountDao;
import com.ledgercore.dao.TransactionDao;
import com.ledgercore.model.Account;
import com.ledgercore.service.TransferService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AccountDao accountDao = new AccountDao();
        TransactionDao transactionDao = new TransactionDao();
        TransferService transferService = new TransferService(accountDao, transactionDao);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("   Welcome to LedgerCore Banking Engine  ");
        System.out.println("=========================================");

        while (true) {
            System.out.println("\nChoose an option:");
            System.out.println("1. View All Accounts");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. View Transaction History");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        List<Account> accounts = accountDao.findAll();
                        System.out.println("\n--- Accounts ---");
                        accounts.forEach(System.out::println);
                    }
                    case "2" -> {
                        System.out.print("Enter Account ID: ");
                        long accId = Long.parseLong(scanner.nextLine().trim());
                        System.out.print("Enter Deposit Amount: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

                        transferService.deposit(accId, amount);
                    }
                    case "3" -> {
                        System.out.print("Enter Account ID: ");
                        long accId = Long.parseLong(scanner.nextLine().trim());
                        System.out.print("Enter Withdrawal Amount: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

                        transferService.withdraw(accId, amount);
                    }
                    case "4" -> {
                        System.out.print("Enter Sender Account ID: ");
                        long fromId = Long.parseLong(scanner.nextLine().trim());
                        System.out.print("Enter Receiver Account ID: ");
                        long toId = Long.parseLong(scanner.nextLine().trim());
                        System.out.print("Enter Transfer Amount: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

                        transferService.transfer(fromId, toId, amount);
                    }
                    case "5" -> {
                        System.out.print("Enter Account ID: ");
                        long accId = Long.parseLong(scanner.nextLine().trim());
                        List<String> history = transactionDao.findByAccountId(accId);

                        System.out.println("\n--- Transaction History (Account " + accId + ") ---");
                        if (history.isEmpty()) {
                            System.out.println("No transactions found.");
                        } else {
                            history.forEach(System.out::println);
                        }
                    }
                    case "0" -> {
                        System.out.println("Exiting LedgerCore. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please enter 0 to 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Input error: Please enter valid numeric values.");
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }
}