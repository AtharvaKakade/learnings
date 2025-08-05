package com.edsom.vastralok.validation;

import jakarta.validation.Constraint;
import com.edsom.vastralok.validation.PasswordValidator;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = PasswordValidator.class)
public @interface ValidatePassword {
    String message() default "Please enter a correct password";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
