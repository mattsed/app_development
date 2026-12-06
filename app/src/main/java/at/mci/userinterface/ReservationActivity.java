package at.mci.userinterface;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import at.mci.userinterface.reservation.FakeReservationService;
import at.mci.userinterface.reservation.PriceCalculator;
import at.mci.userinterface.reservation.Reservation;
import at.mci.userinterface.reservation.ReservationValidator;
import at.mci.userinterface.reservation.ReservationValidator.Error;
import at.mci.userinterface.reservation.ReservationValidator.Field;

/**
 * Hut reservation for the Matratzenlager with three choices: period, number of people and the
 * responsible person. Free places and the total price update live; sending is fake.
 * Members get the member price and are filled in as responsible person.
 */
public class ReservationActivity extends AppCompatActivity {

    private static final String EXTRA_NAME = "name";
    private static final String EXTRA_EMAIL = "email";
    private static final String EXTRA_MEMBER = "member";

    private static final String STATE_ARRIVAL = "arrival";
    private static final String STATE_DEPARTURE = "departure";
    private static final String STATE_GUESTS = "guests";

    private static final String TAG_DATE_PICKER = "date_picker";

    private static final DateTimeFormatter SHORT_DATE =
            DateTimeFormatter.ofPattern("EE, dd.MM.", Locale.GERMAN);
    private static final DateTimeFormatter FULL_DATE =
            DateTimeFormatter.ofPattern("EE, dd.MM.yyyy", Locale.GERMAN);

    private final FakeReservationService reservationService = new FakeReservationService();

    private boolean isMember;
    private LocalDate arrival;
    private LocalDate departure;
    private int guests = 2;

    private TextInputLayout tilDates;
    private TextInputEditText etDates;
    private TextView tvAvailability;
    private TextView tvGuestCount;
    private MaterialButton btnGuestsMinus;
    private MaterialButton btnGuestsPlus;
    private TextInputLayout tilResName;
    private TextInputEditText etResName;
    private TextInputLayout tilResEmail;
    private TextInputEditText etResEmail;
    private TextView tvTotalPrice;
    private TextView tvTotalDetails;

    public static Intent forMember(Context context, String name, String email) {
        return new Intent(context, ReservationActivity.class)
                .putExtra(EXTRA_MEMBER, true)
                .putExtra(EXTRA_NAME, name)
                .putExtra(EXTRA_EMAIL, email);
    }

    public static Intent forGuest(Context context) {
        return new Intent(context, ReservationActivity.class).putExtra(EXTRA_MEMBER, false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reservation);
        applyInsets();

        isMember = getIntent().getBooleanExtra(EXTRA_MEMBER, false);
        bindViews();

        MaterialToolbar toolbar = findViewById(R.id.tbReservation);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        TextView tvPriceHint = findViewById(R.id.tvPriceHint);
        tvPriceHint.setText(isMember
                ? getString(R.string.price_hint_member, PriceCalculator.MEMBER_PRICE)
                : getString(R.string.price_hint_guest, PriceCalculator.GUEST_PRICE, PriceCalculator.MEMBER_PRICE));

        // 1) Period: the field is not typeable, a tap (or the calendar icon) opens the picker.
        etDates.setOnClickListener(v -> showDatePicker());
        tilDates.setEndIconOnClickListener(v -> showDatePicker());

        // 2) Number of people
        ((TextView) findViewById(R.id.tvGuestsHint)).setText(
                getString(R.string.guests_hint, ReservationValidator.MAX_GUESTS));
        btnGuestsMinus.setOnClickListener(v -> changeGuests(-1));
        btnGuestsPlus.setOnClickListener(v -> changeGuests(+1));

        // 3) Responsible person: members are filled in from their account
        if (savedInstanceState == null && isMember) {
            etResName.setText(getIntent().getStringExtra(EXTRA_NAME));
            etResEmail.setText(getIntent().getStringExtra(EXTRA_EMAIL));
        }
        FormUtils.clearErrorOnEdit(etResName, tilResName);
        FormUtils.clearErrorOnEdit(etResEmail, tilResEmail);
        etResEmail.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptReservation();
                return true;
            }
            return false;
        });

        Button btnSend = findViewById(R.id.btnSendReservation);
        btnSend.setOnClickListener(v -> attemptReservation());

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        }
        // A picker that survived a rotation lost its listener: attach it again.
        @SuppressWarnings("unchecked")
        MaterialDatePicker<Pair<Long, Long>> openPicker = (MaterialDatePicker<Pair<Long, Long>>)
                getSupportFragmentManager().findFragmentByTag(TAG_DATE_PICKER);
        if (openPicker != null) {
            openPicker.addOnPositiveButtonClickListener(this::onDatesPicked);
        }

        changeGuests(0);
        showDates();
    }

    private void bindViews() {
        tilDates = findViewById(R.id.tilDates);
        etDates = findViewById(R.id.etDates);
        tvAvailability = findViewById(R.id.tvAvailability);
        tvGuestCount = findViewById(R.id.tvGuestCount);
        btnGuestsMinus = findViewById(R.id.btnGuestsMinus);
        btnGuestsPlus = findViewById(R.id.btnGuestsPlus);
        tilResName = findViewById(R.id.tilResName);
        etResName = findViewById(R.id.etResName);
        tilResEmail = findViewById(R.id.tilResEmail);
        etResEmail = findViewById(R.id.etResEmail);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvTotalDetails = findViewById(R.id.tvTotalDetails);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (arrival != null && departure != null) {
            outState.putLong(STATE_ARRIVAL, arrival.toEpochDay());
            outState.putLong(STATE_DEPARTURE, departure.toEpochDay());
        }
        outState.putInt(STATE_GUESTS, guests);
    }

    private void restoreState(Bundle state) {
        if (state.containsKey(STATE_ARRIVAL)) {
            arrival = LocalDate.ofEpochDay(state.getLong(STATE_ARRIVAL));
            departure = LocalDate.ofEpochDay(state.getLong(STATE_DEPARTURE));
        }
        guests = state.getInt(STATE_GUESTS, guests);
    }

    // ----- 1) Period -----

    private void showDatePicker() {
        if (getSupportFragmentManager().findFragmentByTag(TAG_DATE_PICKER) != null) {
            return; // already open (double tap)
        }
        long today = MaterialDatePicker.todayInUtcMilliseconds();
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setStart(today)
                .setValidator(DateValidatorPointForward.from(today))
                .build();

        MaterialDatePicker.Builder<Pair<Long, Long>> builder = MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText(R.string.reservation_pick_dates)
                .setCalendarConstraints(constraints);
        if (arrival != null && departure != null) {
            builder.setSelection(new Pair<>(toUtcMillis(arrival), toUtcMillis(departure)));
        }
        MaterialDatePicker<Pair<Long, Long>> picker = builder.build();
        picker.addOnPositiveButtonClickListener(this::onDatesPicked);
        picker.show(getSupportFragmentManager(), TAG_DATE_PICKER);
    }

    private void onDatesPicked(Pair<Long, Long> selection) {
        if (selection == null || selection.first == null || selection.second == null) {
            return;
        }
        arrival = fromUtcMillis(selection.first);
        departure = fromUtcMillis(selection.second);
        FormUtils.clearError(tilDates);
        showDates();

        // Report wrong ranges right away, not only when sending.
        Error error = ReservationValidator.validate(arrival, departure, guests, "x", "x@x.at",
                LocalDate.now()).get(Field.DATES);
        if (error != null) {
            tilDates.setError(dateErrorMessage(error));
        }
    }

    private void showDates() {
        if (arrival == null || departure == null) {
            etDates.setText(null);
        } else {
            etDates.setText(formatRange(arrival, departure));
        }
        updateSummary();
    }

    private String formatRange(LocalDate from, LocalDate to) {
        return getString(R.string.date_range, from.format(SHORT_DATE), to.format(FULL_DATE));
    }

    private static long toUtcMillis(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    private static LocalDate fromUtcMillis(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate();
    }

    // ----- 2) Number of people -----

    private void changeGuests(int delta) {
        guests = Math.max(ReservationValidator.MIN_GUESTS,
                Math.min(ReservationValidator.MAX_GUESTS, guests + delta));
        tvGuestCount.setText(String.valueOf(guests));
        btnGuestsMinus.setEnabled(guests > ReservationValidator.MIN_GUESTS);
        btnGuestsPlus.setEnabled(guests < ReservationValidator.MAX_GUESTS);
        updateSummary();
    }

    // ----- Live summary: free places and total price -----

    private void updateSummary() {
        int nights = PriceCalculator.nights(arrival, departure);
        if (nights == 0) {
            tvAvailability.setVisibility(View.GONE);
            tvTotalPrice.setText(R.string.price_none);
            tvTotalDetails.setText(R.string.total_details_no_dates);
            return;
        }

        int free = reservationService.freePlaces(arrival, departure);
        tvAvailability.setVisibility(View.VISIBLE);
        if (free == 0) {
            tvAvailability.setText(R.string.availability_full);
        } else if (free < guests) {
            tvAvailability.setText(getResources().getQuantityString(R.plurals.free_places_too_few, free, free));
        } else {
            tvAvailability.setText(getResources().getQuantityString(R.plurals.free_places, free, free));
        }
        tvAvailability.setTextColor(ContextCompat.getColor(this,
                free >= guests ? R.color.forest_dark : R.color.alpenrose_dark));
        // "Not enough places" from the last send attempt is gone once the choice fits.
        if (free >= guests && getString(R.string.error_not_enough_places).equals(tilDates.getError())) {
            FormUtils.clearError(tilDates);
        }

        int total = PriceCalculator.total(isMember, guests, nights);
        tvTotalPrice.setText(getString(R.string.price_euro, total));
        tvTotalDetails.setText(getString(R.string.total_details,
                getResources().getQuantityString(R.plurals.nights, nights, nights),
                getResources().getQuantityString(R.plurals.persons, guests, guests)));
    }

    // ----- Sending -----

    private void attemptReservation() {
        FormUtils.hideKeyboard(this);
        FormUtils.clearError(tilDates);
        FormUtils.clearError(tilResName);
        FormUtils.clearError(tilResEmail);

        String name = FormUtils.textOf(etResName);
        String email = FormUtils.textOf(etResEmail);
        Map<Field, Error> errors = ReservationValidator.validate(arrival, departure, guests,
                name, email, LocalDate.now());

        Error dateError = errors.get(Field.DATES);
        if (dateError != null) {
            tilDates.setError(dateErrorMessage(dateError));
        }
        Error nameError = errors.get(Field.NAME);
        if (nameError != null) {
            tilResName.setError(nameError == Error.EMPTY
                    ? getString(R.string.error_full_name_empty)
                    : getString(R.string.error_name_short, ReservationValidator.MIN_NAME_LENGTH));
        }
        Error emailError = errors.get(Field.EMAIL);
        if (emailError != null) {
            tilResEmail.setError(getString(emailError == Error.EMPTY
                    ? R.string.error_email_empty : R.string.error_email_invalid));
        }
        if (!errors.isEmpty()) {
            scrollTo(errors.containsKey(Field.DATES) ? R.id.cvDates : R.id.cvResponsible);
            return;
        }

        Reservation reservation = reservationService.book(arrival, departure, guests, isMember, name, email);
        if (reservation == null) {
            tilDates.setError(getString(R.string.error_not_enough_places));
            scrollTo(R.id.cvDates);
            return;
        }
        showConfirmation(reservation);
    }

    private String dateErrorMessage(Error error) {
        switch (error) {
            case IN_PAST:
                return getString(R.string.error_dates_in_past);
            case NOT_IN_ORDER:
                return getString(R.string.error_dates_order);
            case TOO_LONG:
                return getString(R.string.error_dates_too_long, ReservationValidator.MAX_NIGHTS);
            default:
                return getString(R.string.error_dates_empty);
        }
    }

    private void scrollTo(int sectionId) {
        ScrollView scrollView = findViewById(R.id.svReservation);
        View section = findViewById(sectionId);
        scrollView.post(() -> scrollView.smoothScrollTo(0, section.getTop()));
    }

    private void showConfirmation(Reservation r) {
        String dates = formatRange(r.getArrival(), r.getDeparture()) + " · "
                + getResources().getQuantityString(R.plurals.nights, r.getNights(), r.getNights());
        String persons = getResources().getQuantityString(R.plurals.persons, r.getGuests(), r.getGuests());

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.reservation_success_title)
                .setMessage(getString(R.string.reservation_success_message, r.getNumber(), dates, persons,
                        r.getResponsibleName(), getString(R.string.price_euro, r.getTotalPrice()),
                        r.getResponsibleEmail()))
                .setCancelable(false)
                .setPositiveButton(R.string.btn_back_to_home, (dialog, which) -> finish())
                .show();
    }

    // ----- Insets -----

    /** Status bar above the toolbar; navigation bar or keyboard below the bottom bar. */
    private void applyInsets() {
        View toolbar = findViewById(R.id.tbReservation);
        View bottomBar = findViewById(R.id.llReservationBottom);
        int bottomPadding = bottomBar.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.llReservationRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            toolbar.setPadding(bars.left, bars.top, bars.right, 0);
            // With the keyboard open the whole screen shrinks; otherwise only the bar grows.
            v.setPadding(0, 0, 0, ime.bottom);
            bottomBar.setPadding(bottomBar.getPaddingLeft(), bottomBar.getPaddingTop(),
                    bottomBar.getPaddingRight(), bottomPadding + (ime.bottom > 0 ? 0 : bars.bottom));
            return insets;
        });
    }
}
