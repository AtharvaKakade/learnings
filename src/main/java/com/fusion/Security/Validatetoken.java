package com.fusion.Security;


import com.fusion.Global.ResponseUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class Validatetoken {

    @Autowired
    private   JwtUtils jwtUtils;

    public ResponseEntity<?> validateAndExtractDetails(String token) {
        try {
            Claims claims = jwtUtils.extractAllClaims(token);

            if (claims.getExpiration().before(new Date())) {
                return ResponseUtil.buildResponse("Token is expired", HttpStatus.UNAUTHORIZED, null);
            }
            String username = claims.getSubject();
            String role = claims.get("role", String.class);
            String organization = claims.get("organizationId", String.class);
            if (role == null || organization == null) {
                return ResponseUtil.buildResponse("Required claims are missing in the token", HttpStatus.UNAUTHORIZED, null);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("username", username);
            response.put("role", role);
            response.put("organizationId", organization);
            return ResponseEntity.ok(response);

        } catch (ExpiredJwtException e) {
            return ResponseUtil.buildResponse("Token is expired: " + e.getMessage(), HttpStatus.UNAUTHORIZED, null);
        } catch (Exception e) {
            System.err.println("Token validation failed: " + e.getMessage());
            return ResponseUtil.buildResponse("Invalid token: " + e.getMessage(), HttpStatus.UNAUTHORIZED, null);
        }
    }


}


