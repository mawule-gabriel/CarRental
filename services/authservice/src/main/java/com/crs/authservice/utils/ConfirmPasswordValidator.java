package com.crs.authservice.utils;

public class ConfirmPasswordValidator {

    public static boolean match(String firstParam, String secondParam) {
        return firstParam.equals(secondParam);
    }

}
