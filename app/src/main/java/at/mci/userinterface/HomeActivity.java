package at.mci.userinterface;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.IdRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;

import at.mci.userinterface.auth.SessionManager;
import at.mci.userinterface.auth.User;

/**
 * Start screen of the hut, shown after login, registration or "Als Gast fortfahren".
 * Hüttenreservierung opens its screen; the other buttons only show a "kommt bald" hint.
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
        // The photo reaches behind the status bar, so its icons must be white.
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        applyInsets();

        boolean isGuest = getIntent().getBooleanExtra(EXTRA_GUEST, false);

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        String name = isGuest ? getString(R.string.home_guest_name) : firstName(getIntent().getStringExtra(EXTRA_NAME));
        tvGreeting.setText(getString(R.string.home_greeting, name));

        ImageButton btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setContentDescription(getString(isGuest ? R.string.btn_to_login : R.string.btn_logout));
        btnLogout.setOnClickListener(v -> logout());

        setUpTile(R.id.tileClimbing, R.drawable.ic_carabiner, R.string.tile_climbing_title,
                R.string.tile_climbing_subtitle, R.color.rock_light, R.color.rock_dark);
        setUpTile(R.id.tileHiking, R.drawable.ic_hiking_boot, R.string.tile_hiking_title,
                R.string.tile_hiking_subtitle, R.color.forest_light, R.color.forest_dark);
        setUpTile(R.id.tileReservation, R.drawable.ic_bed, R.string.tile_reservation_title,
                R.string.tile_reservation_subtitle, R.color.wood_light, R.color.wood_dark)
                .setOnClickListener(v -> startActivity(isGuest
                        ? ReservationActivity.forGuest(this)
                        : ReservationActivity.forMember(this, getIntent().getStringExtra(EXTRA_NAME),
                                getIntent().getStringExtra(EXTRA_EMAIL))));
        setUpTile(R.id.tileInfo, R.drawable.ic_hut, R.string.tile_info_title,
                R.string.tile_info_subtitle, R.color.lake_light, R.color.lake_dark);
        setUpTile(R.id.tileDonate, R.drawable.ic_heart, R.string.tile_donate_title,
                R.string.tile_donate_subtitle, R.color.alpenrose_light, R.color.alpenrose_dark);
    }

    /**
     * Fills one of the five included tiles with its icon, texts and natural colour pair.
     * By default a tap shows "kommt bald"; tiles with a screen replace the click listener.
     */
    private View setUpTile(@IdRes int tileId, @DrawableRes int icon, @StringRes int title,
                           @StringRes int subtitle, @ColorRes int lightColor, @ColorRes int darkColor) {
        View tile = findViewById(tileId);
        ImageView ivIcon = tile.findViewById(R.id.ivTileIcon);
        ivIcon.setImageResource(icon);
        ivIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, darkColor)));
        tile.findViewById(R.id.flTileIcon).setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, lightColor)));
        ((TextView) tile.findViewById(R.id.tvTileTitle)).setText(title);
        ((TextView) tile.findViewById(R.id.tvTileSubtitle)).setText(subtitle);

        // No function yet: just tell the user what is coming.
        tile.setOnClickListener(v -> Snackbar.make(v,
                getString(R.string.home_coming_soon, getString(title)), Snackbar.LENGTH_SHORT).show());
        return tile;
    }

    /** Status bar above the logout button, navigation bar below the last tile. */
    private void applyInsets() {
        View btnLogout = findViewById(R.id.btnLogout);
        View sheet = findViewById(R.id.llHomeSheet);
        int logoutMarginTop = ((ViewGroup.MarginLayoutParams) btnLogout.getLayoutParams()).topMargin;
        int sheetPaddingBottom = sheet.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.svHome), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) btnLogout.getLayoutParams();
            lp.topMargin = logoutMarginTop + bars.top;
            btnLogout.setLayoutParams(lp);
            sheet.setPadding(sheet.getPaddingLeft(), sheet.getPaddingTop(),
                    sheet.getPaddingRight(), sheetPaddingBottom + bars.bottom);
            return insets;
        });
    }

    private static String firstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        return fullName.trim().split("\\s+")[0];
    }

    private void logout() {
        new SessionManager(this).clear();
        Intent toLogin = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(toLogin);
        finish();
    }
}
