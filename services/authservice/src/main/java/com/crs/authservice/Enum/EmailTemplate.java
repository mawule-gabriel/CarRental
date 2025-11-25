package com.crs.authservice.Enum;


import lombok.Getter;

@Getter
public enum EmailTemplate {
    CONFIRM_ACCOUNT("Confirm_Account"),
    RESET_PASSWORD("Reset_Password"),
    EMPLOYEE("Employee")
    ;


    EmailTemplate(String  name) {
    }

}