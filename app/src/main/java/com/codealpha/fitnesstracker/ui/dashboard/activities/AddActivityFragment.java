package com.codealpha.fitnesstracker.ui.dashboard.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.codealpha.fitnesstracker.R;
import com.codealpha.fitnesstracker.data.entity.FitnessActivity;
import com.codealpha.fitnesstracker.databinding.FragmentAddActivityBinding;
import com.codealpha.fitnesstracker.viewmodel.ActivityViewModel;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class AddActivityFragment extends Fragment {

    private static final String ARG_ACTIVITY_ID = "activityId";
    private static final long NEW_ACTIVITY_ID = -1L;
    private static final String STATE_SELECTED_DATE = "selectedDate";

    private FragmentAddActivityBinding binding;
    private ActivityViewModel activityViewModel;

    private final Calendar selectedDate =
            Calendar.getInstance();

    private long activityId = NEW_ACTIVITY_ID;
    private FitnessActivity editingActivity;
    private boolean formWasPopulated = false;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentAddActivityBinding.inflate(
                inflater,
                container,
                false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        activityViewModel = new ViewModelProvider(this)
                .get(ActivityViewModel.class);

        readNavigationArguments();
        setupActivityTypeDropdown();

        if (savedInstanceState != null) {
            selectedDate.setTimeInMillis(
                    savedInstanceState.getLong(
                            STATE_SELECTED_DATE,
                            selectedDate.getTimeInMillis()
                    )
            );
            formWasPopulated = true;
        }

        normalizeDate(selectedDate);
        updateDateButtonText();
        configureScreenMode();

        binding.buttonSelectDate.setOnClickListener(
                clickedView -> showDatePicker()
        );

        binding.buttonSaveActivity.setOnClickListener(
                clickedView -> saveOrUpdateActivity()
        );
    }

    private void readNavigationArguments() {

        Bundle arguments = getArguments();

        if (arguments != null) {
            activityId = arguments.getLong(
                    ARG_ACTIVITY_ID,
                    NEW_ACTIVITY_ID
            );
        }
    }

    private void setupActivityTypeDropdown() {

        String[] activityTypes = getResources()
                .getStringArray(R.array.activity_types);

        ArrayAdapter<String> dropdownAdapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_list_item_1,
                        activityTypes
                );

        binding.inputActivityType.setAdapter(
                dropdownAdapter
        );
    }

    private void configureScreenMode() {

        if (isEditMode()) {

            setToolbarTitle(R.string.edit_activity);
            binding.buttonSaveActivity.setText(
                    R.string.update_activity
            );

            loadActivityForEditing();

        } else {

            setToolbarTitle(R.string.add_new_activity);
            binding.buttonSaveActivity.setText(
                    R.string.save_activity
            );
        }
    }

    private boolean isEditMode() {
        return activityId != NEW_ACTIVITY_ID;
    }

    private void loadActivityForEditing() {

        activityViewModel
                .getActivityById(activityId)
                .observe(
                        getViewLifecycleOwner(),
                        activity -> {

                            if (activity == null) {
                                return;
                            }

                            editingActivity = activity;

                            if (!formWasPopulated) {
                                populateForm(activity);
                                formWasPopulated = true;
                            }
                        }
                );
    }

    private void populateForm(
            FitnessActivity activity
    ) {
        binding.inputActivityType.setText(
                activity.getActivityType(),
                false
        );

        binding.inputDuration.setText(
                String.valueOf(
                        activity.getDurationMinutes()
                )
        );

        binding.inputCalories.setText(
                String.valueOf(
                        activity.getCaloriesBurned()
                )
        );

        binding.inputSteps.setText(
                String.valueOf(activity.getSteps())
        );

        String notes = activity.getNotes();

        binding.inputNotes.setText(
                notes == null ? "" : notes
        );

        selectedDate.setTimeInMillis(
                activity.getActivityDate()
        );

        normalizeDate(selectedDate);
        updateDateButtonText();
    }

    private void showDatePicker() {
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointBackward.now())
                .build();

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.select_activity_date)
                .setSelection(toUtcSelection(selectedDate))
                .setCalendarConstraints(constraints)
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null) {
                return;
            }

            Calendar utcDate = Calendar.getInstance(
                    TimeZone.getTimeZone("UTC"),
                    Locale.getDefault()
            );
            utcDate.setTimeInMillis(selection);

            selectedDate.set(
                    utcDate.get(Calendar.YEAR),
                    utcDate.get(Calendar.MONTH),
                    utcDate.get(Calendar.DAY_OF_MONTH)
            );

            normalizeDate(selectedDate);
            updateDateButtonText();
        });

        datePicker.show(
                getParentFragmentManager(),
                "activity_date_picker"
        );
    }

    private long toUtcSelection(Calendar localDate) {
        Calendar utcDate = Calendar.getInstance(
                TimeZone.getTimeZone("UTC"),
                Locale.getDefault()
        );
        utcDate.clear();
        utcDate.set(
                localDate.get(Calendar.YEAR),
                localDate.get(Calendar.MONTH),
                localDate.get(Calendar.DAY_OF_MONTH)
        );
        return utcDate.getTimeInMillis();
    }

    private void normalizeDate(
            Calendar calendar
    ) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    private void updateDateButtonText() {
        DateFormat dateFormat = DateFormat.getDateInstance(
                DateFormat.MEDIUM,
                Locale.getDefault()
        );

        String formattedDate = dateFormat.format(selectedDate.getTime());

        binding.buttonSelectDate.setText(
                getString(R.string.selected_date_value, formattedDate)
        );
    }

    private void saveOrUpdateActivity() {

        clearErrors();

        String activityType = getInputText(
                binding.inputActivityType.getText()
        );

        String durationText = getInputText(
                binding.inputDuration.getText()
        );

        String caloriesText = getInputText(
                binding.inputCalories.getText()
        );

        String stepsText = getInputText(
                binding.inputSteps.getText()
        );

        String notes = getInputText(
                binding.inputNotes.getText()
        );

        if (TextUtils.isEmpty(activityType)) {

            binding.layoutActivityType.setError(
                    getString(
                            R.string.select_activity_error
                    )
            );

            return;
        }

        if (TextUtils.isEmpty(durationText)) {

            binding.layoutDuration.setError(
                    getString(R.string.duration_error)
            );

            return;
        }

        int duration;
        int calories;
        int steps;

        try {

            duration = Integer.parseInt(
                    durationText
            );

            calories = TextUtils.isEmpty(caloriesText)
                    ? 0
                    : Integer.parseInt(caloriesText);

            steps = TextUtils.isEmpty(stepsText)
                    ? 0
                    : Integer.parseInt(stepsText);

        } catch (NumberFormatException exception) {

            Toast.makeText(
                    requireContext(),
                    R.string.number_error,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (duration <= 0) {

            binding.layoutDuration.setError(
                    getString(R.string.duration_error)
            );

            return;
        }

        if (calories < 0) {

            binding.layoutCalories.setError(
                    getString(R.string.number_error)
            );

            return;
        }

        if (steps < 0) {

            binding.layoutSteps.setError(
                    getString(R.string.number_error)
            );

            return;
        }

        if (isEditMode()) {

            updateExistingActivity(
                    activityType,
                    duration,
                    calories,
                    steps,
                    notes
            );

        } else {

            insertNewActivity(
                    activityType,
                    duration,
                    calories,
                    steps,
                    notes
            );
        }
    }

    private void insertNewActivity(
            String activityType,
            int duration,
            int calories,
            int steps,
            String notes
    ) {
        FitnessActivity activity =
                new FitnessActivity(
                        activityType,
                        duration,
                        calories,
                        steps,
                        selectedDate.getTimeInMillis(),
                        TextUtils.isEmpty(notes)
                                ? null
                                : notes
                );

        activityViewModel.insert(activity);

        Toast.makeText(
                requireContext(),
                R.string.activity_saved,
                Toast.LENGTH_SHORT
        ).show();

        closeForm();
    }

    private void updateExistingActivity(
            String activityType,
            int duration,
            int calories,
            int steps,
            String notes
    ) {
        if (editingActivity == null) {

            Toast.makeText(
                    requireContext(),
                    R.string.activity_load_error,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        editingActivity.setActivityType(
                activityType
        );

        editingActivity.setDurationMinutes(
                duration
        );

        editingActivity.setCaloriesBurned(
                calories
        );

        editingActivity.setSteps(
                steps
        );

        editingActivity.setActivityDate(
                selectedDate.getTimeInMillis()
        );

        editingActivity.setNotes(
                TextUtils.isEmpty(notes)
                        ? null
                        : notes
        );

        activityViewModel.update(
                editingActivity
        );

        Toast.makeText(
                requireContext(),
                R.string.activity_updated,
                Toast.LENGTH_SHORT
        ).show();

        closeForm();
    }

    private void closeForm() {

        NavHostFragment
                .findNavController(this)
                .popBackStack();
    }

    private void clearErrors() {

        binding.layoutActivityType.setError(null);
        binding.layoutDuration.setError(null);
        binding.layoutCalories.setError(null);
        binding.layoutSteps.setError(null);
    }

    private String getInputText(
            CharSequence text
    ) {
        return text == null
                ? ""
                : text.toString().trim();
    }

    private void setToolbarTitle(
            int titleResource
    ) {
        AppCompatActivity activity =
                (AppCompatActivity) requireActivity();

        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setTitle(
                    titleResource
            );
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_SELECTED_DATE, selectedDate.getTimeInMillis());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}