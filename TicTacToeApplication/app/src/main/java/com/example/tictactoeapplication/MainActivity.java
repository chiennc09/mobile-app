package com.example.tictactoeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.tictactoeapplication.controller.GameFragment;
import com.example.tictactoeapplication.services.AuthService; // Import AuthService
import com.example.tictactoeapplication.models.User;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private AuthService authService; // Khai báo AuthService

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Khởi tạo AuthService
        authService = new AuthService(this);

        // Kiểm tra xem có cần điều hướng ngay lập tức (ví dụ: sau khi đăng nhập thành công)
        String navigateTo = getIntent().getStringExtra("navigate_to");

        if (savedInstanceState == null) {
            if ("logged_in_menu".equals(navigateTo)) {
                // Đến từ login thành công, chuyển thẳng đến Menu đã đăng nhập
                // LƯU Ý: Nếu MainActivity chỉ là container cho Fragment,
                // chúng ta sẽ kiểm tra logic đăng nhập tại đây và chuyển Activity nếu cần.

                // Giữ nguyên logic Fragment, nhưng nếu người dùng nhấn nút Chơi Ngay
                // họ sẽ gọi handlePlayNowClick() bên dưới.
                navigateTo(new MainMenuFragment(), false); // Giữ logic cũ nếu không muốn chuyển Activity

            } else if ("game_fragment".equals(navigateTo)) {
                // Xử lý navigation từ PreMatchActivity
                startGameFromIntent(getIntent());
            } else {
                // Khi mở app lần đầu → WelcomeFragment
                navigateTo(new WelcomeFragment(), false);
            }
        }
    }

    // --- PHƯƠNG THỨC QUAN TRỌNG: Xử lý nút "Chơi Ngay" (Play Now) ---
    // Các Fragment trong MainActivity nên gọi phương thức này khi nút "Chơi Ngay" được nhấn.
    public void handlePlayNowClick() {
        Log.d("MainActivity", "handlePlayNowClick called");
        Log.d("MainActivity", "AuthService isLoggedIn: " + authService.isLoggedIn());
        
        if (authService.isLoggedIn()) {
            // Đã đăng nhập: Chuyển đến màn hình Menu đã đăng nhập
            User currentUser = authService.getCurrentUser();
            Log.d("MainActivity", "Current user: " + currentUser);
            
            if (currentUser != null) {
                String username = currentUser.getUsername();
                Log.d("MainActivity", "Username: " + username);
                Intent intent = new Intent(this, LoggedInMenuActivity.class);
                intent.putExtra("USERNAME", username);
                startActivity(intent);
            } else {
                Log.e("MainActivity", "Current user is null despite isLoggedIn = true");
                // Force to login
                Intent intent = new Intent(this, LoginActivity.class);
                intent.putExtra("from_game_request", true);
                startActivity(intent);
            }
        } else {
            // Chưa đăng nhập: Chuyển đến màn hình Đăng nhập
            Log.d("MainActivity", "User not logged in, redirecting to login");
            Intent intent = new Intent(this, LoginActivity.class);
            // Thêm cờ để LoginActivity biết rằng yêu cầu này đến từ "Chơi Ngay"
            intent.putExtra("from_game_request", true);
            startActivity(intent);
        }
    }


    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        // Handle new intent
        String navigateTo = intent.getStringExtra("navigate_to");

        if ("logged_in_menu".equals(navigateTo)) {
            // Sau khi đăng nhập thành công, chuyển đến Activity mới thay vì Fragment
            // Do đó, logic này có thể không cần thiết nếu LoginActivity đã chuyển Activity.
            // Nếu vẫn cần logic điều hướng Fragment, giữ nguyên ở đây.
            navigateTo(new MainMenuFragment(), false);
        } else if ("game_fragment".equals(navigateTo)) {
            // Xử lý navigation từ PreMatchActivity
            startGameFromIntent(intent);
        }
    }

    private void startGameFromIntent(Intent intent) {
        int mapSize = intent.getIntExtra("MAP_SIZE", 3);
        String xoMode = intent.getStringExtra("XO_MODE");
        String gameMode = intent.getStringExtra("GAME_MODE");
        boolean vsComputer = intent.getBooleanExtra("VS_COMPUTER", false);
        int difficulty = intent.getIntExtra("DIFFICULTY", 1);
        String parentActivity = intent.getStringExtra("PARENT_ACTIVITY");

        Bundle bundle = new Bundle();
        bundle.putInt("MAP_SIZE", mapSize);
        bundle.putString("XO_MODE", xoMode != null ? xoMode : "basic");
        bundle.putString("GAME_MODE", gameMode != null ? gameMode : "friends");
        bundle.putBoolean("VS_COMPUTER", vsComputer);
        if (vsComputer) {
            bundle.putInt("DIFFICULTY", difficulty);
        }
        if (parentActivity != null) {
            bundle.putString("PARENT_ACTIVITY", parentActivity);
        }

        GameFragment gameFragment = new GameFragment();
        gameFragment.setArguments(bundle);
        navigateTo(gameFragment, true);
    }

    // Điều hướng chung
    public void navigateTo(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }

    // Chuyển tới MainMenu
    public void navigateToMainMenu() {
        navigateTo(new MainMenuFragment(), true);
    }

    // Chuyển tới GameFragment
    public void navigateToGame() {
        navigateTo(new GameFragment(), true);
    }

    @Override
    public void onBackPressed() {
        // Nếu còn fragment trong backstack → pop
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            // Nếu không còn gì → thoát app
            super.onBackPressed();
        }
    }
}
