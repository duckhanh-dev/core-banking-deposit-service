package deposit_service.controller;

import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    // Temporary in-memory storage for accounts
    private final Map<String, BigDecimal> accounts = new HashMap<>();

    // 1. Open a new deposit account
    @PostMapping
    public String createAccount(@RequestParam String accountNumber, @RequestParam BigDecimal initialBalance) {
        if (accounts.containsKey(accountNumber)) {
            return "Error: Account " + accountNumber + " already exists!";
        }
        accounts.put(accountNumber, initialBalance);
        return "Success: Created account " + accountNumber + " with initial balance " + initialBalance;
    }

    // 2. Inquiry account balance
    @GetMapping("/{accountNumber}")
    public String getBalance(@PathVariable String accountNumber) {
        BigDecimal balance = accounts.get(accountNumber);
        if (balance == null) {
            return "Error: Account " + accountNumber + " not found.";
        }
        return "Balance for account " + accountNumber + ": " + balance;
    }

    // 3. Deposit funds into an existing account
    @PostMapping("/{accountNumber}/deposit")
    public String deposit(@PathVariable String accountNumber, @RequestParam BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "Error: Deposit amount must be greater than zero.";
        }
        BigDecimal currentBalance = accounts.get(accountNumber);
        if (currentBalance == null) {
            return "Error: Account " + accountNumber + " not found.";
        }
        BigDecimal newBalance = currentBalance.add(amount);
        accounts.put(accountNumber, newBalance);
        return "Success: Deposited " + amount + " to account " + accountNumber + ". New balance: " + newBalance;
    }

    // 4. Withdraw funds from an existing account
    @PostMapping("/{accountNumber}/withdraw")
    public String withdraw(@PathVariable String accountNumber, @RequestParam BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "Error: Withdraw amount must be greater than zero.";
        }
        BigDecimal currentBalance = accounts.get(accountNumber);
        if (currentBalance == null) {
            return "Error: Account " + accountNumber + " not found";
        }
        BigDecimal newBalance = currentBalance.subtract(amount);
        accounts.put(accountNumber, newBalance);
        return "Success: Withdrew " + amount + " from account " + accountNumber + ". New balance: " + newBalance;
    }

    // 5. Transfer funds between two accounts
    @PostMapping("/transfer")
    public String transfer(
            @RequestParam String fromAccount,
            @RequestParam String toAccount,
            @RequestParam BigDecimal amount) {
        if (fromAccount.equals(toAccount)) {
            return "Error: Source and destination accounts must be different.";
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "Error: Transfer amount must be greater than zero.";
        }
        BigDecimal sourceBalance = accounts.get(fromAccount);
        if (sourceBalance == null) {
            return "Error: Source account " + fromAccount + " not found.";
        }
        BigDecimal destinationBalance = accounts.get(toAccount);
        if (destinationBalance == null) {
            return "Error: Destination account " + toAccount + " not found.";
        }
        if (sourceBalance.compareTo(amount) < 0) {
            return "Error: Insufficient funds in account " + fromAccount + ". Current balance: " + sourceBalance;
        }

        // Debit source and credit destination
        accounts.put(fromAccount, sourceBalance.subtract(amount));
        accounts.put(toAccount, destinationBalance.add(amount));

        return "Success: Transferred " + amount + " from " + fromAccount + " to " + toAccount + ".";
    }

}