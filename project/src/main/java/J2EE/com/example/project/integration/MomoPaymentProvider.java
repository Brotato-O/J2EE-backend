package J2EE.com.example.project.integration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Component;

import J2EE.com.example.project.dto.request.PaymentNotificationRequest;
import J2EE.com.example.project.entity.Payment;
import J2EE.com.example.project.enums.PaymentProviderType;

@Component
public class MomoPaymentProvider implements OnlinePaymentProvider {

    @Override
    public PaymentProviderType type() {
        return PaymentProviderType.MOMO;
    }

    @Override
    public PaymentInitiation initiate(Payment payment) {
        return new PaymentInitiation(
                "MOCK-MOMO://" + payment.getTransactionReference(),
                payment.getTransactionReference());
    }

    @Override
    public boolean verifyCallback(PaymentNotificationRequest request) {
        return request != null && request.getTransactionReference() != null
                && !request.getTransactionReference().isBlank();
    }

    @Override
    public PaymentNotificationRequest normalizeCallback(Map<String, ?> payload) {
        PaymentNotificationRequest request = new PaymentNotificationRequest();
        String ref = value(payload, "orderId");
        String transId = value(payload, "transId");
        request.setNotificationId(transId.isBlank() ? "MOMO-" + ref : transId);
        request.setTransactionId(transId.isBlank() ? "MOMO-" + ref : transId);
        request.setTransactionReference(ref);
        String amountStr = value(payload, "amount");
        request.setAmount(amountStr.isBlank() ? BigDecimal.ZERO : new BigDecimal(amountStr));
        request.setReceivingAccount("MOMO");
        request.setTransactionTime(Instant.now());
        request.setProviderStatus(value(payload, "resultCode"));
        return request;
    }

    @Override
    public boolean verifyProviderCallback(Map<String, ?> payload) {
        return payload != null && !value(payload, "orderId").isBlank();
    }

    @Override
    public boolean isSuccessfulCallback(Map<String, ?> payload) {
        String code = value(payload, "resultCode");
        return code.isBlank() || "0".equals(code);
    }

    private String value(Map<String, ?> payload, String key) {
        if (payload == null) {
            return "";
        }
        Object val = payload.get(key);
        return val == null ? "" : String.valueOf(val);
    }
}
