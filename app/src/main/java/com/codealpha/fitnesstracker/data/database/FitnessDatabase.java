package com.codealpha.fitnesstracker.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.codealpha.fitnesstracker.data.dao.FitnessActivityDao;
import com.codealpha.fitnesstracker.data.entity.FitnessActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {FitnessActivity.class},
        version = 1,
        exportSchema = false
)
public abstract class FitnessDatabase extends RoomDatabase {

    public abstract FitnessActivityDao fitnessActivityDao();

    private static volatile FitnessDatabase INSTANCE;

    private static final int NUMBER_OF_THREADS = 4;

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static FitnessDatabase getInstance(Context context) {

        if (INSTANCE == null) {
            synchronized (FitnessDatabase.class) {

                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    FitnessDatabase.class,
                                    "fitness_tracker_database"
                            )
                            .build();
                }
            }
        }

        return INSTANCE;
    }
}