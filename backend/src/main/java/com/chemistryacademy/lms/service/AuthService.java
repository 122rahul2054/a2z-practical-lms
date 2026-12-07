
package com.chemistryacademy.lms.service;

import com.chemistryacademy.lms.dto.AuthDtos.*;
import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.UserRepository;
import com.chemistryacademy.lms.security.JwtService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AuthService {

 private static final Logger logger =
         LoggerFactory.getLogger(AuthService.class);

 private static final SecureRandom RANDOM = new SecureRandom();

 private static final String RESEND_API_URL =
         "https://api.resend.com/emails";

 private final UserRepository users;
 private final PasswordEncoder encoder;
 private final JwtService jwt;
 private final RestClient restClient;

 @Value("${resend.api.key:}")
 private String resendApiKey;

 @Value("${resend.from:onboarding@resend.dev}")
 private String fromEmail;

 public AuthService(
         UserRepository users,
         PasswordEncoder encoder,
         JwtService jwt,
         RestClient.Builder restClientBuilder) {

  this.users = users;
  this.encoder = encoder;
  this.jwt = jwt;
  this.restClient = restClientBuilder.build();
 }

 // ==========================================
 // 1. REGISTER STUDENT
 // ==========================================

 public MessageResponse register(RegisterRequest req) {

  String email = normalise(req.email());

  AppUser user = users.findByEmail(email).orElse(null);

  // Check existing verified account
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

  // Generate OTP
  String otp = createOtp(user);

  // Save user before sending email
  users.save(user);

  logger.info("Student registration saved. Sending OTP email.");

  // Send OTP through Resend API
  sendOtpEmail(user, otp);

  return new MessageResponse(
          "A verification code has been sent to your email address."
  );
 }

 // ==========================================
 // 2. VERIFY EMAIL OTP
 // ==========================================

 public AuthResponse verifyEmail(VerifyEmailRequest req) {

  AppUser user = users.findByEmail(normalise(req.email()))
          .orElseThrow(() -> new ResponseStatusException(
                  HttpStatus.BAD_REQUEST,
                  "No pending registration found for this email."
          ));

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

  // Maximum attempts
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

  // Verify email
  user.setEmailVerified(true);

  // Clear OTP information
  user.setEmailOtpHash(null);
  user.setEmailOtpExpiresAt(null);
  user.setEmailOtpLastSentAt(null);
  user.setEmailOtpAttempts(0);

  users.save(user);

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

  if (user.isEmailVerified()) {
   throw new ResponseStatusException(
           HttpStatus.BAD_REQUEST,
           "Email is already verified. Please log in."
   );
  }

  // 60-second cooldown
  if (user.getEmailOtpLastSentAt() != null &&
          user.getEmailOtpLastSentAt()
                  .plusSeconds(60)
                  .isAfter(LocalDateTime.now())) {

   throw new ResponseStatusException(
           HttpStatus.TOO_MANY_REQUESTS,
           "Please wait 60 seconds between OTP requests."
   );
  }

  String otp = createOtp(user);

  // Save new OTP hash before sending
  users.save(user);

  logger.info("Resending OTP email to pending student.");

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

  // Verify email for students only
  if (user.getRole() == Role.STUDENT &&
          !user.isEmailVerified()) {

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

  String otp = String.format(
          Locale.ROOT,
          "%06d",
          RANDOM.nextInt(1_000_000)
  );

  // Store hashed OTP
  user.setEmailOtpHash(encoder.encode(otp));

  // Expiry after 5 minutes
  user.setEmailOtpExpiresAt(
          LocalDateTime.now().plusMinutes(5)
  );

  // Last sent time
  user.setEmailOtpLastSentAt(
          LocalDateTime.now()
  );

  // Reset attempts
  user.setEmailOtpAttempts(0);

  return otp;
 }

 // ==========================================
 // 6. SEND OTP EMAIL USING RESEND API
 // ==========================================

 private void sendOtpEmail(AppUser user, String otp) {

  try {

   // Check API key
   if (resendApiKey == null || resendApiKey.isBlank()) {
    throw new IllegalStateException(
            "RESEND_API_KEY is missing."
    );
   }

   // Check sender email
   if (fromEmail == null || fromEmail.isBlank()) {
    throw new IllegalStateException(
            "RESEND_FROM_EMAIL is missing."
    );
   }

   String emailText =
           "Hello " + user.getFullName() + ",\n\n" +
                   "Your email verification code is: " + otp + "\n\n" +
                   "This code expires in 5 minutes.\n\n" +
                   "Do not share this code with anyone.\n\n" +
                   "Regards,\n" +
                   "A2Z Practical Team";

   // Resend API request body
   Map<String, Object> requestBody = Map.of(
           "from", fromEmail,
           "to", List.of(user.getEmail()),
           "subject", "A2Z Practical - Email Verification",
           "text", emailText
   );

   // Send HTTPS request to Resend
   restClient.post()
           .uri(RESEND_API_URL)
           .header("Authorization", "Bearer " + resendApiKey)
           .header("Content-Type", "application/json")
           .body(requestBody)
           .retrieve()
           .toBodilessEntity();

   logger.info("OTP email accepted by Resend API.");

  } catch (RestClientResponseException ex) {

   logger.error(
           "Resend API rejected OTP email. HTTP status: {}",
           ex.getStatusCode()
   );

   throw new ResponseStatusException(
           HttpStatus.SERVICE_UNAVAILABLE,
           "Registration saved, but OTP email could not be sent. Please try again later."
   );

  } catch (RestClientException ex) {

   logger.error(
           "Resend API connection failed: {}",
           ex.getMessage()
   );

   throw new ResponseStatusException(
           HttpStatus.SERVICE_UNAVAILABLE,
           "Registration saved, but OTP email could not be sent. Please try again later."
   );

  } catch (IllegalStateException ex) {

   logger.error(
           "Email configuration error: {}",
           ex.getMessage()
   );

   throw new ResponseStatusException(
           HttpStatus.SERVICE_UNAVAILABLE,
           "Email service is not configured correctly."
   );
  }
 }

 // ==========================================
 // 7. NORMALISE EMAIL
 // ==========================================

 private String normalise(String email) {

  if (email == null || email.isBlank()) {
   throw new ResponseStatusException(
           HttpStatus.BAD_REQUEST,
           "Email address is required."
   );
  }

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
