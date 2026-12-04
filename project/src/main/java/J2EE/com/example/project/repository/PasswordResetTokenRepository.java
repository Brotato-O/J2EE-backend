package J2EE.com.example.project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import J2EE.com.example.project.entity.PasswordResetToken;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenAndUsedFalse(String token);

    Optional<PasswordResetToken> findFirstByKhachHang_EmailAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(
            String email,
            String otpCode);

    List<PasswordResetToken> findByKhachHang_IdAndUsedFalse(Integer khId);
}
