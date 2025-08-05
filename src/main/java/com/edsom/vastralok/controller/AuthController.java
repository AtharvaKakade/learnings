package com.edsom.vastralok.controller;


import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.RegisterDTO;
import com.edsom.vastralok.dto.TransactionResponseDto;
import com.edsom.vastralok.jwt.JwtUtils;
import com.edsom.vastralok.jwt.LoginRequest;
import com.edsom.vastralok.jwt.LoginResponse;
import com.edsom.vastralok.service.OrderService;
import com.edsom.vastralok.service.ProductService;
import com.edsom.vastralok.service.ReturnService;
import com.edsom.vastralok.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    ProductService productService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private OrderService orderService;
    @Autowired
    private ReturnService returnService;


    @GetMapping("/system")
    public ApiResponse<?> systemCheck() {
        return new ApiResponse<>(true, "System Check Done", null);
    }

    @PostMapping("/login")
    public ApiResponse<?> loginUser(@RequestBody LoginRequest loginRequest) {

        System.out.println(loginRequest);
        boolean isAuthenticated = userService.authenticate(loginRequest.getEmail(), loginRequest.getPassword());
        if (isAuthenticated) {
            try {
                Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                String jwtToken = jwtUtils.generateToken(userDetails);
                return new ApiResponse<>(true, "Login successful", new LoginResponse(userDetails.getUsername(), jwtToken));
            } catch (AuthenticationException ex) {
                return new ApiResponse<>(false, "Bad credentials", null);
            }
        } else return new ApiResponse<>(false, "Bad credentials", null);
    }

    @PostMapping("/registerUser")
    public ApiResponse<?> registerUser(@RequestBody @Valid RegisterDTO user) {
        return userService.adduser(user);
    }

    @PostMapping("/registerMerchant")
    public ApiResponse<?> registerMerchant(@RequestBody @Valid RegisterDTO merchant) {
        return userService.addMerchant(merchant);
    }

    @PostMapping("/setPassword")
    public ApiResponse<?> setPassword(@RequestHeader("Authorization") String authtoken, @RequestBody Map<String, String> req) {
//         System.out.println(req.get("password"));
        if (req.containsKey("password")) {
            String token = authtoken.substring(7).trim();
            String email = jwtUtils.extractUsername(token);
            return userService.setPassword(email, req.get("password"));
        } else return new ApiResponse<>(false, "Something went wrong", null);
    }

    @PostMapping("/transaction-status")
    public ApiResponse<?> receiveTransactionUpdate(@RequestBody TransactionResponseDto payload) {
        System.out.println("✅ Webhook called with payload: " + payload);

        if (payload != null && "true".equals(payload.getBody().getStatus())) {
            if ("REFUND_STATUS_WEBHOOK".equals(payload.getBody().getType())){
                returnService.changeReturnStatus(payload.getBody().getRefund());
            } else orderService.transactionUpdate(payload.getBody().getTransaction());
            // TODO: Save to DB or update transaction status in your system
//            System.out.println("Received transaction " + payload.getBody().getTransaction().getTxnid() + " with status: " + payload.getBody().getTransaction().getStatus() + ", amount: " + payload.getBody().getTransaction().getAmount());
        }
        return new ApiResponse<>(true, "Success", null);
    }

    //Reset password

    @PostMapping("/reset/password")
    public ApiResponse<?> resetPassword(@RequestParam String email) {
        return userService.resetPassword(email);
    }
}
