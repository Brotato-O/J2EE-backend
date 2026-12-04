package J2EE.com.example.project.dto.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    /**
     * Token từ đường link trong email (tùy chọn nếu người dùng nhập email + otp).
     */
    private String token;

    /**
     * Email + mã OTP 6 số trong email (tùy chọn nếu người dùng bấm link có token).
     */
    private String email;

    private String otp;

    @NotBlank(message = "Mật khẩu mới không được để trống")
    @Size(min = 6, message = "Mật khẩu mới phải có ít nhất 6 ký tự")
    private String newPassword;

    private String confirmPassword;
}
