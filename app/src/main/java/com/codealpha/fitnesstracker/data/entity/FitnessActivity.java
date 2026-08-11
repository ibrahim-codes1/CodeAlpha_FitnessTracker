package com.codealpha.fitnesstracker.data.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "fitness_activities")
public class FitnessActivity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    private String activityType;

    private int durationMinutes;
    private int caloriesBurned;
    private int steps;
    private long activityDate;

    @Nullable
    private String notes;

    public FitnessActivity(
            @NonNull String activityType,
            int durationMinutes,
            int caloriesBurned,
            int steps,
            long activityDate,
            @Nullable String notes
    ) {
        this.activityType = activityType;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
        this.steps = steps;
        this.activityDate = activityDate;
        this.notes = notes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(@NonNull String activityType) {
        this.activityType = activityType;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getCaloriesBurned() {
        return caloriesBurned;
    }

    public void setCaloriesBurned(int caloriesBurned) {
        this.caloriesBurned = caloriesBurned;
    }

    public int getSteps() {
        return steps;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public long getActivityDate() {
        return activityDate;
    }

    public void setActivityDate(long activityDate) {
        this.activityDate = activityDate;
    }

    @Nullable
    public String getNotes() {
        return notes;
    }

    public void setNotes(@Nullable String notes) {
        this.notes = notes;
    }
}