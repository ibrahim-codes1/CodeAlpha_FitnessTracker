package com.codealpha.fitnesstracker.ui.dashboard.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.codealpha.fitnesstracker.R;
import com.codealpha.fitnesstracker.adapter.FitnessActivityAdapter;
import com.codealpha.fitnesstracker.data.entity.FitnessActivity;
import com.codealpha.fitnesstracker.databinding.FragmentActivitiesBinding;
import com.codealpha.fitnesstracker.viewmodel.ActivityViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ActivitiesFragment extends Fragment {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_TODAY = 1;
    private static final int FILTER_LAST_SEVEN_DAYS = 2;

    private FragmentActivitiesBinding binding;
    private FitnessActivityAdapter adapter;
    private ActivityViewModel activityViewModel;

    private final List<FitnessActivity> allActivities =
            new ArrayList<>();

    private int selectedFilter = FILTER_ALL;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentActivitiesBinding.inflate(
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

        setupRecyclerView();
        setupFilters();
        setupViewModel();

        binding.buttonAddActivity.setOnClickListener(
                clickedView -> openAddActivityScreen()
        );
    }

    private void setupRecyclerView() {

        adapter = new FitnessActivityAdapter(
                new FitnessActivityAdapter.OnActivityActionListener() {

                    @Override
                    public void onEditClick(
                            FitnessActivity activity
                    ) {
                        openEditActivityScreen(activity);
                    }

                    @Override
                    public void onDeleteClick(
                            FitnessActivity activity
                    ) {
                        showDeleteConfirmation(activity);
                    }
                }
        );

        binding.recyclerActivities.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        binding.recyclerActivities.setHasFixedSize(true);
        binding.recyclerActivities.setAdapter(adapter);
    }

    private void setupFilters() {

        binding.chipGroupFilters.setOnCheckedStateChangeListener(
                (group, checkedIds) -> {

                    if (checkedIds.isEmpty()) {
                        selectedFilter = FILTER_ALL;
                    } else {

                        int checkedId = checkedIds.get(0);

                        if (checkedId == R.id.chipToday) {
                            selectedFilter = FILTER_TODAY;

                        } else if (checkedId == R.id.chipWeek) {
                            selectedFilter =
                                    FILTER_LAST_SEVEN_DAYS;

                        } else {
                            selectedFilter = FILTER_ALL;
                        }
                    }

                    applySelectedFilter();
                }
        );
    }

    private void setupViewModel() {

        activityViewModel = new ViewModelProvider(this)
                .get(ActivityViewModel.class);

        activityViewModel.getAllActivities().observe(
                getViewLifecycleOwner(),
                activities -> {

                    allActivities.clear();

                    if (activities != null) {
                        allActivities.addAll(activities);
                    }

                    applySelectedFilter();
                }
        );
    }

    private void applySelectedFilter() {

        List<FitnessActivity> filteredActivities =
                new ArrayList<>();

        long todayStart = getTodayStart();
        long lastSevenDaysStart = getLastSevenDaysStart();

        for (FitnessActivity activity : allActivities) {

            long activityDate =
                    activity.getActivityDate();

            if (selectedFilter == FILTER_TODAY) {

                if (activityDate >= todayStart) {
                    filteredActivities.add(activity);
                }

            } else if (
                    selectedFilter
                            == FILTER_LAST_SEVEN_DAYS
            ) {

                if (activityDate >= lastSevenDaysStart) {
                    filteredActivities.add(activity);
                }

            } else {
                filteredActivities.add(activity);
            }
        }

        adapter.setActivities(filteredActivities);
        updateEmptyState(filteredActivities);
    }

    private void updateEmptyState(
            List<FitnessActivity> activities
    ) {
        boolean isEmpty =
                activities == null || activities.isEmpty();

        binding.textEmptyActivities.setVisibility(
                isEmpty ? View.VISIBLE : View.GONE
        );

        binding.recyclerActivities.setVisibility(
                isEmpty ? View.GONE : View.VISIBLE
        );

        if (isEmpty) {

            if (selectedFilter == FILTER_ALL) {

                binding.textEmptyTitle.setText(
                        R.string.no_activities
                );

                binding.textEmptyMessage.setText(
                        R.string.no_activities_message
                );

            } else {

                binding.textEmptyTitle.setText(
                        R.string.no_activities
                );

                binding.textEmptyMessage.setText(
                        R.string.no_filtered_activities
                );
            }
        }
    }

    private long getTodayStart() {

        Calendar calendar = Calendar.getInstance();
        normalizeCalendar(calendar);

        return calendar.getTimeInMillis();
    }

    private long getLastSevenDaysStart() {

        Calendar calendar = Calendar.getInstance();

        calendar.add(
                Calendar.DAY_OF_YEAR,
                -6
        );

        normalizeCalendar(calendar);

        return calendar.getTimeInMillis();
    }

    private void normalizeCalendar(
            Calendar calendar
    ) {
        calendar.set(
                Calendar.HOUR_OF_DAY,
                0
        );

        calendar.set(
                Calendar.MINUTE,
                0
        );

        calendar.set(
                Calendar.SECOND,
                0
        );

        calendar.set(
                Calendar.MILLISECOND,
                0
        );
    }

    private void openAddActivityScreen() {

        Bundle arguments = new Bundle();

        arguments.putLong(
                "activityId",
                -1L
        );

        NavHostFragment
                .findNavController(this)
                .navigate(
                        R.id.action_activitiesFragment_to_addActivityFragment,
                        arguments
                );
    }

    private void openEditActivityScreen(
            FitnessActivity activity
    ) {
        Bundle arguments = new Bundle();

        arguments.putLong(
                "activityId",
                activity.getId()
        );

        NavHostFragment
                .findNavController(this)
                .navigate(
                        R.id.action_activitiesFragment_to_addActivityFragment,
                        arguments
                );
    }

    private void showDeleteConfirmation(
            FitnessActivity activity
    ) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_activity)
                .setMessage(
                        getString(
                                R.string.delete_activity_message,
                                activity.getActivityType()
                        )
                )
                .setNegativeButton(
                        R.string.cancel,
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        R.string.delete,
                        (dialog, which) ->
                                deleteActivity(activity)
                )
                .show();
    }

    private void deleteActivity(
            FitnessActivity activity
    ) {
        activityViewModel.delete(activity);

        Toast.makeText(
                requireContext(),
                R.string.activity_deleted,
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        binding.recyclerActivities.setAdapter(null);
        binding = null;
    }
}