package at.mci.userinterface;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import at.mci.userinterface.auth.FakeAuthService;
import at.mci.userinterface.auth.LoginValidator;
import at.mci.userinterface.auth.SessionManager;
import at.mci.userinterface.auth.User;

/** Login screen: validates the input, logs in (fake for now) and opens the start screen. */
public class MainActivity extends AppCompatActivity {

    private final FakeAuthService authService = new FakeAuthService();
    private SessionManager sessionManager;

    private View rootView;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private CheckBox cbRememberMe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // "Angemeldet bleiben" was ticked last time: skip the login screen.
        sessionManager = new SessionManager(this);
        User savedUser = sessionManager.getSavedUser();
        if (savedUser != null) {
            openHome(HomeActivity.forMember(this, savedUser));
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        // Edge-to-edge ignores adjustResize, so the keyboard height is added as bottom padding:
        // that way the form can still be scrolled up to the "Anmelden" button while typing.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.svLoginContent), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                    Math.max(systemBars.bottom, keyboard.bottom));
            return insets;
        });

        rootView = findViewById(R.id.flLoginRoot);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGuest = findViewById(R.id.btnGuest);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvRegister = findViewById(R.id.tvRegister);

        // An error message disappears as soon as the user edits the field.
        etEmail.addTextChangedListener(new ClearErrorWatcher(tilEmail));
        etPassword.addTextChangedListener(new ClearErrorWatcher(tilPassword));

        // "Fertig" on the keyboard in the password field = tap "Anmelden".
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> attemptLogin());
        btnGuest.setOnClickListener(v -> openHome(HomeActivity.forGuest(this)));
        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
        tvRegister.setOnClickListener(v ->
                Snackbar.make(rootView, R.string.register_not_available, Snackbar.LENGTH_LONG).show());
    }

    private void attemptLogin() {
        hideKeyboard();
        String identifier = textOf(etEmail).trim();
        String password = textOf(etPassword);

        boolean inputValid = true;

        switch (LoginValidator.validateIdentifier(identifier)) {
            case EMPTY:
                tilEmail.setError(getString(R.string.error_identifier_empty));
                inputValid = false;
                break;
            case INVALID:
                tilEmail.setError(getString(R.string.error_identifier_invalid));
                inputValid = false;
                break;
            default:
                clearError(tilEmail);
        }

        switch (LoginValidator.validatePassword(password)) {
            case EMPTY:
                tilPassword.setError(getString(R.string.error_password_empty));
                inputValid = false;
                break;
            case INVALID:
                tilPassword.setError(getString(R.string.error_password_short,
                        LoginValidator.MIN_PASSWORD_LENGTH));
                inputValid = false;
                break;
            default:
                clearError(tilPassword);
        }

        if (!inputValid) {
            return;
        }

        User user = authService.login(identifier, password);
        if (user == null) {
            etPassword.setText(null);
            tilPassword.setError(getString(R.string.error_login_failed));
            etPassword.requestFocus();
            return;
        }

        if (cbRememberMe.isChecked()) {
            sessionManager.save(user);
        } else {
            sessionManager.clear();
        }
        openHome(HomeActivity.forMember(this, user));
    }

    private void showForgotPasswordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_forgot_password, null);
        TextInputLayout tilResetEmail = dialogView.findViewById(R.id.tilResetEmail);
        TextInputEditText etResetEmail = dialogView.findViewById(R.id.etResetEmail);
        etResetEmail.addTextChangedListener(new ClearErrorWatcher(tilResetEmail));

        // Take over the e-mail if one is already typed into the login form.
        String typed = textOf(etEmail).trim();
        if (LoginValidator.isEmail(typed)) {
            etResetEmail.setText(typed);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.forgot_password_title)
                .setView(dialogView)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_send, null)
                .create();

        // Own click handler, so the dialog stays open while the input is invalid.
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String email = textOf(etResetEmail).trim();
            if (!LoginValidator.isEmail(email)) {
                tilResetEmail.setError(getString(R.string.error_email_invalid));
                return;
            }
            dialog.dismiss();
            // FAKE: no e-mail is sent yet.
            Snackbar.make(rootView, getString(R.string.forgot_password_sent, email),
                    Snackbar.LENGTH_LONG).show();
        }));
        dialog.show();
    }

    /** Opens the start screen and removes the login screen from the back stack. */
    private void openHome(Intent intent) {
        startActivity(intent);
        finish();
    }

    private void hideKeyboard() {
        View focused = getCurrentFocus();
        if (focused != null) {
            InputMethodManager imm = getSystemService(InputMethodManager.class);
            imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        }
    }

    private static String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    private static void clearError(TextInputLayout layout) {
        layout.setError(null);
        layout.setErrorEnabled(false);
    }

    /** Removes the error of a field once its text changes. */
    private static final class ClearErrorWatcher implements TextWatcher {
        private final TextInputLayout layout;

        ClearErrorWatcher(TextInputLayout layout) {
            this.layout = layout;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (layout.getError() != null) {
                clearError(layout);
            }
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    }
}
