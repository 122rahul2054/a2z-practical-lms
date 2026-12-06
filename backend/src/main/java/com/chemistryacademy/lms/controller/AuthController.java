package com.chemistryacademy.lms.controller;

import com.chemistryacademy.lms.dto.AuthDtos.*;
import com.chemistryacademy.lms.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    @PostMapping("/register") public MessageResponse register(@Valid @RequestBody RegisterRequest req){return auth.register(req);}
    @PostMapping("/verify-email") public AuthResponse verifyEmail(@Valid @RequestBody VerifyEmailRequest req){return auth.verifyEmail(req);}
    @PostMapping("/resend-otp") public MessageResponse resendOtp(@Valid @RequestBody ResendOtpRequest req){return auth.resendOtp(req);}
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest req){return auth.login(req);}
}
