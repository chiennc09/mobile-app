package com.example.tictactoeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tictactoeapplication.models.AuthResponse;
import com.example.tictactoeapplication.models.RegisterRequest;
import com.example.tictactoeapplication.services.AuthService;
import com.example.tictactoeapplication.utils.ValidationUtils;

public class RegisterActivity extends AppCompatActivity {
    private EditText editTextFullName;
    private EditText editTextUsernameRegister;
    private EditText editTextEmailRegister;
    private EditText editTextPasswordRegister;
    private EditText editTextConfirmPassword;
    private CheckBox checkBoxTerms;
    private Button btnRegister;
    private TextView textLoginLink;
    private ImageView btnBackRegister;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize AuthService
        authService = new AuthService(this);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        editTextFullName = findViewById(R.id.editTextFullName);
        editTextUsernameRegister = findViewById(R.id.editTextUsernameRegister);
        editTextEmailRegister = findViewById(R.id.editTextEmailRegister);
        editTextPasswordRegister = findViewById(R.id.editTextPasswordRegister);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        checkBoxTerms = findViewById(R.id.checkBoxTerms);
        btnRegister = findViewById(R.id.btnRegister);
        textLoginLink = findViewById(R.id.textLoginLink);
        btnBackRegister = findViewById(R.id.btnBackRegister);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> performRegister());

        textLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Để khi back không quay lại Register
        });

        btnBackRegister.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void performRegister() {
        String fullName = editTextFullName.getText().toString().trim();
        String username = editTextUsernameRegister.getText().toString().trim();
        String email = editTextEmailRegister.getText().toString().trim();
        String password = editTextPasswordRegister.getText().toString();
        String confirmPassword = editTextConfirmPassword.getText().toString();
        boolean termsAccepted = checkBoxTerms.isChecked();

        // Validate inputs
        ValidationUtils.ValidationResult fullNameResult = ValidationUtils.validateDisplayName(fullName);
        if (!fullNameResult.isValid()) {
            editTextFullName.setError(fullNameResult.getErrorMessage());
            editTextFullName.requestFocus();
            return;
        }

        ValidationUtils.ValidationResult usernameResult = ValidationUtils.validateUsername(username);
        if (!usernameResult.isValid()) {
            editTextUsernameRegister.setError(usernameResult.getErrorMessage());
            editTextUsernameRegister.requestFocus();
            return;
        }

        ValidationUtils.ValidationResult emailResult = ValidationUtils.validateEmail(email);
        if (!emailResult.isValid()) {
            editTextEmailRegister.setError(emailResult.getErrorMessage());
            editTextEmailRegister.requestFocus();
            return;
        }

        ValidationUtils.ValidationResult passwordResult = ValidationUtils.validatePassword(password);
        if (!passwordResult.isValid()) {
            editTextPasswordRegister.setError(passwordResult.getErrorMessage());
            editTextPasswordRegister.requestFocus();
            return;
        }

        ValidationUtils.ValidationResult confirmPasswordResult = ValidationUtils.validatePasswordConfirm(password, confirmPassword);
        if (!confirmPasswordResult.isValid()) {
            editTextConfirmPassword.setError(confirmPasswordResult.getErrorMessage());
            editTextConfirmPassword.requestFocus();
            return;
        }

        if (!termsAccepted) {
            Toast.makeText(this, "Bạn phải đồng ý với điều khoản sử dụng để đăng ký", Toast.LENGTH_LONG).show();
            return;
        }

        // Clear any previous errors
        clearErrors();

        // Show loading state
        setLoadingState(true);

        // Create register request
        RegisterRequest registerRequest = new RegisterRequest(username, email, password, fullName);

        // Call API
        authService.register(registerRequest, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(AuthResponse response) {
                setLoadingState(false);
                
                if (response.isSuccess()) {
                    // Check if API returns token (auto-login after register)
                    if (response.getToken() != null && !response.getToken().isEmpty()) {
                        // Auto-login thành công, chuyển thẳng đến pre_match
                        Toast.makeText(RegisterActivity.this, "✅ Đăng ký thành công! Chào mừng " + response.getUser().getDisplayName(), Toast.LENGTH_SHORT).show();
                        
                        new android.os.Handler().postDelayed(() -> {
                            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                            intent.putExtra("navigate_to", "pre_match");
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        }, 1500);
                    } else {
                        // Cần đăng nhập manual, chuyển đến LoginActivity
                        Toast.makeText(RegisterActivity.this, "✅ Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
                        
                        new android.os.Handler().postDelayed(() -> {
                            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                            intent.putExtra("registered_username", username);
                            startActivity(intent);
                            finish();
                        }, 1500);
                    }
                    
                } else {
                    String errorMessage = response.getMessage();
                    if (errorMessage == null || errorMessage.isEmpty()) {
                        errorMessage = response.getError();
                    }
                    if (errorMessage == null || errorMessage.isEmpty()) {
                        errorMessage = "Đăng ký thất bại";
                    }
                    Toast.makeText(RegisterActivity.this, "❌ " + errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(String error) {
                setLoadingState(false);
                Toast.makeText(RegisterActivity.this, "❌ " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearErrors() {
        editTextFullName.setError(null);
        editTextUsernameRegister.setError(null);
        editTextEmailRegister.setError(null);
        editTextPasswordRegister.setError(null);
        editTextConfirmPassword.setError(null);
    }

    private void setLoadingState(boolean isLoading) {
        btnRegister.setEnabled(!isLoading);
        btnRegister.setText(isLoading ? "Đang đăng ký..." : "📝 Đăng ký ngay");
        editTextFullName.setEnabled(!isLoading);
        editTextUsernameRegister.setEnabled(!isLoading);
        editTextEmailRegister.setEnabled(!isLoading);
        editTextPasswordRegister.setEnabled(!isLoading);
        editTextConfirmPassword.setEnabled(!isLoading);
        checkBoxTerms.setEnabled(!isLoading);
    }
}
