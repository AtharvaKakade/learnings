package com.fusion.Services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.ClientRegisterRequest;
import com.fusion.Dtos.LoginRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public interface ClientRegistrationService {
    ResponseEntity<?> registerClient(@Valid ClientRegisterRequest request) throws JsonProcessingException;
    ResponseEntity<?> authenticateUser(LoginRequest loginRequest) throws Exception;
    ResponseEntity<?> validateOtp(String otp, String mobileNo);
    ResponseEntity<?> setPassword(String mobile, String password);
    ResponseEntity<?> regenerateOtp(String mobile) throws JsonProcessingException;

     ResponseEntity<?> forgetPassword(String mobile) throws JsonProcessingException;
    }
