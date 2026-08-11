package com.codealpha.fitnesstracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.codealpha.fitnesstracker.data.entity.FitnessActivity;
import com.codealpha.fitnesstracker.data.repository.FitnessRepository;

import java.util.List;

public class ActivityViewModel extends AndroidViewModel {

    private final FitnessRepository repository;
    private final LiveData<List<FitnessActivity>> allActivities;

    public ActivityViewModel(@NonNull Application application) {
        super(application);

        repository = new FitnessRepository(application);
        allActivities = repository.getAllActivities();
    }

    public LiveData<List<FitnessActivity>> getAllActivities() {
        return allActivities;
    }

    public LiveData<FitnessActivity> getActivityById(long activityId) {
        return repository.getActivityById(activityId);
    }

    public void insert(@NonNull FitnessActivity activity) {
        repository.insert(activity);
    }

    public void update(@NonNull FitnessActivity activity) {
        repository.update(activity);
    }

    public void delete(@NonNull FitnessActivity activity) {
        repository.delete(activity);
    }

    public void deleteAllActivities() {
        repository.deleteAllActivities();
    }
}