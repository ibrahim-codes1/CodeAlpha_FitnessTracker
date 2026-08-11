package com.codealpha.fitnesstracker.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.codealpha.fitnesstracker.data.entity.FitnessActivity;

import java.util.List;

@Dao
public interface FitnessActivityDao {

    @Insert
    long insert(FitnessActivity activity);

    @Update
    void update(FitnessActivity activity);

    @Delete
    void delete(FitnessActivity activity);

    @Query(
            "SELECT * FROM fitness_activities " +
                    "ORDER BY activityDate DESC, id DESC"
    )
    LiveData<List<FitnessActivity>> getAllActivities();

    @Query("SELECT * FROM fitness_activities WHERE id = :activityId LIMIT 1")
    LiveData<FitnessActivity> getActivityById(long activityId);

    @Query("DELETE FROM fitness_activities")
    void deleteAllActivities();
}
