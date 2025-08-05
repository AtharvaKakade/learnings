package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.RegisterDTO;
import com.edsom.vastralok.dto.UserDTO;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.enums.Role;
import com.edsom.vastralok.jwt.JwtUtils;
import com.edsom.vastralok.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    @Value("${frontend.url}")
    String startPoint;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private SendEmailService emailService;

    public ApiResponse<User> adduser(RegisterDTO user) {
        // Add default role
        User user1 = new User();
        user1.setFirstName(user.getFirstName());
        user1.setLastName(user.getLastName());
        user1.setEmail(user.getEmail());
        user1.setPhone(user.getPhone());
        user1.setAddress(user.getAddress());
        user1.setRole(Role.USER);
        user1.setValidated(true);
        user1.setActive(true);
        userRepository.save(user1);
        String token = jwtUtils.generateSetPasswordToken(user1);
        String body = "Dear " + user.getFirstName() + ",\n\n" +
                "Welcome to Vastralok! We're excited to have you join our platform.\n\n" +
                "To complete your registration, please click on the link below to set your password:\n" +
                startPoint + "/setpassword/" + token + "\n\n" +
                "This link will expire in 24 hours for security purposes,\n\n" +
                "or you can reset your password anytime.\n\n" +
                "If you need any assistance, please contact our support team.\n\n" +
                "Best regards,\n" +
                "The Vastralok Team";
        emailService.sendMail(user1.getEmail(), "Welcome to Vastralok!", body);
        return new ApiResponse<>(true, "User added successfully:", user1);
    }

    public ApiResponse<User> addMerchant(RegisterDTO merchant) {

        User user1 = new User();
        user1.setFirstName(merchant.getFirstName());
        user1.setLastName(merchant.getLastName());
        user1.setEmail(merchant.getEmail());
        user1.setPhone(merchant.getPhone());
        user1.setAddress(merchant.getAddress());
        user1.setRole(Role.MERCHANT);
        user1.setValidated(false);
        user1.setActive(true);
        userRepository.save(user1);
        String token = jwtUtils.generateSetPasswordToken(user1);
        String body = "Dear Merchant,\n\n" +
                "Welcome to Vastralok! We're excited to have you join our platform.\n\n" +
                "To complete your registration, please click on the link below to set your password:\n" +
                startPoint + "/setpassword/" + token + "\n\n" +
                "This link will expire in 24 hours for security purposes,\n\n" +
                "or you can reset your password anytime.\n\n" +
                "If you need any assistance, please contact our support team.\n\n" +
                "Best regards,\n" +
                "The Vastralok Team";
        emailService.sendMail(user1.getEmail(), "Welcome to Vastralok Merchant!", body);
        return new ApiResponse<>(true, "Merchant added successfully:", user1);
    }

    public ApiResponse<?> setPassword(String email, String password) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("No user exists with this email"));
//        System.out.println(password);

        String hash = passwordEncoder.encode(password);
        user.setPassword(hash);
        userRepository.save(user);
        return new ApiResponse<>(true, "Password set successfully", "The registration process has been completed, Now head over to signIn and explore Vastralok with your credentials! ");
    }

    public boolean authenticate(String email, String rawPassword) {
        Optional<User> userOptional = userRepository.findFirstByEmail(email);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (!user.isActive() || !user.isValidated()) {
                return false;
            }
            return passwordEncoder.matches(rawPassword, user.getPassword());
        }
        return false;
    }

    public ApiResponse<User> updateuser(String email, UserDTO user) {
        User user1 = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("USER not found with email"));

        user1.setFirstName(user.getFirstName());
        user1.setLastName(user.getLastName());
        user1.setEmail(user.getEmail());
        user1.setPhone(user.getPhone());
        user1.setAddress(user.getAddress());
        User user2 = userRepository.save(user1);
        return new ApiResponse<>(true, "User updated successfully", user2);
    }

    public ApiResponse<?> deleteUser(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        userRepository.delete(user);

        return new ApiResponse<>(false, "DELETED Successfully", null);
    }


    public String getUserEmailById(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        return user.getEmail();
    }

    public ApiResponse<List<User>> getAll(Integer pagesize, Integer pagenumber) {
        Pageable pageable = PageRequest.of(pagenumber, pagesize);
        Page<User> pagePost = userRepository.findAll(pageable);
        List<User> users = pagePost.getContent();
        return new ApiResponse<>(true, "Current users:", users);
    }

    public ApiResponse<?> getUserByUserName(String username) {

        User user = userRepository.findByEmail(username).orElseThrow(() -> new RuntimeException("no user found with this username"));

        return new ApiResponse<>(true, "User found", user);
    }

    public ApiResponse<?> getNotValidatedMerchants(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page, pageSize);
        Page<User> userList = userRepository.findByRoleAndIsValidated(Role.MERCHANT, false, pageRequest);
        Map<String, Object> resp = new HashMap<>();
        resp.put("list", userList.getContent());
        resp.put("totalElements", userList.getTotalElements());
        resp.put("hasNext", userList.hasNext());
        return new ApiResponse<>(true, "list fetched..", resp);
    }

    public ApiResponse<?> changeMerchantStatus(Long id) {
        Optional<User> userFind = userRepository.findById(id);
        if (userFind.isPresent()) {
            User user = userFind.get();
            user.setValidated(true);
            userRepository.save(user);
            return new ApiResponse<>(true, "Status Changed", null);
        }
        return new ApiResponse<>(false, "Un-successful", Map.of("error", "User not found"));
    }

    public ApiResponse<?> resetPassword(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("No user exists with this email"));
//        System.out.println(password);

        String token = jwtUtils.generateSetPasswordToken(user);
        String body = "Dear " + user.getFirstName() + ",\n\n" +
                "To reset your password, please click on the link below to set your password again:\n" +
                startPoint + "/setpassword/" + token + "\n\n" +
                "This link will expire in 24 hours for security purposes.\n" +
                "If you need any assistance, please contact our support team.\n\n" +
                "Best regards,\n" +
                "The Vastralok Team";
        emailService.sendMail(user.getEmail(), "RESET your password", body);
        return new ApiResponse<>(true, "Reset password link sent", user);
    }


}