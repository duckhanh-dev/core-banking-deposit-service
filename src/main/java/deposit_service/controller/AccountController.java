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
}