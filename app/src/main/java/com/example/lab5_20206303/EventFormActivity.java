package com.example.lab5_20206303;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.time.LocalDate;
import java.util.Calendar;

public class EventFormActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_ID = "event_id";
    public static final String EXTRA_PRESELECTED_YEAR = "extra_year";
    public static final String EXTRA_PRESELECTED_MONTH = "extra_month";
    public static final String EXTRA_PRESELECTED_DAY = "extra_day";
    public static final String EXTRA_FORCE_PICK_DATE = "extra_force_pick_date";

    private EditText nameInput;
    private TextView dateValue;
    private TextView timeValue;
    private CheckBox timeCheck;
    private Spinner periodicitySpinner;
    private Spinner leadSpinner;

    private EventStore eventStore;
    private Event event;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_form);

        eventStore = new EventStore(this);

        nameInput = findViewById(R.id.event_name_input);
        dateValue = findViewById(R.id.event_date_value);
        timeValue = findViewById(R.id.event_time_value);
        timeCheck = findViewById(R.id.event_time_check);
        periodicitySpinner = findViewById(R.id.periodicity_spinner);
        leadSpinner = findViewById(R.id.lead_spinner);

        setupSpinners();
        setupButtons();
        loadEventIfNeeded();
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> periodicityAdapter = ArrayAdapter.createFromResource(
                this, R.array.periodicity_options, android.R.layout.simple_spinner_item);
        periodicityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        periodicitySpinner.setAdapter(periodicityAdapter);

        ArrayAdapter<CharSequence> leadAdapter = ArrayAdapter.createFromResource(
                this, R.array.notification_lead_options, android.R.layout.simple_spinner_item);
        leadAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        leadSpinner.setAdapter(leadAdapter);
    }

    private void setupButtons() {
        Button dateButton = findViewById(R.id.pick_date_button);
        Button timeButton = findViewById(R.id.pick_time_button);
        Button saveButton = findViewById(R.id.save_event_button);
        Button cancelButton = findViewById(R.id.cancel_event_button);

        dateButton.setOnClickListener(v -> showDatePicker());
        timeButton.setOnClickListener(v -> showTimePicker());

        timeCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            timeButton.setEnabled(isChecked);
            if (!isChecked) {
                event.setHasTime(false);
                timeValue.setVisibility(View.GONE);
            } else {
                timeValue.setVisibility(View.VISIBLE);
                if (!event.hasTime()) {
                    updateTimeDisplay();
                    showTimePicker();
                } else {
                    updateTimeDisplay();
                }
            }
        });

        saveButton.setOnClickListener(v -> saveEvent());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void loadEventIfNeeded() {
        String eventId = getIntent().getStringExtra(EXTRA_EVENT_ID);
        if (eventId != null) {
            event = eventStore.getById(eventId);
        }
        if (event == null) {
            event = new Event();
            applyPreselectedDate();
            updateDateDisplay();
            updateTimeDisplay();
        } else {
            nameInput.setText(event.getName());
            timeCheck.setChecked(event.hasTime());
            periodicitySpinner.setSelection(event.isAnnual() ? 1 : 0);
            leadSpinner.setSelection(getLeadSpinnerPosition(event.getLeadDays()));
            updateDateDisplay();
            updateTimeDisplay();
        }
    }

    private void applyPreselectedDate() {
        int year = getIntent().getIntExtra(EXTRA_PRESELECTED_YEAR, 0);
        int month = getIntent().getIntExtra(EXTRA_PRESELECTED_MONTH, 0);
        int day = getIntent().getIntExtra(EXTRA_PRESELECTED_DAY, 0);
        if (year > 0 && month > 0 && day > 0) {
            event.setYear(year);
            event.setMonth(month);
            event.setDay(day);
        } else if (getIntent().getBooleanExtra(EXTRA_FORCE_PICK_DATE, false)) {
            dateValue.post(this::showDatePicker);
        }
    }

    private void updateDateDisplay() {
        if (event.getYear() == 0) {
            dateValue.setText(getString(R.string.date_placeholder));
            dateValue.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
        } else {
            dateValue.setText(event.getDisplayDate());
            dateValue.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            dateValue.setError(null);
        }
    }

    private void updateTimeDisplay() {
        if (!event.hasTime()) {
            timeValue.setText(getString(R.string.time_placeholder));
            timeValue.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            if (!timeCheck.isChecked()) {
                timeValue.setVisibility(View.GONE);
            }
        } else {
            timeValue.setText(event.getDisplayTime());
            timeValue.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            timeValue.setVisibility(View.VISIBLE);
        }
    }

    private void showDatePicker() {
        LocalDate today = LocalDate.now();
        int year = event.getYear() > 0 ? event.getYear() : today.getYear();
        int month = event.getMonth() > 0 ? event.getMonth() - 1 : today.getMonthValue() - 1;
        int day = event.getDay() > 0 ? event.getDay() : today.getDayOfMonth();

        DatePickerDialog dialog = new DatePickerDialog(this, (view, y, m, d) -> {
            event.setYear(y);
            event.setMonth(m + 1);
            event.setDay(d);
            updateDateDisplay();
        }, year, month, day);
        dialog.show();
    }

    private void showTimePicker() {
        Calendar now = Calendar.getInstance();
        int hour = event.getHour();
        int minute = event.getMinute();
        if (!event.hasTime()) {
            hour = now.get(Calendar.HOUR_OF_DAY);
            minute = now.get(Calendar.MINUTE);
        }

        TimePickerDialog dialog = new TimePickerDialog(this, (view, h, m) -> {
            event.setHour(h);
            event.setMinute(m);
            event.setHasTime(true);
            updateTimeDisplay();
        }, hour, minute, true);
        dialog.show();
    }

    private void saveEvent() {
        String name = nameInput.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            nameInput.setError(getString(R.string.error_required));
            return;
        }
        if (event.getYear() == 0) {
            dateValue.setError(getString(R.string.error_required));
            updateDateDisplay();
            return;
        }

        event.setName(name);
        event.setHasTime(timeCheck.isChecked());
        event.setPeriodicity(periodicitySpinner.getSelectedItemPosition() == 1
                ? Event.PERIODICITY_ANNUAL : Event.PERIODICITY_ONCE);
        event.setLeadDays(getLeadDaysFromSpinner(leadSpinner.getSelectedItemPosition()));

        Event existing = eventStore.getById(event.getId());
        if (existing != null) {
            AlarmScheduler.cancelEvent(this, existing);
        }

        eventStore.upsertEvent(event);
        AlarmScheduler.scheduleEvent(this, event);

        setResult(RESULT_OK);
        finish();
    }

    private int getLeadDaysFromSpinner(int position) {
        switch (position) {
            case 0:
                return 7;
            case 1:
                return 3;
            case 2:
                return 1;
            default:
                return 0;
        }
    }

    private int getLeadSpinnerPosition(int leadDays) {
        if (leadDays == 7) {
            return 0;
        }
        if (leadDays == 3) {
            return 1;
        }
        if (leadDays == 1) {
            return 2;
        }
        return 3;
    }
}
