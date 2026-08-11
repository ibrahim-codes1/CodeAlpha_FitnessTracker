package com.codealpha.fitnesstracker.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.codealpha.fitnesstracker.data.dao.FitnessActivityDao;
import com.codealpha.fitnesstracker.data.database.FitnessDatabase;
import com.codealpha.fitnesstracker.data.entity.FitnessActivity;

import java.util.List;

public class FitnessRepository {

    private final FitnessActivityDao fitnessActivityDao;
    private final LiveData<List<FitnessActivity>> allActivities;

    public FitnessRepository(Application application) {

        FitnessDatabase database =
                FitnessDatabase.getInstance(application);

        fitnessActivityDao = database.fitnessActivityDao();
        allActivities = fitnessActivityDao.getAllActivities();
    }

    public LiveData<List<FitnessActivity>> getAllActivities() {
        return allActivities;
    }

    public LiveData<FitnessActivity> getActivityById(long activityId) {
        return fitnessActivityDao.getActivityById(activityId);
    }

    public void insert(FitnessActivity activity) {
        FitnessDatabase.databaseWriteExecutor.execute(
                () -> fitnessActivityDao.insert(activity)
        );
    }

    public void update(FitnessActivity activity) {
        FitnessDatabase.databaseWriteExecutor.execute(
                () -> fitnessActivityDao.update(activity)
        );
    }

    public void delete(FitnessActivity activity) {
        FitnessDatabase.databaseWriteExecutor.execute(
                () -> fitnessActivityDao.delete(activity)
        );
    }

    public void deleteAllActivities() {
        FitnessDatabase.databaseWriteExecutor.execute(
                fitnessActivityDao::deleteAllActivities
        );
    }
}
