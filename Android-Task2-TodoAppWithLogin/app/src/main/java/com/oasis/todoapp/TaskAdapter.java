package com.oasis.todoapp;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView adapter displaying tasks with completion strikethrough and delete button.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onToggleComplete(TaskItem task, boolean isCompleted);
        void onDelete(TaskItem task);
    }

    private final List<TaskItem> tasks;
    private final OnTaskActionListener listener;

    public TaskAdapter(List<TaskItem> tasks, OnTaskActionListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskItem task = tasks.get(position);
        holder.textTitle.setText(task.getTitle());

        if (task.getNotes().isEmpty()) {
            holder.textNotes.setVisibility(View.GONE);
        } else {
            holder.textNotes.setVisibility(View.VISIBLE);
            holder.textNotes.setText(task.getNotes());
        }

        // Prevent recycled listener firing while setting checked state
        holder.checkCompleted.setOnCheckedChangeListener(null);
        holder.checkCompleted.setChecked(task.isCompleted());
        applyStrikethrough(holder, task.isCompleted());

        holder.checkCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            applyStrikethrough(holder, isChecked);
            listener.onToggleComplete(task, isChecked);
        });

        holder.btnDelete.setOnClickListener(v -> listener.onDelete(task));
    }

    private void applyStrikethrough(TaskViewHolder holder, boolean completed) {
        if (completed) {
            holder.textTitle.setPaintFlags(holder.textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textTitle.setAlpha(0.55f);
            holder.textNotes.setAlpha(0.55f);
        } else {
            holder.textTitle.setPaintFlags(holder.textTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.textTitle.setAlpha(1.0f);
            holder.textNotes.setAlpha(1.0f);
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        final CheckBox checkCompleted;
        final TextView textTitle;
        final TextView textNotes;
        final ImageButton btnDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkCompleted = itemView.findViewById(R.id.checkCompleted);
            textTitle = itemView.findViewById(R.id.textTaskTitle);
            textNotes = itemView.findViewById(R.id.textTaskNotes);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}
