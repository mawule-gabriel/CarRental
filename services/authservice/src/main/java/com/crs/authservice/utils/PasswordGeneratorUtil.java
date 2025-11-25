package com.crs.authservice.utils;

import org.passay.*;
import org.passay.CharacterData;

import java.util.ArrayList;
import java.util.List;

public class PasswordGeneratorUtil {

    public static String generatePassword() {

        PasswordGenerator passwordGenerator = new PasswordGenerator();
        CharacterData lowercaseChars = EnglishCharacterData.LowerCase;
        CharacterRule lowerCaseRule = new CharacterRule(lowercaseChars);
        lowerCaseRule.setNumberOfCharacters(2);

        CharacterData uppercaseChars = EnglishCharacterData.UpperCase;
        CharacterRule upperCaseRule = new CharacterRule(uppercaseChars);
        lowerCaseRule.setNumberOfCharacters(2);


        CharacterData digitChars = EnglishCharacterData.UpperCase;
        CharacterRule digitRule = new CharacterRule(uppercaseChars);
        lowerCaseRule.setNumberOfCharacters(2);


        CharacterData specialsChars = new CharacterData() {
            @Override
            public String getErrorCode() {
                return "character not allowed";
            }

            @Override
            public String getCharacters() {
                return "!@#$^&*()_+";
            }
        };

        CharacterRule specialCharsRule = new CharacterRule(specialsChars);
        specialCharsRule.setNumberOfCharacters(2);

        List<Rule> rules = new ArrayList<>();
        rules.add(lowerCaseRule);
        rules.add(upperCaseRule);
        rules.add(specialCharsRule);
        rules.add(digitRule);


        return passwordGenerator.
                generatePassword(10, rules);
    }


}
