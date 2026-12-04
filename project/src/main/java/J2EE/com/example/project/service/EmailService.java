package J2EE.com.example.project.service;

public interface EmailService {

    void sendPasswordResetEmail(
            String toEmail,
            String recipientName,
            String resetLink,
            String otpCode,
            long expirationMinutes);
}
