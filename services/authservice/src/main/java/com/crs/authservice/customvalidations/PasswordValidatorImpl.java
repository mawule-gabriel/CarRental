package com.crs.authservice.customvalidations;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;
public class PasswordValidatorImpl  implements ConstraintValidator<Password,String> {
    private  Pattern pattern;
    @Override
    public void initialize(Password constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
        String regex= constraintAnnotation.regexp();
         pattern = Pattern.compile(regex);
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {

        if (password==null) {
            return  true;
        }
        return pattern.matcher(password).matches();
    }
}

