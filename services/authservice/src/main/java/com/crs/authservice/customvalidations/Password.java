package com.crs.authservice.customvalidations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;
    @Documented
    @Constraint(validatedBy = PasswordValidatorImpl.class)
    @Target({ElementType.METHOD,ElementType.ANNOTATION_TYPE,
    ElementType.PARAMETER,ElementType.CONSTRUCTOR,ElementType.TYPE_USE})
    @Retention(RetentionPolicy.RUNTIME)


public @interface Password {

        String message ()
                default "Invalid Password: Password does not meet complexity requirements.";


        Class<?>[] groups() default {};

Class<? extends Payload> [] payload () default {};

String regexp() default  "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,20}$";

}
