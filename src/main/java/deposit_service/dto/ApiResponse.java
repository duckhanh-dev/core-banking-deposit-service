package deposit_service.dto;

import java.math.BigDecimal;

public record ApiResponse(
        String status,
        String message,
        String accountNumber,
        BigDecimal balance
) {}
