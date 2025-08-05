package com.fusion.Controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.ClientRegisterRequest;
import com.fusion.Dtos.LoginRequest;

import com.fusion.Repository.ClientRepository;
import com.fusion.Repository.UserRepository;
import com.fusion.Repository.UserRoleRepository;
import com.fusion.Security.CustomUserDetailsService;
import com.fusion.Security.JwtUtils;

import com.fusion.Services.ClientRegistrationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private ClientRegistrationService registrationService;




    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) throws Exception {
        return registrationService.authenticateUser(loginRequest);
    }



//    @PostMapping("/add")
//    public ResponseEntity<?> addRole(@RequestBody UserRole roleRequest) {
//
//        if (userRoleRepository.findByName(roleRequest.getName()).isPresent()) {
//            return ResponseEntity.badRequest().body("Role with name '" + roleRequest.getName() + "' already exists.");
//        }
//
//
//        UserRole savedRole = userRoleRepository.save(roleRequest);
//        return ResponseEntity.ok(savedRole);
//    }

    @PostMapping("/register")
    public ResponseEntity<?> registerClient(
            @Valid @RequestBody ClientRegisterRequest request) throws JsonProcessingException {
        return registrationService.registerClient(request);

    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateOtp(@RequestParam String otp, @RequestParam String mobile){
        return registrationService.validateOtp(otp, mobile);
    }

    @PostMapping("/setPassword")
    public ResponseEntity<?> setPassword(@RequestParam String mobile, @RequestParam String password){
        return registrationService.setPassword(mobile, password);
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> regenerateOtp(@RequestParam String mobile) throws JsonProcessingException {
        return registrationService.regenerateOtp(mobile);
    }

    @PostMapping("/forgetPassword")
    public ResponseEntity<?> forgetPassword(@RequestParam String mobile) throws JsonProcessingException {
        return registrationService.forgetPassword(mobile);
    }

    @GetMapping("/view")
    public ResponseEntity<Resource> viewDocument(@RequestParam String path) throws IOException {
        // Replace backslashes (in case Windows-style paths are sent)
        path = path.replace("\\", "/");

        // Define base directory (e.g., project_dir/uploads)
        Path basePath = Paths.get(System.getProperty("user.dir")).resolve("uploads").normalize();

        // Resolve full path
        Path fullPath = basePath.resolve(path).normalize();

        // Prevent directory traversal
        if (!fullPath.startsWith(basePath) || !Files.exists(fullPath)) {
            throw new FileNotFoundException("File not found: " + fullPath.toString());
        }

        // Detect file's media type (or default to application/octet-stream)
        String contentType = Files.probeContentType(fullPath);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        Resource resource = new UrlResource(fullPath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fullPath.getFileName().toString() + "\"")
                .body(resource);
    }


}
