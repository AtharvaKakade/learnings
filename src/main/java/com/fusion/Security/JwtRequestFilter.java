//package com.fusion.Security;
//
//import com.fusion.Global.ResponseUtil;
//
//import io.jsonwebtoken.ExpiredJwtException;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//import java.util.HashMap;
//import java.util.Map;
//
//@Component
//public class JwtRequestFilter extends OncePerRequestFilter {
//
//    @Autowired
//    private JwtUtils jwtUtil;
//
//    @Autowired
//    private CustomUserDetailsService userDetailsService;
//
//    private static final Logger log = LoggerFactory.getLogger(JwtRequestFilter.class);
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
//            throws ServletException, IOException {
//        final String authorizationHeader = request.getHeader("Authorization");
//
//        try {
//            String username = null;
//            String jwt = null;
//
//            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
//                jwt = authorizationHeader.substring(7);
//                username = jwtUtil.extractUsername(jwt);
//            }
//
//            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//
//                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
//
//                if (jwtUtil.validateToken(jwt, userDetails.getUsername())) {
//                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
//                            userDetails, null, userDetails.getAuthorities());
//                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
//                }
//            }
//        } catch (ExpiredJwtException e) {
//            log.error("JWT token is expired: {}", e.getMessage());
//            // Create error response using ResponseUtil
//            Map<String, Object> errorResponse = new HashMap<>();
//            errorResponse.put("details", e.getMessage());
//
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            response.setContentType("application/json");  // Set content type to JSON
//            response.getWriter().write(ResponseUtil.buildResponse("JWT token has expired", HttpStatus.UNAUTHORIZED, errorResponse).getBody().toString());
//            return;  // Stop further processing and send response
//        } catch (Exception e) {
//            log.error("Error processing JWT token: {}", e.getMessage());
//            // Create error response using ResponseUtil
//            Map<String, Object> errorResponse = new HashMap<>();
//            errorResponse.put("details", e.getMessage());
//
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            response.setContentType("application/json");  // Set content type to JSON
//            response.getWriter().write(ResponseUtil.buildResponse("Error processing JWT token", HttpStatus.UNAUTHORIZED, errorResponse).getBody().toString());
//            return;  // Stop further processing and send response
//        }
//
//        // Continue with the filter chain if no issues
//        chain.doFilter(request, response);
//    }
//
//    @Override
//    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
//        String path = request.getRequestURI();
//        boolean shouldNotFilter = path.startsWith("/auth/")
//                || path.equals("/auth/signin")
//                || path.startsWith("/swagger-ui")
//                || path.startsWith("/v3/api-docs")
//                || path.startsWith("/favicon.ico");
//        log.info("JWTRequestFilter: Should not filter request to {}: {}", path, shouldNotFilter);
//        return shouldNotFilter;
//    }
//}


package com.fusion.Security;

import com.fusion.Entity.Client;
import com.fusion.Entity.Users;
import com.fusion.Global.ResponseUtil;
import com.fusion.Repository.ClientRepository;
import com.fusion.Repository.UserRepository;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private UserRepository userRepository;

    private static final Logger log = LoggerFactory.getLogger(JwtRequestFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        final String authorizationHeader = request.getHeader("Authorization");

        try {
            String mobile = null;
            String jwt = null;
            String userType = null;

            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                jwt = authorizationHeader.substring(7);
                mobile = jwtUtil.extractMobile(jwt);
                userType = jwtUtil.extractUserType(jwt);
            }

            if (mobile != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails;

                if ("CLIENT".equals(userType)) {
                    Client client = clientRepository.findByMobile(mobile)
                            .orElseThrow(() -> new UsernameNotFoundException("Client not found"));
                    userDetails = userDetailsService.loadClientByMobile(client.getMobile());
                } else {
                    Users user = userRepository.findByMobile(mobile)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                    userDetails = userDetailsService.loadUserByUsername(user.getUsername());
                }

                if (jwtUtil.validateToken(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                }
            }
        } catch (ExpiredJwtException e) {
            handleJwtError(response, "JWT token is expired", e);
            return;
        } catch (UsernameNotFoundException e) {
            handleJwtError(response, "User not found", e);
            return;
        } catch (Exception e) {
            handleJwtError(response, "Error processing JWT token", e);
            return;
        }

        chain.doFilter(request, response);
    }

    private void handleJwtError(HttpServletResponse response, String message, Exception e) throws IOException {
        log.error("{}: {}", message, e.getMessage());
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("details", e.getMessage());

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(ResponseUtil.buildResponse(message, HttpStatus.UNAUTHORIZED, errorResponse).getBody().toString());
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        boolean shouldNotFilter= path.startsWith("/uat/auth/") ||
                path.startsWith("/auth/") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/favicon.ico");
        System.out.println("Inside Filter For Path "+shouldNotFilter +"For Path      "+path);
        return shouldNotFilter;
    }
}
