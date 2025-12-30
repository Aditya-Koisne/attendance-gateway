package com.example.gateway.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DeviceTypeValidator.class)
@Documented
public @interface ValidDeviceType {
    String message() default "Invalid device type";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

class DeviceTypeValidator implements ConstraintValidator<ValidDeviceType, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true;
        return value.matches("ESSL|HIKVISION|OTHER");
    }
}
