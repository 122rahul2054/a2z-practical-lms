package com.chemistryacademy.lms.service;

import com.chemistryacademy.lms.dto.AuthDtos.*;
import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.UserRepository;
import com.chemistryacademy.lms.security.JwtService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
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
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt; private final JavaMailSender mailSender;
 @Value("${spring.mail.username:}") private String fromEmail;
 public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt,JavaMailSender mailSender){this.users=users;this.encoder=encoder;this.jwt=jwt;this.mailSender=mailSender;}

 @Transactional
 public MessageResponse register(RegisterRequest req){
  String email=normalise(req.email());
  AppUser user=users.findByEmail(email).orElse(null);
  if(user!=null && user.isEmailVerified()) throw new ResponseStatusException(HttpStatus.CONFLICT,"This email is already registered. Please log in.");
  if(user==null){
   user=new AppUser(); user.setFullName(req.fullName().trim()); user.setEmail(email); user.setMobile(req.mobile());
   user.setPassword(encoder.encode(req.password())); user.setRole(Role.STUDENT);
  } else {
   // An unverified pending account can be safely completed again with corrected registration details.
   user.setFullName(req.fullName().trim()); user.setMobile(req.mobile()); user.setPassword(encoder.encode(req.password()));
  }
  issueOtp(user); users.save(user);
  return new MessageResponse("A verification code has been sent to your email address.");
 }

 public AuthResponse verifyEmail(VerifyEmailRequest req){
  AppUser user=users.findByEmail(normalise(req.email())).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"No pending registration found for this email."));
  if(user.isEmailVerified()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"This email is already verified. Please log in.");
  if(user.getEmailOtpExpiresAt()==null || user.getEmailOtpExpiresAt().isBefore(LocalDateTime.now())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"OTP has expired. Please request a new OTP.");
  if(user.getEmailOtpAttempts()>=5) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Too many incorrect attempts. Request a new OTP.");
  if(user.getEmailOtpHash()==null || !encoder.matches(req.otp(),user.getEmailOtpHash())){
   user.setEmailOtpAttempts(user.getEmailOtpAttempts()+1); users.save(user);
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Incorrect OTP. Please try again.");
  }
  user.setEmailVerified(true); user.setEmailOtpHash(null); user.setEmailOtpExpiresAt(null); user.setEmailOtpLastSentAt(null); user.setEmailOtpAttempts(0); users.save(user);
  return response(user);
 }

 @Transactional
 public MessageResponse resendOtp(ResendOtpRequest req){
  AppUser user=users.findByEmail(normalise(req.email())).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"No pending registration found for this email."));
  if(user.isEmailVerified()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Email is already verified. Please log in.");
  if(user.getEmailOtpLastSentAt()!=null && user.getEmailOtpLastSentAt().plusSeconds(60).isAfter(LocalDateTime.now())) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Please wait 60 seconds between OTP requests.");
  issueOtp(user); users.save(user);
  return new MessageResponse("A new verification code has been sent.");
 }

 public AuthResponse login(LoginRequest req){
  AppUser user=users.findByEmail(normalise(req.email())).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
  if(!encoder.matches(req.password(),user.getPassword())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
  if(!user.isEmailVerified()) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Please verify your email before logging in.");
  return response(user);
 }

 private void issueOtp(AppUser user){
  String otp=String.format(Locale.ROOT,"%06d",RANDOM.nextInt(1_000_000));
  user.setEmailOtpHash(encoder.encode(otp)); user.setEmailOtpExpiresAt(LocalDateTime.now().plusMinutes(5));
  user.setEmailOtpLastSentAt(LocalDateTime.now()); user.setEmailOtpAttempts(0);
  SimpleMailMessage message=new SimpleMailMessage();
  if(fromEmail!=null && !fromEmail.isBlank()) message.setFrom(fromEmail);
  message.setTo(user.getEmail()); message.setSubject("A2Z Practical - Email verification");
  message.setText("Hello "+user.getFullName()+",\n\nYour email verification code is: "+otp+"\n\nThis code expires in 5 minutes. Do not share it with anyone. If you did not request this, ignore this email.");
  mailSender.send(message);
 }
 private String normalise(String email){return email.trim().toLowerCase(Locale.ROOT);}
 private AuthResponse response(AppUser u){return new AuthResponse(jwt.generate(u.getEmail(),u.getRole().name()),"Bearer",u.getFullName(),u.getEmail(),u.getMobile(),u.getRole().name());}
}
