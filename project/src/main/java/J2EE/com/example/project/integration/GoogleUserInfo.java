package J2EE.com.example.project.integration;

public record GoogleUserInfo(
        String sub,
        String email,
        String name,
        boolean emailVerified) {
}
