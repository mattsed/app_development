package at.mci.userinterface;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import at.mci.userinterface.auth.SessionManager;
import at.mci.userinterface.auth.User;

/**
 * Placeholder start screen shown after login or "Als Gast fortfahren".
 * Will later be replaced by the real main screen of the app.
 */
public class HomeActivity extends AppCompatActivity {

    private static final String EXTRA_GUEST = "guest";
    private static final String EXTRA_MEMBER_NUMBER = "member_number";
    private static final String EXTRA_NAME = "name";
    private static final String EXTRA_EMAIL = "email";

    public static Intent forMember(Context context, User user) {
        return new Intent(context, HomeActivity.class)
                .putExtra(EXTRA_MEMBER_NUMBER, user.getMemberNumber())
                .putExtra(EXTRA_NAME, user.getName())
                .putExtra(EXTRA_EMAIL, user.getEmail());
    }

    public static Intent forGuest(Context context) {
        return new Intent(context, HomeActivity.class).putExtra(EXTRA_GUEST, true);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        // Insets go on the content only, so the background image still reaches behind the system bars.
        View content = findViewById(R.id.llHomeContent);
        int basePadding = content.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(basePadding + systemBars.left, basePadding + systemBars.top,
                    basePadding + systemBars.right, basePadding + systemBars.bottom);
            return insets;
        });

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvUserInfo = findViewById(R.id.tvUserInfo);
        Button btnLogout = findViewById(R.id.btnLogout);

        Intent intent = getIntent();
        if (intent.getBooleanExtra(EXTRA_GUEST, false)) {
            tvWelcome.setText(getString(R.string.home_welcome, getString(R.string.home_guest_name)));
            tvUserInfo.setText(R.string.home_guest_info);
            btnLogout.setText(R.string.btn_to_login);
        } else {
            tvWelcome.setText(getString(R.string.home_welcome, intent.getStringExtra(EXTRA_NAME)));
            tvUserInfo.setText(getString(R.string.home_member_info,
                    intent.getStringExtra(EXTRA_MEMBER_NUMBER), intent.getStringExtra(EXTRA_EMAIL)));
        }

        btnLogout.setOnClickListener(v -> logout());
    }

    private void logout() {
        new SessionManager(this).clear();
        Intent toLogin = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(toLogin);
        finish();
    }
}
