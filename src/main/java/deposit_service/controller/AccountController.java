package deposit_service.controller;

import deposit_service.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final Map<String, BigDecimal> accounts = new ConcurrentHashMap<>();

    // 1. Create Account -> 201 Created / 400 Bad Request
    @PostMapping
    public ResponseEntity<ApiResponse> createAccount(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal initialBalance) {
        if (accounts.containsKey(accountNumber)) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("ERROR", "Account already exists", accountNumber, null));
        }
        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("ERROR", "Initial balance cannot be negative", accountNumber, null));
        }
        accounts.put(accountNumber, initialBalance);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("SUCCESS", "Account created", accountNumber, initialBalance));
    }

    // 2. Get Balance -> 200 OK / 404 Not Found
    @GetMapping("/{accountNumber}")
    public ResponseEntity<ApiResponse> getBalance(@PathVariable String accountNumber) {
        BigDecimal balance = accounts.get(accountNumber);
        if (balance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("ERROR", "Account not found", accountNumber, null));
        }
        return ResponseEntity.ok(new ApiResponse("SUCCESS", "Balance retrieved", accountNumber, balance));
    }

    // 3. Deposit -> 200 OK / 400 Bad Request / 404 Not Found
    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<ApiResponse> deposit(
            @PathVariable String accountNumber,
            @RequestParam BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("ERROR", "Deposit amount must be greater than zero", accountNumber, null));
        }
        BigDecimal currentBalance = accounts.get(accountNumber);
        if (currentBalance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("ERROR", "Account not found", accountNumber, null));
        }
        BigDecimal newBalance = currentBalance.add(amount);
        accounts.put(accountNumber, newBalance);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", "Deposit successful", accountNumber, newBalance));
    }

    // 4. Withdraw -> 200 OK / 400 Bad Request / 404 Not Found
    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<ApiResponse> withdraw(
            @PathVariable String accountNumber,
            @RequestParam BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("ERROR", "Withdrawal amount must be greater than zero", accountNumber, null));
        }
        BigDecimal currentBalance = accounts.get(accountNumber);
        if (currentBalance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("ERROR", "Account not found", accountNumber, null));
        }
        if (currentBalance.compareTo(amount) < 0) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("ERROR", "Insufficient funds", accountNumber, currentBalance));
        }
        BigDecimal newBalance = currentBalance.subtract(amount);
        accounts.put(accountNumber, newBalance);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", "Withdrawal successful", accountNumber, newBalance));
    }

    // 5. Transfer -> 200 OK / 400 Bad Request / 404 Not Found
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse> transfer(
            @RequestParam String fromAccount,
            @RequestParam String toAccount,
            @RequestParam BigDecimal amount) {
        if (fromAccount.equals(toAccount)) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("ERROR", "Source and destination accounts must be different", fromAccount, null));
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("ERROR", "Transfer amount must be greater than zero", fromAccount, null));
        }
        BigDecimal sourceBalance = accounts.get(fromAccount);
        if (sourceBalance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("ERROR", "Source account not found", fromAccount, null));
        }
        BigDecimal destinationBalance = accounts.get(toAccount);
        if (destinationBalance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("ERROR", "Destination account not found", toAccount, null));
        }
        if (sourceBalance.compareTo(amount) < 0) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("ERROR", "Insufficient funds", fromAccount, sourceBalance));
        }

        accounts.put(fromAccount, sourceBalance.subtract(amount));
        accounts.put(toAccount, destinationBalance.add(amount));

        return ResponseEntity.ok(new ApiResponse("SUCCESS", "Transferred " + amount + " to " + toAccount, fromAccount, accounts.get(fromAccount)));
    }
}