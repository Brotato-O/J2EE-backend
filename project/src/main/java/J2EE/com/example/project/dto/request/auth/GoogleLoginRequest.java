package J2EE.com.example.project.dto.request.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GoogleLoginRequest {

    /**
     * Google ID Token (credential trả về từ Google Identity Services).
     */
    private String credential;

    /**
     * Hoặc Google OAuth2 Access Token.
     */
    private String accessToken;
}
