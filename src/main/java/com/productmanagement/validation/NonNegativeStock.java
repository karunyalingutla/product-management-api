package com.productmanagement.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NonNegativeStockValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NonNegativeStock {

    String message() default "Stock quantity must be zero or greater";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
