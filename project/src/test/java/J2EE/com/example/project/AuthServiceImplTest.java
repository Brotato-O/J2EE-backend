package J2EE.com.example.project;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import J2EE.com.example.project.configuration.JwtService;
import J2EE.com.example.project.dto.request.auth.ForgotPasswordRequest;
import J2EE.com.example.project.dto.request.auth.GoogleLoginRequest;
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
import J2EE.com.example.project.service.EmailService;
import J2EE.com.example.project.service.impl.AuthServiceImpl;
import J2EE.com.example.project.service.impl.CustomUserDetailsService;

class AuthServiceImplTest {

    private KhachHangRepository khachHangRepository;
    private VaiTroRepository vaiTroRepository;
    private PasswordResetTokenRepository passwordResetTokenRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private CustomUserDetailsService userDetailsService;
    private JwtService jwtService;
    private GoogleTokenVerifier googleTokenVerifier;
    private EmailService emailService;
    private AuthServiceImpl authService;

    private VaiTro customerRole;

    @BeforeEach
    void setUp() {
        khachHangRepository = mock(KhachHangRepository.class);
        vaiTroRepository = mock(VaiTroRepository.class);
        passwordResetTokenRepository = mock(PasswordResetTokenRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        authenticationManager = mock(AuthenticationManager.class);
        userDetailsService = mock(CustomUserDetailsService.class);
        jwtService = mock(JwtService.class);
        googleTokenVerifier = mock(GoogleTokenVerifier.class);
        emailService = mock(EmailService.class);

        authService = new AuthServiceImpl(
                khachHangRepository,
                vaiTroRepository,
                passwordResetTokenRepository,
                passwordEncoder,
                authenticationManager,
                userDetailsService,
                jwtService,
                googleTokenVerifier,
                emailService);

        ReflectionTestUtils.setField(authService, "frontendUrl", "http://localhost:5173");
        ReflectionTestUtils.setField(authService, "resetTokenExpiration", Duration.ofMinutes(15));

        customerRole = new VaiTro();
        customerRole.setId(2);
        customerRole.setName("User");
    }

    @Test
    void loginWithGoogle_createsNewUserAndReturnsJwt_whenEmailDoesNotExist() {
        when(googleTokenVerifier.verify("valid-id-token", null))
                .thenReturn(new GoogleUserInfo("google-sub-123", "newuser@gmail.com", "Nguyen Van A", true));
        when(khachHangRepository.findByEmail("newuser@gmail.com")).thenReturn(Optional.empty());
        when(vaiTroRepository.findById(2)).thenReturn(Optional.of(customerRole));
        when(khachHangRepository.save(any(KhachHang.class))).thenAnswer(inv -> {
            KhachHang saved = inv.getArgument(0);
            saved.setId(99);
            return saved;
        });
        when(userDetailsService.loadUserByUsername("newuser@gmail.com"))
                .thenReturn(new User("newuser@gmail.com", "encoded", List.of(new SimpleGrantedAuthority("ROLE_User"))));
        when(jwtService.generateToken(any(), eq("User"))).thenReturn("jwt-google-token");

        LoginResponse response = authService.loginWithGoogle(new GoogleLoginRequest("valid-id-token", null));

        assertEquals("jwt-google-token", response.getToken());
        assertEquals(99, response.getUserId());
        assertEquals("newuser@gmail.com", response.getEmail());
        assertEquals("Nguyen Van A", response.getName());
        assertEquals("User", response.getRoleName());

        ArgumentCaptor<KhachHang> captor = ArgumentCaptor.forClass(KhachHang.class);
        verify(khachHangRepository).save(captor.capture());
        assertEquals("GOOGLE", captor.getValue().getAuthProvider());
        assertEquals("google-sub-123", captor.getValue().getGoogleId());
    }

    @Test
    void forgotPassword_savesTokenAndSendsEmail() {
        KhachHang existing = KhachHang.builder()
                .id(10)
                .name("Test User")
                .email("test@gmail.com")
                .password("old")
                .address("")
                .status(0)
                .vaiTro(customerRole)
                .build();

        when(khachHangRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(existing));
        when(passwordResetTokenRepository.findByKhachHang_IdAndUsedFalse(10)).thenReturn(List.of());

        authService.forgotPassword(new ForgotPasswordRequest("test@gmail.com"));

        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(passwordResetTokenRepository).save(tokenCaptor.capture());
        PasswordResetToken savedToken = tokenCaptor.getValue();
        assertNotNull(savedToken.getToken());
        assertEquals(6, savedToken.getOtpCode().length());
        assertFalse(savedToken.isUsed());

        verify(emailService).sendPasswordResetEmail(
                eq("test@gmail.com"),
                eq("Test User"),
                contains(savedToken.getToken()),
                eq(savedToken.getOtpCode()),
                eq(15L));
    }

    @Test
    void resetPassword_updatesEncodedPasswordAndMarksTokenUsed_withOtp() {
        KhachHang existing = KhachHang.builder()
                .id(10)
                .name("Test User")
                .email("test@gmail.com")
                .password("old")
                .address("")
                .status(0)
                .vaiTro(customerRole)
                .build();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .id(1L)
                .khachHang(existing)
                .token("token-abc")
                .otpCode("123456")
                .expiresAt(Instant.now().plusSeconds(600))
                .used(false)
                .build();

        when(passwordResetTokenRepository
                .findFirstByKhachHang_EmailAndOtpCodeAndUsedFalseOrderByCreatedAtDesc("test@gmail.com", "123456"))
                .thenReturn(Optional.of(resetToken));

        authService.resetPassword(new ResetPasswordRequest(null, "test@gmail.com", "123456", "NewPass@123", "NewPass@123"));

        assertTrue(passwordEncoder.matches("NewPass@123", existing.getPassword()));
        assertTrue(resetToken.isUsed());
        verify(khachHangRepository).save(existing);
        verify(passwordResetTokenRepository).save(resetToken);
    }

    @Test
    void resetPassword_throwsWhenTokenExpired() {
        KhachHang existing = KhachHang.builder()
                .id(10)
                .email("test@gmail.com")
                .status(0)
                .vaiTro(customerRole)
                .build();

        PasswordResetToken expiredToken = PasswordResetToken.builder()
                .id(2L)
                .khachHang(existing)
                .token("expired-token")
                .otpCode("654321")
                .expiresAt(Instant.now().minusSeconds(60))
                .used(false)
                .build();

        when(passwordResetTokenRepository.findByTokenAndUsedFalse("expired-token"))
                .thenReturn(Optional.of(expiredToken));

        AppException ex = assertThrows(AppException.class,
                () -> authService.resetPassword(new ResetPasswordRequest("expired-token", null, null, "NewPass@123", "NewPass@123")));

        assertEquals(ErrorCode.RESET_TOKEN_EXPIRED, ex.getErrorCode());
    }
}
