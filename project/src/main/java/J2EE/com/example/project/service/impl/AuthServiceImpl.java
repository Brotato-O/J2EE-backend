package J2EE.com.example.project.service.impl;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import J2EE.com.example.project.configuration.JwtService;
import J2EE.com.example.project.dto.request.auth.ForgotPasswordRequest;
import J2EE.com.example.project.dto.request.auth.GoogleLoginRequest;
import J2EE.com.example.project.dto.request.auth.LoginRequest;
import J2EE.com.example.project.dto.request.auth.RegisterRequest;
import J2EE.com.example.project.dto.request.auth.ResetPasswordRequest;
import J2EE.com.example.project.dto.response.auth.LoginResponse;
import J2EE.com.example.project.entity.KhachHang;
import J2EE.com.example.project.entity.PasswordResetToken;
import J2EE.com.example.project.entity.VaiTro;
import J2EE.com.example.project.exception.AppException;
import J2EE.com.example.project.exception.ErrorCode;
import J2EE.com.example.project.integration.GoogleTokenVerifier;
import J2EE.com.example.project.integration.GoogleUserInfo;
import J2EE.com.example.project.repository.KhachHangRepository;
import J2EE.com.example.project.repository.PasswordResetTokenRepository;
import J2EE.com.example.project.repository.VaiTroRepository;
import J2EE.com.example.project.service.AuthService;
import J2EE.com.example.project.service.EmailService;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final KhachHangRepository khachHangRepository;
    private final VaiTroRepository vaiTroRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final EmailService emailService;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Value("${app.mail.reset-token-expiration:PT15M}")
    private Duration resetTokenExpiration;

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {

        String normalizedEmail = request.getEmail().trim();
        String normalizedName = request.getName().trim();
        String normalizedPhone = request.getPhone() == null ? "" : request.getPhone().trim();
        String normalizedAddress = request.getAddress() == null ? "" : request.getAddress().trim();

        if (khachHangRepository.existsByEmail(normalizedEmail)) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        VaiTro role = vaiTroRepository.findById(2)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

        KhachHang user = KhachHang.builder()
                .name(normalizedName)
                .password(passwordEncoder.encode(request.getPassword()))
                .email(normalizedEmail)
                .phone(normalizedPhone)
                .address(normalizedAddress)
                .status(0)
                .authProvider("LOCAL")
                .vaiTro(role)
                .build();

        KhachHang savedUser = khachHangRepository.save(user);
        return buildLoginResponse(savedUser);
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()));
        } catch (Exception e) {
            log.warn("Đăng nhập thất bại cho email {}: {}", request.getEmail(), e.getMessage());
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        KhachHang user = khachHangRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (user.getStatus() != null && user.getStatus() != 0) {
            throw new AppException(ErrorCode.ACCOUNT_DISABLED);
        }

        return buildLoginResponse(user);
    }

    @Override
    @Transactional
    public LoginResponse loginWithGoogle(GoogleLoginRequest request) {
        GoogleUserInfo googleUser = googleTokenVerifier.verify(
                request.getCredential(),
                request.getAccessToken());

        return authenticateGoogleUser(
                googleUser.email(),
                googleUser.name(),
                googleUser.sub());
    }

    @Override
    @Transactional
    public LoginResponse authenticateGoogleUser(String email, String name, String googleId) {
        String normalizedEmail = email.trim();

        KhachHang user = khachHangRepository.findByEmail(normalizedEmail).orElse(null);

        if (user != null) {
            if (user.getStatus() != null && user.getStatus() != 0) {
                throw new AppException(ErrorCode.ACCOUNT_DISABLED);
            }
            if (googleId != null && !googleId.isBlank()
                    && (user.getGoogleId() == null || user.getGoogleId().isBlank())) {
                user.setGoogleId(googleId);
                user = khachHangRepository.save(user);
            }
        } else {
            VaiTro defaultRole = vaiTroRepository.findById(2)
                    .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

            String displayName = (name != null && !name.isBlank())
                    ? name.trim()
                    : normalizedEmail.split("@")[0];

            user = KhachHang.builder()
                    .name(displayName)
                    .email(normalizedEmail)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .phone("")
                    .address("")
                    .status(0)
                    .authProvider("GOOGLE")
                    .googleId(googleId)
                    .vaiTro(defaultRole)
                    .build();

            user = khachHangRepository.save(user);
            log.info("Đã tạo mới tài khoản khách hàng từ Google OAuth2: {}", normalizedEmail);
        }

        return buildLoginResponse(user);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.getEmail().trim();

        KhachHang user = khachHangRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (user.getStatus() != null && user.getStatus() != 0) {
            throw new AppException(ErrorCode.ACCOUNT_DISABLED);
        }

        List<PasswordResetToken> activeTokens = passwordResetTokenRepository
                .findByKhachHang_IdAndUsedFalse(user.getId());
        for (PasswordResetToken oldToken : activeTokens) {
            oldToken.setUsed(true);
        }
        if (!activeTokens.isEmpty()) {
            passwordResetTokenRepository.saveAll(activeTokens);
        }

        String token = UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");
        String otpCode = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plus(resetTokenExpiration);

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .khachHang(user)
                .token(token)
                .otpCode(otpCode)
                .expiresAt(expiresAt)
                .used(false)
                .build();

        passwordResetTokenRepository.save(resetToken);

        String resetLink = frontendUrl + "/reset-password?token="
                + URLEncoder.encode(token, StandardCharsets.UTF_8)
                + "&email=" + URLEncoder.encode(user.getEmail(), StandardCharsets.UTF_8);

        emailService.sendPasswordResetEmail(
                user.getEmail(),
                user.getName(),
                resetLink,
                otpCode,
                Math.max(1, resetTokenExpiration.toMinutes()));
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (request.getConfirmPassword() != null
                && !request.getConfirmPassword().isBlank()
                && !request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new AppException(ErrorCode.PASSWORD_CONFIRM_MISMATCH);
        }

        PasswordResetToken resetToken = resolveResetToken(request);

        if (resetToken.getExpiresAt().isBefore(Instant.now())) {
            resetToken.setUsed(true);
            passwordResetTokenRepository.save(resetToken);
            throw new AppException(ErrorCode.RESET_TOKEN_EXPIRED);
        }

        KhachHang user = resetToken.getKhachHang();
        if (user.getStatus() != null && user.getStatus() != 0) {
            throw new AppException(ErrorCode.ACCOUNT_DISABLED);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        khachHangRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        log.info("Đặt lại mật khẩu thành công cho tài khoản: {}", user.getEmail());
    }

    private PasswordResetToken resolveResetToken(ResetPasswordRequest request) {
        if (request.getToken() != null && !request.getToken().isBlank()) {
            return passwordResetTokenRepository.findByTokenAndUsedFalse(request.getToken().trim())
                    .orElseThrow(() -> new AppException(ErrorCode.RESET_TOKEN_INVALID));
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()
                && request.getOtp() != null && !request.getOtp().isBlank()) {
            return passwordResetTokenRepository
                    .findFirstByKhachHang_EmailAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(
                            request.getEmail().trim(),
                            request.getOtp().trim())
                    .orElseThrow(() -> new AppException(ErrorCode.RESET_TOKEN_INVALID));
        }
        throw new AppException(ErrorCode.RESET_TOKEN_INVALID);
    }

    private LoginResponse buildLoginResponse(KhachHang user) {
        VaiTro role = user.getVaiTro();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails, role.getName());

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .roleId(role.getId())
                .roleName(role.getName())
                .build();
    }
}
