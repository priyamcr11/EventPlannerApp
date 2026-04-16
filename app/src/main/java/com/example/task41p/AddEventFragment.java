package com.example.task41p;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.google.android.material.snackbar.Snackbar;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEventFragment extends Fragment{
    private EditText etTitle, etLocation;
    private Spinner spinnerCategory;
    private Button btnPickDate, btnSave;
    private TextView tvSelectedDate;

    private Calendar selectedDateTime = null;
    private EventViewModel eventViewModel;
    private int editEventId = -1; // -1 means we are adding a new event

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    private final String[] categories = {"Work", "Social", "Travel", "Personal", "Other"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_event, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etTitle        = view.findViewById(R.id.et_title);
        etLocation     = view.findViewById(R.id.et_location);
        spinnerCategory = view.findViewById(R.id.spinner_category);
        btnPickDate    = view.findViewById(R.id.btn_pick_date);
        btnSave        = view.findViewById(R.id.btn_save);
        tvSelectedDate = view.findViewById(R.id.tv_selected_date);

        // Set up the category spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        eventViewModel = new ViewModelProvider(requireActivity()).get(EventViewModel.class);

        // If an eventId was passed in, load that event for editing
        if (getArguments() != null && getArguments().containsKey("eventId")) {
            editEventId = getArguments().getInt("eventId");
            if (editEventId != -1) {
                loadEventForEditing(editEventId);
            }
        }

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveEvent(view));
    }

    private void showDatePicker() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (datePicker, year, month, dayOfMonth) -> {
                    // Store the picked date, then ask for a time
                    selectedDateTime = Calendar.getInstance();
                    selectedDateTime.set(year, month, dayOfMonth);
                    showTimePicker();
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        );
        // Prevent picking a date in the past
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void showTimePicker() {
        Calendar now = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                requireContext(),
                (timePicker, hour, minute) -> {
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hour);
                    selectedDateTime.set(Calendar.MINUTE, minute);
                    tvSelectedDate.setText(dateFormat.format(selectedDateTime.getTime()));
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true // 24-hour format
        );
        dialog.show();
    }

    private void saveEvent(View view) {
        String title    = etTitle.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        // Validation: title must not be empty
        if (title.isEmpty()) {
            Snackbar.make(view, "Title cannot be empty", Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Validation: a date must be selected
        if (selectedDateTime == null) {
            Snackbar.make(view, "Please select a date and time", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (selectedDateTime.getTimeInMillis() < System.currentTimeMillis()) {
            Snackbar.make(view, "Past dates are not allowed", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (editEventId == -1) {
            // --- Create new event ---
            Event event = new Event(title, category, location, selectedDateTime.getTimeInMillis());
            eventViewModel.insert(event);
            Snackbar.make(view, "Event saved!", Snackbar.LENGTH_SHORT).show();
        } else {
            // --- Update existing event ---
            Event event = new Event(title, category, location, selectedDateTime.getTimeInMillis());
            event.setId(editEventId);
            eventViewModel.update(event);
            Snackbar.make(view, "Event updated!", Snackbar.LENGTH_SHORT).show();
        }

        // Go back to the event list
        Navigation.findNavController(view)
                .navigate(R.id.action_addEventFragment_to_eventListFragment);
    }

    private void loadEventForEditing(int eventId) {
        eventViewModel.getEventById(eventId, event -> {
            if (event != null && isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    etTitle.setText(event.getTitle());
                    etLocation.setText(event.getLocation());

                    // Set the spinner to the correct category
                    for (int i = 0; i < categories.length; i++) {
                        if (categories[i].equals(event.getCategory())) {
                            spinnerCategory.setSelection(i);
                            break;
                        }
                    }

                    // Restore the selected date/time
                    selectedDateTime = Calendar.getInstance();
                    selectedDateTime.setTimeInMillis(event.getDateTime());
                    tvSelectedDate.setText(dateFormat.format(selectedDateTime.getTime()));

                    btnSave.setText("Update Event");
                });
            }
        });
    }
}
