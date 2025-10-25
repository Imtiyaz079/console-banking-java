package service.impl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import exceptions.InsufficientFundException;
import exceptions.validationException;
import repository.AccountRepository;
import repository.CustomerRepository;
import service.BankService;
import util.validation;

import javax.security.auth.login.AccountNotFoundException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {
    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    private final validation<String> validateName = name -> {
        if (name == null || name.isBlank()) throw new validationException("name is required");
    };
    private final validation<String> validateEmail = email -> {
        if (email == null || !email.contains("@")) throw new validationException("email is required");
    };
//    private final validation<String> validateType = email -> {
//        if (Type == null || !Type.("SAVINGS")||Type.contains("CURRENT")) throw new validationException("type savings/current");
//};
//        @Override
        public List<Account> searchAccountsByCustomerName (String q){
            String query = (q == null) ? "" : q.toLowerCase();
            return customerRepository.findAll().stream()
                    .filter(c -> c.getName().toLowerCase().contains(query))
                    .flatMap(c -> accountRepository.findByCustomerId(c.getId()).stream())
                    .sorted(Comparator.comparing(Account::getAccountNumber))
                    .collect(Collectors.toList());
            //return result;
        }

        public String openAccount (String name, String email, String accountType){
            validateName.validates(name);
            validateEmail.validates(email);
//

            String customerId = UUID.randomUUID().toString();

            //create customer

            Customer c = new Customer(email, customerId, name);
            customerRepository.save(c);

            //change this --> 10+1=acc11
            // String accountNumber = UUID.randomUUID().toString();
            String accountNumber = getAcconutNumber();
            Account account = new Account(accountNumber, accountType, (double) 0, customerId);
            accountRepository.save(account);


            return accountNumber;
        }

        @Override
        public List<Account> listAccounts () {
            return accountRepository.findAll().stream()
                    .sorted(Comparator.comparing(Account::getAccountNumber))
                    .collect(Collectors.toList());
        }

        @Override
        public void deposit (String accountNumber, Double amount, String note){
            Account account = accountRepository.findByNumber(accountNumber)
                    .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
            account.setBalance(account.getBalance() + amount);
            Transaction transaction = new Transaction(account.getAccountNumber(),
                    amount, UUID.randomUUID().toString(), note, LocalDateTime.now(), Type.DEPOSIT);
            transactionRepository.add(transaction);
        }

        @Override
        public void withdraw (String accountNumber, Double amount, String note){

            Account account = accountRepository.findByNumber(accountNumber)
                    .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
            if (account.getBalance() < 0)
                throw new InsufficientFundException("insufficient balance");
            account.setBalance(account.getBalance() - amount);
            Transaction transaction = new Transaction(account.getAccountNumber(),
                    amount, UUID.randomUUID().toString(), note, LocalDateTime.now(), Type.WITHDRAW);
            transactionRepository.add(transaction);


        }

        @Override
        public void transfer (String fromAcc, String toAcc, Double amount, String note){
            if (fromAcc.equals(toAcc))
                throw new RuntimeException("can't transfer in your own acc");

            Account from = accountRepository.findByNumber(fromAcc)
                    .orElseThrow(() -> new RuntimeException("Account not found: " + fromAcc));

            Account to = accountRepository.findByNumber(toAcc)
                    .orElseThrow(() -> new RuntimeException("Account not found: " + toAcc));

            if (from.getBalance() < 0)
                throw new RuntimeException("insufficient balance");

            from.setBalance(from.getBalance() - amount);
            to.setBalance(to.getBalance() + amount);


            transactionRepository.add(new Transaction(from.getAccountNumber(),
                    amount, UUID.randomUUID().toString(), note,
                    LocalDateTime.now(), Type.TRANSFER_OUT));


            transactionRepository.add(new Transaction(from.getAccountNumber(),
                    amount, UUID.randomUUID().toString(), note,
                    LocalDateTime.now(), Type.TRANSFER_IN));


        }

        @Override
        public List<Transaction> getStatements (String account){
            return transactionRepository.findByAccount(account).stream()
                    .sorted(Comparator.comparing(Transaction::getTimestamp))
                    .collect(Collectors.toList());
        }

        private String getAcconutNumber () {
            int size = accountRepository.findAll().size() + 1;
            return String.format("AC%06d", size);
        }

        public static class TransactionRepository {
            private final Map<String, List<Transaction>> txByAccount = new HashMap<>();

            public void add(Transaction transaction) {
                List<Transaction> list = txByAccount.computeIfAbsent(transaction.getAccountNumber(),

                        k -> new ArrayList<>());
                list.add(transaction);

            }

            public List<Transaction> findByAccount(String account) {
                return new ArrayList<>(txByAccount.getOrDefault(account, Collections.emptyList()));
            }
        }
    }


