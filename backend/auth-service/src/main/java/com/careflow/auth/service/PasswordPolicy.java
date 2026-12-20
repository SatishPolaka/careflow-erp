package com.careflow.auth.service;

import com.careflow.auth.common.exception.BusinessRuleException;

public class PasswordPolicy {
    public static void validate(String password) {
        if (password == null || password.length() < 8)
            throw new BusinessRuleException("Password must be at least 8 characters");
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit  = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit)
            throw new BusinessRuleException("Password must contain at least one letter and one digit");
    }
}