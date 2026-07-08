package com.example.tictactoeapplication.utils;

import android.text.TextUtils;
import android.util.Patterns;

public class ValidationUtils {
    
    public static class ValidationResult {
        private boolean isValid;
        private String errorMessage;
        
        public ValidationResult(boolean isValid, String errorMessage) {
            this.isValid = isValid;
            this.errorMessage = errorMessage;
        }
        
        public boolean isValid() {
            return isValid;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }

    public static ValidationResult validateEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return new ValidationResult(false, "Email không được để trống");
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return new ValidationResult(false, "Định dạng email không hợp lệ");
        }
        return new ValidationResult(true, null);
    }

    public static ValidationResult validateUsername(String username) {
        if (TextUtils.isEmpty(username)) {
            return new ValidationResult(false, "Tên đăng nhập không được để trống");
        }
        if (username.length() < 3) {
            return new ValidationResult(false, "Tên đăng nhập phải có ít nhất 3 ký tự");
        }
        if (username.length() > 20) {
            return new ValidationResult(false, "Tên đăng nhập không được vượt quá 20 ký tự");
        }
        if (!username.matches("^[a-zA-Z0-9._-]+$")) {
            return new ValidationResult(false, "Tên đăng nhập chỉ được chứa chữ cái, số, dấu chấm, gạch dưới và gạch ngang");
        }
        return new ValidationResult(true, null);
    }

    public static ValidationResult validatePassword(String password) {
        if (TextUtils.isEmpty(password)) {
            return new ValidationResult(false, "Mật khẩu không được để trống");
        }
        if (password.length() < 6) {
            return new ValidationResult(false, "Mật khẩu phải có ít nhất 6 ký tự");
        }
        if (password.length() > 100) {
            return new ValidationResult(false, "Mật khẩu không được vượt quá 100 ký tự");
        }
        return new ValidationResult(true, null);
    }

    public static ValidationResult validateDisplayName(String displayName) {
        if (TextUtils.isEmpty(displayName)) {
            return new ValidationResult(false, "Họ và tên không được để trống");
        }
        if (displayName.trim().length() < 2) {
            return new ValidationResult(false, "Họ và tên phải có ít nhất 2 ký tự");
        }
        if (displayName.length() > 50) {
            return new ValidationResult(false, "Họ và tên không được vượt quá 50 ký tự");
        }
        return new ValidationResult(true, null);
    }

    public static ValidationResult validatePasswordConfirm(String password, String confirmPassword) {
        if (TextUtils.isEmpty(confirmPassword)) {
            return new ValidationResult(false, "Vui lòng xác nhận mật khẩu");
        }
        if (!password.equals(confirmPassword)) {
            return new ValidationResult(false, "Mật khẩu xác nhận không khớp");
        }
        return new ValidationResult(true, null);
    }

    public static ValidationResult validateUsernameOrEmail(String usernameOrEmail) {
        if (TextUtils.isEmpty(usernameOrEmail)) {
            return new ValidationResult(false, "Tên đăng nhập hoặc email không được để trống");
        }
        
        // Check if it looks like an email
        if (usernameOrEmail.contains("@")) {
            return validateEmail(usernameOrEmail);
        } else {
            return validateUsername(usernameOrEmail);
        }
    }
}