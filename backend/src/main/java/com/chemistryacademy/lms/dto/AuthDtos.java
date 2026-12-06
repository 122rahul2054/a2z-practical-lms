package com.chemistryacademy.lms.dto;
import jakarta.validation.constraints.*;
public class AuthDtos {
 public record RegisterRequest(@NotBlank @Size(max=100) String fullName,@Email @NotBlank String email,@Size(max=20) String mobile,@Size(min=8,max=72) String password) {}
 public record LoginRequest(@Email @NotBlank String email,@NotBlank String password) {}
 public record VerifyEmailRequest(@Email @NotBlank String email,@Pattern(regexp="^[0-9]{6}$") String otp) {}
 public record ResendOtpRequest(@Email @NotBlank String email) {}
 public record MessageResponse(String message) {}
 public record AuthResponse(String token,String tokenType,String fullName,String email,String mobile,String role) {}
}
