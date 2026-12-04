package J2EE.com.example.project.integration;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import J2EE.com.example.project.exception.AppException;
import J2EE.com.example.project.exception.ErrorCode;

@Component
@Slf4j
@RequiredArgsConstructor
public class GoogleTokenVerifier {

    private static final String TOKEN_INFO_URL = "https://oauth2.googleapis.com/tokeninfo?id_token=";
    private static final String USER_INFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo";

    private final ObjectMapper objectMapper;

    @Value("${app.google.client-id:}")
    private String configuredClientId;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public GoogleUserInfo verify(String credential, String accessToken) {
        if (credential != null && !credential.isBlank()) {
            return verifyIdToken(credential.trim());
        }
        if (accessToken != null && !accessToken.isBlank()) {
            return verifyAccessToken(accessToken.trim());
        }
        throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
    }

    private GoogleUserInfo verifyIdToken(String idToken) {
        try {
            String url = TOKEN_INFO_URL + URLEncoder.encode(idToken, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Google tokeninfo trả về HTTP {}: {}", response.statusCode(), response.body());
                throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
            }

            JsonNode node = objectMapper.readTree(response.body());
            String iss = node.path("iss").asText("");
            if (!"accounts.google.com".equals(iss) && !"https://accounts.google.com".equals(iss)) {
                throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
            }

            if (configuredClientId != null && !configuredClientId.isBlank()
                    && !"placeholder-google-client-id".equals(configuredClientId)) {
                String aud = node.path("aud").asText("");
                if (!configuredClientId.trim().equals(aud)) {
                    log.warn("Google aud mismatch: expected={}, actual={}", configuredClientId, aud);
                    throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
                }
            }

            String email = node.path("email").asText("").trim();
            boolean emailVerified = "true".equalsIgnoreCase(node.path("email_verified").asText("false"))
                    || node.path("email_verified").asBoolean(false);
            String sub = node.path("sub").asText("").trim();
            String name = node.path("name").asText("").trim();

            if (email.isBlank() || sub.isBlank()) {
                throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
            }
            if (!emailVerified) {
                throw new AppException(ErrorCode.GOOGLE_EMAIL_NOT_VERIFIED);
            }

            return new GoogleUserInfo(sub, email, name, true);
        } catch (AppException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Lỗi xác thực Google ID Token: {}", ex.getMessage(), ex);
            throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID, ex);
        }
    }

    private GoogleUserInfo verifyAccessToken(String accessToken) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(USER_INFO_URL))
                    .timeout(Duration.ofSeconds(8))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Google userinfo trả về HTTP {}: {}", response.statusCode(), response.body());
                throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
            }

            JsonNode node = objectMapper.readTree(response.body());
            String email = node.path("email").asText("").trim();
            boolean emailVerified = node.path("email_verified").asBoolean(false)
                    || "true".equalsIgnoreCase(node.path("email_verified").asText("false"));
            String sub = node.path("sub").asText("").trim();
            String name = node.path("name").asText("").trim();

            if (email.isBlank() || sub.isBlank()) {
                throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID);
            }
            if (!emailVerified) {
                throw new AppException(ErrorCode.GOOGLE_EMAIL_NOT_VERIFIED);
            }

            return new GoogleUserInfo(sub, email, name, true);
        } catch (AppException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Lỗi xác thực Google Access Token: {}", ex.getMessage(), ex);
            throw new AppException(ErrorCode.GOOGLE_TOKEN_INVALID, ex);
        }
    }
}
