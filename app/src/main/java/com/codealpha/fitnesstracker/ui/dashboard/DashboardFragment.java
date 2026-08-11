package com.codealpha.fitnesstracker.ui.dashboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.codealpha.fitnesstracker.R;
import com.codealpha.fitnesstracker.data.entity.FitnessActivity;
import com.codealpha.fitnesstracker.databinding.FragmentDashboardBinding;
import com.codealpha.fitnesstracker.viewmodel.ActivityViewModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private static final String PREFS_NAME = "fitness_goals";

    private FragmentDashboardBinding binding;
    private ActivityViewModel activityViewModel;
    private int stepGoal;
    private int calorieGoal;
    private int workoutGoal;
    private List<FitnessActivity> latestActivities;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        loadGoals();
        showGreetingAndDate();

        activityViewModel = new ViewModelProvider(this)
                .get(ActivityViewModel.class);

        activityViewModel.getAllActivities().observe(
                getViewLifecycleOwner(),
                activities -> {
                    latestActivities = activities;
                    renderDashboard(activities);
                }
        );

        binding.buttonViewAll.setOnClickListener(clickedView ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.activitiesFragment)
        );
    }

    private void loadGoals() {
        SharedPreferences preferences = requireContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        stepGoal = preferences.getInt("step_goal", 10000);
        calorieGoal = preferences.getInt("calorie_goal", 600);
        workoutGoal = preferences.getInt("workout_goal", 45);
    }

    private void showGreetingAndDate() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int greetingResource;

        if (hour < 12) {
            greetingResource = R.string.good_morning;
        } else if (hour < 17) {
            greetingResource = R.string.good_afternoon;
        } else {
            greetingResource = R.string.good_evening;
        }

        binding.textGreeting.setText(greetingResource);

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "EEEE, dd MMMM",
                Locale.getDefault()
        );
        binding.textCurrentDate.setText(dateFormat.format(new Date()));
    }

    private void renderDashboard(List<FitnessActivity> activities) {
        int steps = 0;
        int calories = 0;
        int workoutMinutes = 0;
        FitnessActivity latestActivity = null;

        if (activities != null) {
            for (FitnessActivity activity : activities) {
                if (isToday(activity.getActivityDate())) {
                    steps += activity.getSteps();
                    calories += activity.getCaloriesBurned();
                    workoutMinutes += activity.getDurationMinutes();
                }
            }

            if (!activities.isEmpty()) {
                latestActivity = activities.get(0);
            }
        }

        NumberFormat numberFormat = NumberFormat.getIntegerInstance();
        binding.textStepsValue.setText(numberFormat.format(steps));
        binding.textCaloriesValue.setText(numberFormat.format(calories));
        binding.textWorkoutValue.setText(numberFormat.format(workoutMinutes));

        int stepsPercent = percentage(steps, stepGoal);
        int caloriesPercent = percentage(calories, calorieGoal);
        int workoutPercent = percentage(workoutMinutes, workoutGoal);
        int overallPercent = (stepsPercent + caloriesPercent + workoutPercent) / 3;

        binding.progressOverall.setProgress(overallPercent);
        binding.textGoalPercent.setText(overallPercent + "%");

        renderLatestActivity(latestActivity);
    }

    private void renderLatestActivity(@Nullable FitnessActivity activity) {
        boolean hasActivity = activity != null;
        binding.layoutLatestActivity.setVisibility(hasActivity ? View.VISIBLE : View.GONE);
        binding.layoutEmptyActivity.setVisibility(hasActivity ? View.GONE : View.VISIBLE);

        if (!hasActivity) {
            return;
        }

        binding.textLatestActivityTitle.setText(activity.getActivityType());
        binding.textLatestActivityDetails.setText(
                activity.getDurationMinutes() + " min  •  "
                        + activity.getCaloriesBurned() + " kcal  •  "
                        + activity.getSteps() + " steps"
        );

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd MMM",
                Locale.getDefault()
        );
        binding.textLatestActivityDate.setText(
                dateFormat.format(new Date(activity.getActivityDate()))
        );
    }

    private boolean isToday(long timestamp) {
        Calendar activityDate = Calendar.getInstance();
        activityDate.setTimeInMillis(timestamp);

        Calendar today = Calendar.getInstance();

        return activityDate.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                && activityDate.get(Calendar.DAY_OF_YEAR)
                == today.get(Calendar.DAY_OF_YEAR);
    }

    private int percentage(int value, int goal) {
        if (goal <= 0) {
            return 0;
        }
        return Math.min(100, Math.round((value * 100f) / goal));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadGoals();
        showGreetingAndDate();

        if (binding != null && latestActivities != null) {
            renderDashboard(latestActivities);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
