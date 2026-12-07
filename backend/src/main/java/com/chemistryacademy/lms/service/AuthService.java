package com.chemistryacademy.lms.service;

import com.chemistryacademy.lms.dto.AuthDtos.*;
import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.UserRepository;
import com.chemistryacademy.lms.security.JwtService;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class AuthService {

 private static final SecureRandom RANDOM = new SecureRandom();

 private final UserRepository users;
 private final PasswordEncoder encoder;
 private final JwtService jwt;
 private final JavaMailSender mailSender;

 @Value("${spring.mail.username:}")
 private String fromEmail;

 public AuthService(
         UserRepository users,
         PasswordEncoder encoder,
         JwtService jwt,
         JavaMailSender mailSender) {

  this.users = users;
  this.encoder = encoder;
  this.jwt = jwt;
  this.mailSender = mailSender;
 }

 // ==========================================
 // 1. REGISTER STUDENT
 // ==========================================

 public MessageResponse register(RegisterRequest req) {

  String email = normalise(req.email());

  AppUser user = users.findByEmail(email).orElse(null);

  // Check whether email is already registered
  if (user != null && user.isEmailVerified()) {
   throw new ResponseStatusException(
           HttpStatus.CONFLICT,
           "This email is already registered. Please log in."
   );
  }

  // Create new student
  if (user == null) {

   user = new AppUser();

   user.setFullName(req.fullName().trim());
   user.setEmail(email);
   user.setMobile(req.mobile());
   user.setPassword(encoder.encode(req.password()));
   user.setRole(Role.STUDENT);

  } else {

   // Update existing unverified registration
   user.setFullName(req.fullName().trim());
   user.setMobile(req.mobile());
   user.setPassword(encoder.encode(req.password()));
  }

  // Generate and store OTP hash
  String otp = createOtp(user);

  // Save user before sending email
  users.save(user);

  // Send OTP email
  sendOtpEmail(user, otp);

  return new MessageResponse(
          "A verification code has been sent to your email address."
  );
 }

 // ==========================================
 // 2. VERIFY EMAIL OTP
 // ==========================================

 @Transactional
 public AuthResponse verifyEmail(VerifyEmailRequest req) {

  AppUser user = users.findByEmail(normalise(req.email()))
          .orElseThrow(() -> new ResponseStatusException(
                  HttpStatus.BAD_REQUEST,
                  "No pending registration found for this email."
          ));

  // Already verified?
  if (user.isEmailVerified()) {
   throw new ResponseStatusException(
           HttpStatus.BAD_REQUEST,
           "This email is already verified. Please log in."
   );
  }

  // Check OTP expiry
  if (user.getEmailOtpExpiresAt() == null ||
          user.getEmailOtpExpiresAt().isBefore(LocalDateTime.now())) {

   throw new ResponseStatusException(
           HttpStatus.BAD_REQUEST,
           "OTP has expired. Please request a new OTP."
   );
  }

  // Maximum incorrect attempts
  if (user.getEmailOtpAttempts() >= 5) {
   throw new ResponseStatusException(
           HttpStatus.TOO_MANY_REQUESTS,
           "Too many incorrect attempts. Request a new OTP."
   );
  }

  // Check OTP
  if (user.getEmailOtpHash() == null ||
          !encoder.matches(req.otp(), user.getEmailOtpHash())) {

   user.setEmailOtpAttempts(
           user.getEmailOtpAttempts() + 1
   );

   users.save(user);

   throw new ResponseStatusException(
           HttpStatus.BAD_REQUEST,
           "Incorrect OTP. Please try again."
   );
  }

  // OTP correct - verify email
  user.setEmailVerified(true);

  // Clear OTP information
  user.setEmailOtpHash(null);
  user.setEmailOtpExpiresAt(null);
  user.setEmailOtpLastSentAt(null);
  user.setEmailOtpAttempts(0);

  users.save(user);

  // Generate JWT and return response
  return response(user);
 }

 // ==========================================
 // 3. RESEND OTP
 // ==========================================

 public MessageResponse resendOtp(ResendOtpRequest req) {

  AppUser user = users.findByEmail(normalise(req.email()))
          .orElseThrow(() -> new ResponseStatusException(
                  HttpStatus.BAD_REQUEST,
                  "No pending registration found for this email."
          ));

  // Check verification status
  if (user.isEmailVerified()) {
   throw new ResponseStatusException(
           HttpStatus.BAD_REQUEST,
           "Email is already verified. Please log in."
   );
  }

  // 60-second resend cooldown
  if (user.getEmailOtpLastSentAt() != null &&
          user.getEmailOtpLastSentAt()
                  .plusSeconds(60)
                  .isAfter(LocalDateTime.now())) {

   throw new ResponseStatusException(
           HttpStatus.TOO_MANY_REQUESTS,
           "Please wait 60 seconds between OTP requests."
   );
  }

  // Generate new OTP
  String otp = createOtp(user);

  // Save updated OTP hash
  users.save(user);

  // Send new OTP
  sendOtpEmail(user, otp);

  return new MessageResponse(
          "A new verification code has been sent."
  );
 }

 // ==========================================
 // 4. LOGIN
 // ==========================================

 public AuthResponse login(LoginRequest req) {

  AppUser user = users.findByEmail(normalise(req.email()))
          .orElseThrow(() -> new ResponseStatusException(
                  HttpStatus.UNAUTHORIZED,
                  "Invalid email or password"
          ));

  // Check password
  if (!encoder.matches(req.password(), user.getPassword())) {
   throw new ResponseStatusException(
           HttpStatus.UNAUTHORIZED,
           "Invalid email or password"
   );
  }

  // Verify email before login
  if (!user.isEmailVerified()) {
   throw new ResponseStatusException(
           HttpStatus.FORBIDDEN,
           "Please verify your email before logging in."
   );
  }

  return response(user);
 }

 // ==========================================
 // 5. CREATE OTP
 // ==========================================

 private String createOtp(AppUser user) {

  // Generate six-digit OTP
  String otp = String.format(
          Locale.ROOT,
          "%06d",
          RANDOM.nextInt(1_000_000)
  );

  // Store encrypted OTP
  user.setEmailOtpHash(encoder.encode(otp));

  // OTP expires after 5 minutes
  user.setEmailOtpExpiresAt(
          LocalDateTime.now().plusMinutes(5)
  );

  // Store last sent time
  user.setEmailOtpLastSentAt(
          LocalDateTime.now()
  );

  // Reset incorrect attempts
  user.setEmailOtpAttempts(0);

  return otp;
 }

 // ==========================================
 // 6. SEND OTP EMAIL
 // ==========================================

 private void sendOtpEmail(AppUser user, String otp) {

  try {

   SimpleMailMessage message = new SimpleMailMessage();

   // Set sender email if configured
   if (fromEmail != null && !fromEmail.isBlank()) {
    message.setFrom(fromEmail);
   }

   message.setTo(user.getEmail());

   message.setSubject(
           "A2Z Practical - Email Verification"
   );

   message.setText(
           "Hello " + user.getFullName() + ",\n\n" +
                   "Your email verification code is: " + otp + "\n\n" +
                   "This code expires in 5 minutes.\n\n" +
                   "Do not share this code with anyone.\n\n" +
                   "Regards,\n" +
                   "A2Z Practical Team"
   );

   mailSender.send(message);

  } catch (MailException ex) {

   throw new ResponseStatusException(
           HttpStatus.SERVICE_UNAVAILABLE,
           "Registration saved, but OTP email could not be sent. Please try again later.",
           ex
   );
  }
 }

 // ==========================================
 // 7. NORMALISE EMAIL
 // ==========================================

 private String normalise(String email) {
  return email.trim().toLowerCase(Locale.ROOT);
 }

 // ==========================================
 // 8. CREATE AUTH RESPONSE
 // ==========================================

 private AuthResponse response(AppUser user) {

  String token = jwt.generate(
          user.getEmail(),
          user.getRole().name()
  );

  return new AuthResponse(
          token,
          "Bearer",
          user.getFullName(),
          user.getEmail(),
          user.getMobile(),
          user.getRole().name()
  );
 }
}
