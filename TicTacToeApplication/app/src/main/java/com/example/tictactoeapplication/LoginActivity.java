package com.example.tictactoeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tictactoeapplication.models.AuthResponse;
import com.example.tictactoeapplication.models.LoginRequest;
import com.example.tictactoeapplication.models.User;
import com.example.tictactoeapplication.services.AuthService;
import com.example.tictactoeapplication.utils.AuthDebugUtils;
import com.example.tictactoeapplication.utils.ValidationUtils;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    private EditText editTextUsername;
    private EditText editTextPassword;
    private Button btnLogin;
    private TextView textRegisterLink;
    private TextView textForgotPassword;
    private ImageView btnBack;
    private AuthService authService;
    private boolean isFromGameRequest = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize AuthService
        authService = new AuthService(this);

        // Check if this is from game request
        isFromGameRequest = getIntent().getBooleanExtra("from_game_request", false);

        // ----------------------------------------------------------------------
        // CẬP NHẬT LOGIC: Nếu đã đăng nhập, chuyển đến LoggedInMenuActivity
        // ----------------------------------------------------------------------
        if (authService.isLoggedIn()) {
            String loggedInUsername = authService.getCurrentUser().getUsername();

            // Chuyển thẳng đến màn hình menu sau khi đăng nhập
            Intent intent = new Intent(LoginActivity.this, LoggedInMenuActivity.class);
            intent.putExtra("USERNAME", loggedInUsername);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // ----------------------------------------------------------------------
        // CẬP NHẬT LOGIC: Nếu là yêu cầu "Chơi Ngay" và chưa đăng nhập, thông báo.
        // ----------------------------------------------------------------------
        if (isFromGameRequest) {
            Toast.makeText(this, "Vui lòng đăng nhập để chơi!", Toast.LENGTH_LONG).show();
            // Giữ nguyên ở màn hình đăng nhập để người dùng đăng nhập
        }

        initViews();
        setupClickListeners();

        // Pre-fill username if coming from register
        String registeredUsername = getIntent().getStringExtra("registered_username");
        if (registeredUsername != null && !registeredUsername.isEmpty()) {
            editTextUsername.setText(registeredUsername);
            editTextPassword.requestFocus();
        }
    }

    private void initViews() {
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        btnLogin = findViewById(R.id.btnLogin);
        textRegisterLink = findViewById(R.id.textRegisterLink);
        textForgotPassword = findViewById(R.id.textForgotPassword);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> {
            performLogin();
        });

        // Long press for testing navigation
        btnLogin.setOnLongClickListener(v -> {
            Toast.makeText(this, "🧪 Test Toast - Navigating to LoggedInMenuActivity", Toast.LENGTH_SHORT).show();

            new android.os.Handler().postDelayed(() -> {
                Intent intent = new Intent(LoginActivity.this, LoggedInMenuActivity.class);
                intent.putExtra("USERNAME", "TestUser"); // Mock username
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }, 1500);

            return true;
        });

        textRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish(); // Để khi back ở Register không quay lại Login
        });

        textForgotPassword.setOnClickListener(v -> {
            // TODO: Implement forgot password functionality
            Toast.makeText(this, "Chức năng quên mật khẩu sẽ được cập nhật sớm", Toast.LENGTH_SHORT).show();
        });

        btnBack.setOnClickListener(v -> finish());

        // Double tap back button for debug
        btnBack.setOnLongClickListener(v -> {
            AuthDebugUtils.logNetworkConfig();
            AuthDebugUtils.testDirectNavigation(this);
            return true;
        });
    }

    private void performLogin() {
        String usernameOrEmail = editTextUsername.getText().toString().trim();
        String password = editTextPassword.getText().toString();

        // Test bypass for debugging
        if ("test".equals(usernameOrEmail)) {
            Toast.makeText(this, "🧪 Test Mode: Bypassing API", Toast.LENGTH_SHORT).show();

            // Mock successful login
            new android.os.Handler().postDelayed(() -> {
                Toast.makeText(LoginActivity.this, "✅ Test Login Successful!", Toast.LENGTH_LONG).show();

                // CREATE MOCK AUTH RESPONSE AND SAVE TO SHARED PREFERENCES
                AuthResponse mockAuthResponse = new AuthResponse();
                mockAuthResponse.setToken("mock_jwt_token_for_test_user");
                
                User mockUser = new User();
                mockUser.setId("test_user_id");
                mockUser.setUsername("TestUser");
                mockUser.setDisplayName("Test User");
                mockUser.setEmail("test@example.com");
                mockAuthResponse.setUser(mockUser);
                
                // Save auth data to SharedPreferences
                authService.saveAuthDataPublic(mockAuthResponse);
                
                Log.d(TAG, "Test mode - Token saved: " + authService.getToken());
                Log.d(TAG, "Test mode - IsLoggedIn: " + authService.isLoggedIn());

                new android.os.Handler().postDelayed(() -> {
                    // ----------------------------------------------------------------------
                    // CẬP NHẬT LOGIC: Chuyển đến LoggedInMenuActivity sau khi login thành công
                    // ----------------------------------------------------------------------
                    Intent intent = new Intent(LoginActivity.this, LoggedInMenuActivity.class);
                    intent.putExtra("USERNAME", "TestUser"); // Mock username
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }, 1500);
            }, 500);
            return;
        }

        // Validate input
        ValidationUtils.ValidationResult usernameResult = ValidationUtils.validateUsernameOrEmail(usernameOrEmail);
        if (!usernameResult.isValid()) {
            editTextUsername.setError(usernameResult.getErrorMessage());
            editTextUsername.requestFocus();
            return;
        }

        ValidationUtils.ValidationResult passwordResult = ValidationUtils.validatePassword(password);
        if (!passwordResult.isValid()) {
            editTextPassword.setError(passwordResult.getErrorMessage());
            editTextPassword.requestFocus();
            return;
        }

        // Clear any previous errors
        editTextUsername.setError(null);
        editTextPassword.setError(null);

        // Show loading state
        setLoadingState(true);

        // Create login request
        LoginRequest loginRequest = new LoginRequest(usernameOrEmail, password);

        // Perform login
        authService.login(loginRequest, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(AuthResponse response) {
                runOnUiThread(() -> {
                    setLoadingState(false);

                    try {
                        // Validate response
                        if (response == null) {
                            Toast.makeText(LoginActivity.this, "❌ Lỗi: Không nhận được phản hồi", Toast.LENGTH_LONG).show();
                            return;
                        }

                        if (response.getUser() == null) {
                            Toast.makeText(LoginActivity.this, "❌ Lỗi: Thông tin người dùng không hợp lệ", Toast.LENGTH_LONG).show();
                            return;
                        }

                        String displayName = response.getUser().getDisplayName();
                        String username = response.getUser().getUsername(); // Lấy username thật

                        if (displayName == null || displayName.trim().isEmpty()) {
                            displayName = username;
                        }

                        if (displayName == null || displayName.trim().isEmpty()) {
                            displayName = "User";
                        }

                        // Debug: Check if token is saved after login
                        Log.d(TAG, "Login success - Token saved: " + authService.getToken());
                        Log.d(TAG, "Login success - IsLoggedIn: " + authService.isLoggedIn());
                        Log.d(TAG, "Login success - Username: " + username);

                        // Show success toast
                        String welcomeMessage = "✅ Đăng nhập thành công! Chào mừng " + displayName + "!";
                        Toast.makeText(LoginActivity.this, welcomeMessage, Toast.LENGTH_LONG).show();

                        // Navigate after delay
                        new android.os.Handler().postDelayed(() -> {
                            // Double check before navigation
                            Log.d(TAG, "Before navigation - Token: " + authService.getToken());
                            Log.d(TAG, "Before navigation - IsLoggedIn: " + authService.isLoggedIn());
                            
                            // ----------------------------------------------------------------------
                            // CẬP NHẬT LOGIC: Chuyển đến LoggedInMenuActivity sau khi login thành công
                            // ----------------------------------------------------------------------
                            Intent intent = new Intent(LoginActivity.this, LoggedInMenuActivity.class);
                            intent.putExtra("USERNAME", username); // Truyền username thật
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        }, 1500);

                    } catch (Exception e) {
                        Log.e(TAG, "Error in login success callback: " + e.getMessage());
                        Toast.makeText(LoginActivity.this, "❌ Lỗi xử lý đăng nhập: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    setLoadingState(false);

                    // Show error toast
                    Toast.makeText(LoginActivity.this, "❌ Đăng nhập thất bại: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setLoadingState(boolean isLoading) {
        btnLogin.setEnabled(!isLoading);
        btnLogin.setText(isLoading ? "Đang đăng nhập..." : "🔐 Đăng nhập");
        editTextUsername.setEnabled(!isLoading);
        editTextPassword.setEnabled(!isLoading);
    }
}
