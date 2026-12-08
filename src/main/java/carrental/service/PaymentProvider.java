package carrental.service;

import carrental.enums.PaymentStatus;
import java.math.BigDecimal;

public class PaymentProvider {

    public PaymentStatus processPayment(
            BigDecimal amount, boolean successful) {

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive");
        }

        if (successful) {
            return PaymentStatus.SUCCESSFUL;
        }

        return PaymentStatus.FAILED;
    }
}