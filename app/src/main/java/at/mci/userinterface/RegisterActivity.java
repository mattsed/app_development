package at.mci.userinterface;

import static at.mci.userinterface.FormUtils.clearError;
import static at.mci.userinterface.FormUtils.clearErrorOnEdit;
import static at.mci.userinterface.FormUtils.textOf;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Map;

import at.mci.userinterface.auth.FakeAuthService;
import at.mci.userinterface.auth.LoginValidator;
import at.mci.userinterface.auth.RegistrationValidator;
import at.mci.userinterface.auth.RegistrationValidator.Field;
import at.mci.userinterface.auth.User;

/**
 * Registration screen: validates the form, creates the member account (fake for now)
 * and opens the start screen as the new member.
 */
public class RegisterActivity extends AppCompatActivity {

    private final FakeAuthService authService = new FakeAuthService();

    private TextInputLayout tilFirstName;
    private TextInputLayout tilLastName;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputLayout tilPasswordRepeat;
    private TextInputEditText etFirstName;
    private TextInputEditText etLastName;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etPasswordRepeat;
    private CheckBox cbPrivacy;
    private TextView tvPrivacyError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        FormUtils.applyFormInsets(findViewById(R.id.svRegisterContent));

        tilFirstName = findViewById(R.id.tilFirstName);
        tilLastName = findViewById(R.id.tilLastName);
        tilEmail = findViewById(R.id.tilRegisterEmail);
        tilPassword = findViewById(R.id.tilRegisterPassword);
        tilPasswordRepeat = findViewById(R.id.tilPasswordRepeat);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etRegisterEmail);
        etPassword = findViewById(R.id.etRegisterPassword);
        etPasswordRepeat = findViewById(R.id.etPasswordRepeat);
        cbPrivacy = findViewById(R.id.cbPrivacy);
        tvPrivacyError = findViewById(R.id.tvPrivacyError);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvToLogin = findViewById(R.id.tvToLogin);

        tilPassword.setHelperText(getString(R.string.helper_password, LoginValidator.MIN_PASSWORD_LENGTH));

        clearErrorOnEdit(etFirstName, tilFirstName);
        clearErrorOnEdit(etLastName, tilLastName);
        clearErrorOnEdit(etEmail, tilEmail);
        clearErrorOnEdit(etPasswordRepeat, tilPasswordRepeat);
        // The password field shows its helper text again once the error is gone.
        clearErrorOnEdit(etPassword, tilPassword);
        cbPrivacy.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                tvPrivacyError.setVisibility(View.GONE);
            }
        });

        // "Fertig" on the keyboard in the last field = tap "Registrieren".
        etPasswordRepeat.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister();
                return true;
            }
            return false;
        });

        btnRegister.setOnClickListener(v -> attemptRegister());
        // The login screen is still open underneath: closing this screen returns to it.
        tvToLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        FormUtils.hideKeyboard(this);
        String firstName = textOf(etFirstName);
        String lastName = textOf(etLastName);
        String email = textOf(etEmail).trim();
        String password = textOf(etPassword);

        Map<Field, RegistrationValidator.Error> errors = RegistrationValidator.validate(
                firstName, lastName, email, password, textOf(etPasswordRepeat), cbPrivacy.isChecked());

        // E-mail is formally fine, but already in use.
        if (!errors.containsKey(Field.EMAIL) && authService.isEmailRegistered(email)) {
            tilEmail.setError(getString(R.string.error_email_taken));
        } else {
            showError(tilEmail, errors.get(Field.EMAIL), Field.EMAIL);
        }
        showError(tilFirstName, errors.get(Field.FIRST_NAME), Field.FIRST_NAME);
        showError(tilLastName, errors.get(Field.LAST_NAME), Field.LAST_NAME);
        showError(tilPassword, errors.get(Field.PASSWORD), Field.PASSWORD);
        showError(tilPasswordRepeat, errors.get(Field.PASSWORD_REPEAT), Field.PASSWORD_REPEAT);
        tvPrivacyError.setVisibility(errors.containsKey(Field.TERMS) ? View.VISIBLE : View.GONE);

        if (!errors.isEmpty() || tilEmail.getError() != null) {
            return;
        }

        User user = authService.register(firstName, lastName, email, password);
        if (user == null) { // registered in the meantime
            tilEmail.setError(getString(R.string.error_email_taken));
            return;
        }

        Toast.makeText(this, getString(R.string.register_success, user.getMemberNumber()),
                Toast.LENGTH_LONG).show();
        // Start fresh: neither login nor registration should be reachable with "Back".
        Intent home = HomeActivity.forMember(this, user)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(home);
        finish();
    }

    private void showError(TextInputLayout layout, RegistrationValidator.Error error, Field field) {
        if (error == null) {
            clearError(layout);
        } else {
            layout.setError(messageFor(field, error));
        }
    }

    private String messageFor(Field field, RegistrationValidator.Error error) {
        switch (field) {
            case FIRST_NAME:
                return error == RegistrationValidator.Error.EMPTY
                        ? getString(R.string.error_first_name_empty)
                        : getString(R.string.error_name_short, RegistrationValidator.MIN_NAME_LENGTH);
            case LAST_NAME:
                return error == RegistrationValidator.Error.EMPTY
                        ? getString(R.string.error_last_name_empty)
                        : getString(R.string.error_name_short, RegistrationValidator.MIN_NAME_LENGTH);
            case EMAIL:
                return error == RegistrationValidator.Error.EMPTY
                        ? getString(R.string.error_email_empty)
                        : getString(R.string.error_email_invalid);
            case PASSWORD:
                return error == RegistrationValidator.Error.EMPTY
                        ? getString(R.string.error_password_empty)
                        : getString(R.string.error_password_too_short, LoginValidator.MIN_PASSWORD_LENGTH);
            case PASSWORD_REPEAT:
                return error == RegistrationValidator.Error.EMPTY
                        ? getString(R.string.error_password_repeat_empty)
                        : getString(R.string.error_password_mismatch);
            default:
                return getString(R.string.error_privacy_not_accepted);
        }
    }
}
