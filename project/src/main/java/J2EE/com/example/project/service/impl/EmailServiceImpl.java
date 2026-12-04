package J2EE.com.example.project.service.impl;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import J2EE.com.example.project.exception.AppException;
import J2EE.com.example.project.exception.ErrorCode;
import J2EE.com.example.project.service.EmailService;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.mail.from:no-reply@j2ee.local}")
    private String fromAddress;

    @Override
    public void sendPasswordResetEmail(
            String toEmail,
            String recipientName,
            String resetLink,
            String otpCode,
            long expirationMinutes) {

        if (mailUsername == null || mailUsername.isBlank()
                || mailPassword == null || mailPassword.isBlank()) {
            log.warn("SMTP credentials (MAIL_USERNAME / MAIL_PASSWORD) chưa được cấu hình. OTP={}, ResetLink={}",
                    otpCode, resetLink);
            throw new AppException(ErrorCode.MAIL_NOT_CONFIGURED);
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String sender = (fromAddress != null && !fromAddress.isBlank())
                    ? fromAddress
                    : mailUsername;

            helper.setFrom(sender);
            helper.setTo(toEmail);
            helper.setSubject("[J2EE Store] Đặt lại mật khẩu tài khoản của bạn");
            helper.setText(buildHtmlContent(recipientName, resetLink, otpCode, expirationMinutes), true);

            mailSender.send(message);
            log.info("Đã gửi email đặt lại mật khẩu thành công tới {}", toEmail);
        } catch (Exception ex) {
            log.error("Lỗi khi gửi email đặt lại mật khẩu tới {}: {}", toEmail, ex.getMessage(), ex);
            throw new AppException(ErrorCode.EMAIL_SEND_FAILED, ex);
        }
    }

    private String buildHtmlContent(
            String recipientName,
            String resetLink,
            String otpCode,
            long expirationMinutes) {

        String safeName = escapeHtml(recipientName != null && !recipientName.isBlank() ? recipientName : "Quý khách");
        String safeLink = escapeHtml(resetLink);
        String safeOtp = escapeHtml(otpCode);

        return """
                <div style="font-family: Arial, sans-serif; max-width: 560px; margin: 0 auto; padding: 24px; border: 1px solid #e5e7eb; border-radius: 10px; color: #1f2937;">
                    <h2 style="color: #2563eb; margin-top: 0;">Yêu cầu đặt lại mật khẩu</h2>
                    <p>Xin chào <strong>%s</strong>,</p>
                    <p>Chúng tôi nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn tại <strong>J2EE Store</strong>.</p>
                    <p>Bạn có thể sử dụng <strong>Mã xác nhận OTP</strong> dưới đây để đặt lại mật khẩu trên website:</p>
                    <div style="background: #f3f4f6; border-radius: 8px; padding: 16px; text-align: center; margin: 20px 0;">
                        <span style="font-size: 28px; font-weight: 700; letter-spacing: 6px; color: #111827;">%s</span>
                    </div>
                    <p>Hoặc nhấn trực tiếp vào nút bên dưới để mở trang đặt lại mật khẩu:</p>
                    <div style="text-align: center; margin: 24px 0;">
                        <a href="%s" style="background: #2563eb; color: #ffffff; text-decoration: none; padding: 12px 24px; border-radius: 6px; font-weight: 700; display: inline-block;">
                            Đặt lại mật khẩu
                        </a>
                    </div>
                    <p style="font-size: 13px; color: #6b7280;">
                        Mã OTP và liên kết này có hiệu lực trong vòng <strong>%d phút</strong>. Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email này.
                    </p>
                </div>
                """.formatted(safeName, safeOtp, safeLink, expirationMinutes);
    }

    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
