package J2EE.com.example.project.configuration;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import J2EE.com.example.project.dto.response.auth.LoginResponse;
import J2EE.com.example.project.service.AuthService;

@Component
@Slf4j
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthService authService;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    public OAuth2LoginSuccessHandler(@Lazy AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        try {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            String email = oauth2User.getAttribute("email");
            String name = oauth2User.getAttribute("name");
            String sub = oauth2User.getAttribute("sub");

            if (email == null || email.isBlank()) {
                redirectWithError(request, response, "Không lấy được email từ tài khoản Google");
                return;
            }

            LoginResponse loginResponse = authService.authenticateGoogleUser(email, name, sub);

            invalidateOAuthSession(request);

            String targetUrl = frontendUrl + "/oauth2/callback"
                    + "?token=" + encode(loginResponse.getToken())
                    + "&userId=" + encode(String.valueOf(loginResponse.getUserId()))
                    + "&name=" + encode(loginResponse.getName())
                    + "&email=" + encode(loginResponse.getEmail())
                    + "&roleId=" + encode(String.valueOf(loginResponse.getRoleId()))
                    + "&roleName=" + encode(loginResponse.getRoleName());

            response.sendRedirect(targetUrl);
        } catch (Exception ex) {
            log.error("Lỗi xử lý đăng nhập OAuth2 Google: {}", ex.getMessage(), ex);
            redirectWithError(request, response, ex.getMessage());
        }
    }

    private void redirectWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            String errorMessage) throws IOException {
        invalidateOAuthSession(request);
        String msg = (errorMessage != null && !errorMessage.isBlank())
                ? errorMessage
                : "Đăng nhập Google thất bại";
        response.sendRedirect(frontendUrl + "/oauth2/callback?error=" + encode(msg));
    }

    private void invalidateOAuthSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value != null ? value : "", StandardCharsets.UTF_8);
    }
}
