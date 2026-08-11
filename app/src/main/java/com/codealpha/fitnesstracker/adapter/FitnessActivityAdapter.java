package com.codealpha.fitnesstracker.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.codealpha.fitnesstracker.data.entity.FitnessActivity;
import com.codealpha.fitnesstracker.databinding.ItemFitnessActivityBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FitnessActivityAdapter extends
        RecyclerView.Adapter<FitnessActivityAdapter.ActivityViewHolder> {

    public interface OnActivityActionListener {

        void onEditClick(FitnessActivity activity);

        void onDeleteClick(FitnessActivity activity);
    }

    private final List<FitnessActivity> activities = new ArrayList<>();

    private final OnActivityActionListener actionListener;

    public FitnessActivityAdapter(
            OnActivityActionListener actionListener
    ) {
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        ItemFitnessActivityBinding binding =
                ItemFitnessActivityBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new ActivityViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ActivityViewHolder holder,
            int position
    ) {
        holder.bind(
                activities.get(position),
                actionListener
        );
    }

    @Override
    public int getItemCount() {
        return activities.size();
    }

    public void setActivities(
            List<FitnessActivity> newActivities
    ) {
        activities.clear();

        if (newActivities != null) {
            activities.addAll(newActivities);
        }

        notifyDataSetChanged();
    }

    static class ActivityViewHolder
            extends RecyclerView.ViewHolder {

        private final ItemFitnessActivityBinding binding;

        ActivityViewHolder(
                ItemFitnessActivityBinding binding
        ) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(
                FitnessActivity activity,
                OnActivityActionListener actionListener
        ) {
            binding.textActivityType.setText(
                    activity.getActivityType()
            );

            SimpleDateFormat dateFormat =
                    new SimpleDateFormat(
                            "dd MMM",
                            Locale.getDefault()
                    );

            binding.textActivityDate.setText(
                    dateFormat.format(
                            new Date(activity.getActivityDate())
                    )
            );

            String details =
                    activity.getDurationMinutes()
                            + " min"
                            + "  •  "
                            + activity.getCaloriesBurned()
                            + " kcal"
                            + "  •  "
                            + activity.getSteps()
                            + " steps";

            binding.textActivityDetails.setText(details);

            String notes = activity.getNotes();

            if (notes == null || notes.trim().isEmpty()) {
                binding.textActivityNotes.setVisibility(View.GONE);
            } else {
                binding.textActivityNotes.setVisibility(View.VISIBLE);
                binding.textActivityNotes.setText(notes);
            }

            binding.buttonEditActivity.setOnClickListener(
                    clickedView ->
                            actionListener.onEditClick(activity)
            );

            binding.buttonDeleteActivity.setOnClickListener(
                    clickedView ->
                            actionListener.onDeleteClick(activity)
            );

            binding.getRoot().setOnClickListener(
                    clickedView ->
                            actionListener.onEditClick(activity)
            );
        }
    }
}