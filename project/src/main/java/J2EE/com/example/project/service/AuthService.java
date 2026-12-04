package J2EE.com.example.project.service;

import J2EE.com.example.project.dto.request.auth.ForgotPasswordRequest;
import J2EE.com.example.project.dto.request.auth.GoogleLoginRequest;
import J2EE.com.example.project.dto.request.auth.LoginRequest;
import J2EE.com.example.project.dto.request.auth.RegisterRequest;
import J2EE.com.example.project.dto.request.auth.ResetPasswordRequest;
import J2EE.com.example.project.dto.response.auth.LoginResponse;

public interface AuthService {

    LoginResponse register(
            RegisterRequest request);

    LoginResponse login(
            LoginRequest request);

    LoginResponse loginWithGoogle(
            GoogleLoginRequest request);

    LoginResponse authenticateGoogleUser(
            String email,
            String name,
            String googleId);

    void forgotPassword(
            ForgotPasswordRequest request);

    void resetPassword(
            ResetPasswordRequest request);
}
