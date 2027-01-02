package com.oasis.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Main task list screen displaying only the logged-in user's SQLite tasks.
 */
public class TodoListActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private long currentUserId;

    private final List<TaskItem> taskList = new ArrayList<>();
    private TaskAdapter adapter;
    private TextView textEmptyState;
    private TextView textTaskSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_todo_list);
        dbHelper = new DatabaseHelper(this);
        currentUserId = sessionManager.getUserId();

        TextView textGreeting = findViewById(R.id.textGreeting);
        textGreeting.setText(getString(R.string.welcome_user, sessionManager.getUserName()));

        textTaskSummary = findViewById(R.id.textTaskSummary);
        textEmptyState = findViewById(R.id.textEmptyState);

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> confirmLogout());

        RecyclerView recyclerView = findViewById(R.id.recyclerTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(taskList, this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fabAddTask);
        fabAdd.setOnClickListener(v -> showAddTaskDialog());

        loadTasks();
    }

    private void loadTasks() {
        taskList.clear();
        taskList.addAll(dbHelper.getTasksForUser(currentUserId));
        adapter.notifyDataSetChanged();
        updateEmptyAndSummary();
    }

    private void updateEmptyAndSummary() {
        int total = taskList.size();
        int completed = 0;
        for (TaskItem t : taskList) {
            if (t.isCompleted()) {
                completed++;
            }
        }
        int pending = total - completed;
        textTaskSummary.setText(pending + " pending • " + completed + " completed");
        textEmptyState.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
    }

    private void showAddTaskDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        EditText editTitle = dialogView.findViewById(R.id.editTaskTitle);
        EditText editNotes = dialogView.findViewById(R.id.editTaskNotes);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_add_task_title)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_add, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();

        dialog.setOnShowListener(d -> {
            Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positive.setOnClickListener(v -> {
                String title = editTitle.getText().toString().trim();
                String notes = editNotes.getText().toString().trim();
                if (title.isEmpty()) {
                    editTitle.setError(getString(R.string.error_task_title_required));
                    return;
                }
                dbHelper.addTask(currentUserId, title, notes);
                loadTasks();
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    @Override
    public void onToggleComplete(TaskItem task, boolean isCompleted) {
        dbHelper.updateTaskCompleted(task.getId(), currentUserId, isCompleted);
        updateEmptyAndSummary();
    }

    @Override
    public void onDelete(TaskItem task) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, task.getTitle()))
                .setPositiveButton(R.string.btn_delete, (d, which) -> {
                    dbHelper.deleteTask(task.getId(), currentUserId);
                    loadTasks();
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.btn_logout)
                .setMessage(R.string.dialog_logout_message)
                .setPositiveButton(R.string.btn_logout, (d, which) -> {
                    sessionManager.clearSession();
                    redirectToLogin();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
