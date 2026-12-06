package at.mci.userinterface;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Small helpers shared by the form screens (login, registration). */
final class FormUtils {

    private FormUtils() {
    }

    static String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    static void clearError(TextInputLayout layout) {
        layout.setError(null);
        layout.setErrorEnabled(false);
    }

    /** Removes the error of a field as soon as the user edits it. */
    static void clearErrorOnEdit(TextInputEditText editText, TextInputLayout layout) {
        editText.addTextChangedListener(new TextWatcher() {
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
        });
    }

    static void hideKeyboard(Activity activity) {
        View focused = activity.getCurrentFocus();
        if (focused != null) {
            InputMethodManager imm = activity.getSystemService(InputMethodManager.class);
            imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        }
    }

    /**
     * Pads a scrollable form by the system bars and the keyboard. Edge-to-edge ignores
     * adjustResize, so without this the lower fields and buttons would hide behind the keyboard.
     */
    static void applyFormInsets(View scrollView) {
        ViewCompat.setOnApplyWindowInsetsListener(scrollView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                    Math.max(systemBars.bottom, keyboard.bottom));
            return insets;
        });
    }
}
