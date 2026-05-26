package com.example.lab5_20206303;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EventStore eventStore;
    private EventAdapter eventAdapter;
    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private final List<TextView> dayCells = new ArrayList<>();
    private TextView monthLabel;
    private TextView filterLabel;
    private TextView emptyState;
    private GridLayout calendarGrid;

    private final ActivityResultLauncher<Intent> eventFormLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    reloadEvents();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        eventStore = new EventStore(this);
        NotificationHelper.createChannels(this);
        requestNotificationsPermissionIfNeeded();

        RecyclerView eventsList = findViewById(R.id.events_list);
        eventsList.setLayoutManager(new LinearLayoutManager(this));
        eventAdapter = new EventAdapter(new ArrayList<>(), event -> {
            AlarmScheduler.cancelEvent(this, event);
            eventStore.deleteEvent(event.getId());
            reloadEvents();
        }, event -> {
            Intent intent = new Intent(this, EventFormActivity.class);
            intent.putExtra(EventFormActivity.EXTRA_EVENT_ID, event.getId());
            eventFormLauncher.launch(intent);
        });
        eventsList.setAdapter(eventAdapter);

        monthLabel = findViewById(R.id.month_label);
        filterLabel = findViewById(R.id.filter_label);
        emptyState = findViewById(R.id.empty_state);
        calendarGrid = findViewById(R.id.calendar_grid);

        setupDayHeaders();
        setupCalendarControls();

        selectedDate = null;
        currentMonth = YearMonth.now();
        buildCalendar(currentMonth);

        Button addButton = findViewById(R.id.add_event_button);
        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, EventFormActivity.class);
            if (selectedDate != null) {
                intent.putExtra(EventFormActivity.EXTRA_PRESELECTED_YEAR, selectedDate.getYear());
                intent.putExtra(EventFormActivity.EXTRA_PRESELECTED_MONTH, selectedDate.getMonthValue());
                intent.putExtra(EventFormActivity.EXTRA_PRESELECTED_DAY, selectedDate.getDayOfMonth());
            } else {
                intent.putExtra(EventFormActivity.EXTRA_FORCE_PICK_DATE, true);
            }
            eventFormLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadEvents();
    }

    private void requestNotificationsPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1001);
            }
        }
    }

    private void setupCalendarControls() {
        Button prevButton = findViewById(R.id.prev_month_button);
        Button nextButton = findViewById(R.id.next_month_button);

        prevButton.setOnClickListener(v -> {
            currentMonth = currentMonth.minusMonths(1);
            buildCalendar(currentMonth);
        });

        nextButton.setOnClickListener(v -> {
            currentMonth = currentMonth.plusMonths(1);
            buildCalendar(currentMonth);
        });
    }

    private void setupDayHeaders() {
        GridLayout header = findViewById(R.id.calendar_header);
        header.removeAllViews();
        DayOfWeek firstDay = DayOfWeek.MONDAY;
        for (int i = 0; i < 7; i++) {
            DayOfWeek day = firstDay.plus(i);
            TextView label = (TextView) getLayoutInflater().inflate(R.layout.calendar_day_label, header, false);
            label.setText(day.getDisplayName(TextStyle.SHORT, new Locale("es")));
            header.addView(label);
        }
    }

    private void buildCalendar(YearMonth month) {
        monthLabel.setText(month.getMonth().getDisplayName(TextStyle.FULL, new Locale("es"))
                + " " + month.getYear());

        calendarGrid.removeAllViews();
        dayCells.clear();

        LocalDate firstOfMonth = month.atDay(1);
        int startOffset = (firstOfMonth.getDayOfWeek().getValue() + 6) % 7;
        int totalCells = 42;

        for (int i = 0; i < totalCells; i++) {
            TextView dayCell = (TextView) getLayoutInflater().inflate(R.layout.calendar_day_cell, calendarGrid, false);
            int dayNumber = i - startOffset + 1;
            if (dayNumber < 1 || dayNumber > month.lengthOfMonth()) {
                dayCell.setText(" ");
                dayCell.setEnabled(false);
                dayCell.setAlpha(0.3f);
            } else {
                dayCell.setText(String.valueOf(dayNumber));
                dayCell.setEnabled(true);
                int finalDayNumber = dayNumber;
                dayCell.setOnClickListener(v -> {
                    selectedDate = month.atDay(finalDayNumber);
                    updateSelection();
                    reloadEvents();
                });
            }
            dayCells.add(dayCell);
            calendarGrid.addView(dayCell);
        }

        markEventDays();
        updateSelection();
    }

    private void updateSelection() {
        for (TextView cell : dayCells) {
            Object hasEventTag = cell.getTag();
            boolean hasEvent = hasEventTag instanceof Boolean && (Boolean) hasEventTag;
            if (hasEvent) {
                cell.setTextColor(ContextCompat.getColor(this, R.color.white));
            } else {
                cell.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            }
        }

        if (selectedDate != null && YearMonth.from(selectedDate).equals(currentMonth)) {
            int dayIndex = selectedDate.getDayOfMonth() - 1;
            LocalDate firstOfMonth = currentMonth.atDay(1);
            int startOffset = (firstOfMonth.getDayOfWeek().getValue() + 6) % 7;
            int cellIndex = startOffset + dayIndex;
            if (cellIndex >= 0 && cellIndex < dayCells.size()) {
                TextView selectedCell = dayCells.get(cellIndex);
                Object hasEventTag = selectedCell.getTag();
                boolean hasEvent = hasEventTag instanceof Boolean && (Boolean) hasEventTag;
                if (!hasEvent) {
                    selectedCell.setBackgroundResource(R.drawable.circle_selected);
                }
                selectedCell.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            }
        }
    }

    private void reloadEvents() {
        List<Event> events = eventStore.getAllEvents();
        List<Event> filtered = filterEventsFromDate(events, selectedDate);
        eventAdapter.updateItems(filtered);

        emptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        if (selectedDate != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", new Locale("es"));
            filterLabel.setText(getString(R.string.events_from, selectedDate.format(formatter)));
        } else {
            filterLabel.setText(getString(R.string.events_default));
        }

        markEventDays();
        updateSelection();
    }

    private void markEventDays() {
        List<Event> events = eventStore.getAllEvents();
        LocalDate firstOfMonth = currentMonth.atDay(1);
        int startOffset = (firstOfMonth.getDayOfWeek().getValue() + 6) % 7;

        for (int i = 0; i < dayCells.size(); i++) {
            TextView cell = dayCells.get(i);
            cell.setBackgroundResource(0);
            cell.setTag(Boolean.FALSE);
            int dayNumber = i - startOffset + 1;
            if (dayNumber >= 1 && dayNumber <= currentMonth.lengthOfMonth()) {
                boolean hasAnnual = false;
                boolean hasOnce = false;
                for (Event event : events) {
                    if (event.matchesMonthDay(currentMonth.getMonthValue(), dayNumber)) {
                        if (event.isAnnual()) {
                            hasAnnual = true;
                        } else if (event.getYear() == currentMonth.getYear()) {
                            hasOnce = true;
                        }
                    }
                }
                if (hasAnnual) {
                    cell.setBackgroundResource(R.drawable.circle_annual);
                    cell.setTag(Boolean.TRUE);
                } else if (hasOnce) {
                    cell.setBackgroundResource(R.drawable.circle_once);
                    cell.setTag(Boolean.TRUE);
                }
            }
        }
    }

    private List<Event> filterEventsFromDate(List<Event> events, LocalDate fromDate) {
        if (fromDate == null) {
            return events;
        }

        List<Event> filtered = new ArrayList<>();
        for (Event event : events) {
            if (event.getNextOccurrenceDate().compareTo(fromDate) >= 0) {
                filtered.add(event);
            }
        }
        filtered.sort((a, b) -> a.getNextOccurrenceDateTime().compareTo(b.getNextOccurrenceDateTime()));
        return filtered;
    }
}