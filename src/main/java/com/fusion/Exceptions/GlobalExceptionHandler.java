package com.fusion.Exceptions;

import com.fusion.Global.ResponseUtil;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailSendException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentials(BadCredentialsException ex, WebRequest request) {
        Map<String, Object> details = new HashMap<>();
        details.put("error", "credentials");
        details.put("message", "Invalid mobile or password");
        return ResponseUtil.buildResponse("Authentication failed", HttpStatus.UNAUTHORIZED, details);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex, WebRequest request) {
        Map<String, Object> details = new HashMap<>();
        details.put("message", ex.getMessage());
        details.put("error", ex.getClass().getSimpleName());

        // Log the full exception stack trace for debugging
        ex.printStackTrace();

        return ResponseUtil.buildResponse("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR, details);
    }

    @ExceptionHandler(MobileAlreadyExistsException.class)
    public ResponseEntity<?> handleMobileExists(MobileAlreadyExistsException ex, WebRequest request) {
        Map<String, Object> details = new HashMap<>();
        details.put("error", "mobile");
        details.put("message", ex.getMessage());
        return ResponseEntity.ok(ResponseUtil.buildResponse("Registration failed", HttpStatus.BAD_REQUEST, details));
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<?> handleEmailExists(EmailAlreadyExistsException ex, WebRequest request) {
        Map<String, Object> details = new HashMap<>();
        details.put("error", "email");
        details.put("message", ex.getMessage());
        return ResponseEntity.ok(ResponseUtil.buildResponse("Registration failed", HttpStatus.BAD_REQUEST, details));
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException ex) {

//        List<Map<String, String>> errorDetails = ex.getBindingResult().getFieldErrors()
//                .stream()
//                .map(this::mapFieldError)
//                .collect(Collectors.toList());

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errors.put(error.getField(), error.getDefaultMessage());
        });
        Map<String, Object> response = new HashMap<>();
        response.put("message", errors);

        return ResponseEntity.ok( ResponseUtil.buildResponse(
                "Validation failed",
                HttpStatus.BAD_REQUEST,
                response
        ));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleViolationException(ConstraintViolationException ex) {

//        List<Map<String, String>> errorDetails = ex.getConstraintViolations()
//                .stream()
//                .map(this::mapFieldError)
//                .collect(Collectors.toList());

        Map<String, String> errors = new HashMap<>();

        ex.getConstraintViolations().forEach(error -> {
            errors.put(error.getMessage(), error.getMessageTemplate());
        });
        Map<String, Object> response = new HashMap<>();
        response.put("message", errors);

        return ResponseEntity.ok( ResponseUtil.buildResponse(
                "Validation failed",
                HttpStatus.BAD_REQUEST,
                response
        ));
    }


    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<?> handleRoleNotFound(RoleNotFoundException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("message", ex.getMessage());
        details.put("error", ex.getMessage().replace("Role not found: ", ""));
        return ResponseEntity.ok( ResponseUtil.buildResponse(
                "System configuration error",
                HttpStatus.NOT_FOUND,
                details
        ));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<?> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        Map<String, Object> details = new HashMap<>();
        String method=ex.getMethod();
        String detail = "Method '" + method + "' is not supported.";

//        super("Request method '" + method + "' is not supported");
        details.put("message", ex.getMessage());
        details.put("error", detail);
        return ResponseEntity.ok(ResponseUtil.buildResponse(
                "System configuration error",
                HttpStatus.METHOD_NOT_ALLOWED,
                details
        ));
    }

//    MissingServletRequestParameterException

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<?> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex){
        Map<String, Object> details = new HashMap<>();
        details.put("message", ex.getMessage());
//        details.put("error", "")
        return ResponseEntity.ok( ResponseUtil.buildResponse(
                "Parameter not entered",
                HttpStatus.NOT_FOUND,
                details
        ));

    }

    @ExceptionHandler(MailSendException.class)
    public ResponseEntity<?> handleMailSendException(MailSendException ex) {
        Map<String, Object> details = new HashMap<>();


//        super("Request method '" + method + "' is not supported");
        details.put("message", ex.getMessage());
        details.put("error", "Exception While Sending The Email");
        return ResponseEntity.ok( ResponseUtil.buildResponse(
                "System configuration error",
                HttpStatus.NOT_FOUND,
                details
        ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        Map<String, Object> details = new HashMap<>();

        String fullMessage = ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage();

        // Generic pattern for MySQL Duplicate entry errors
        Pattern pattern = Pattern.compile("Duplicate entry '.*?' for key '.*?'", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(fullMessage);

        String userMessage;
        if (matcher.find()) {
            userMessage = matcher.group();
        } else {
            // fallback to default message
            userMessage = "Data integrity violation occurred.";
        }
//        super("Request method '" + method + "' is not supported");
        details.put("message", userMessage);
        details.put("error", "Error Handling The Database operation");
        return ResponseEntity.ok( ResponseUtil.buildResponse(
                "Database operation failed",
                HttpStatus.BAD_REQUEST,
                details
        ));
    }

//

    private Map<String, String> mapFieldError(FieldError fieldError) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("error", fieldError.getField());
        errorMap.put("message", fieldError.getDefaultMessage());
        errorMap.put("rejectedValue",
                fieldError.getRejectedValue() != null ?
                        fieldError.getRejectedValue().toString() : "null");
        return errorMap;
    }
}
