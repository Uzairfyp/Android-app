package com.example.practise;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class TasksFragment extends Fragment {

    EditText etTask;
    Button btnAddTask;
    ListView lvTasks;
    DatabaseHelper dbHelper;
    ArrayList<String> taskList;
    ArrayAdapter<String> adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_tasks, container, false);

        etTask = view.findViewById(R.id.etTask);
        btnAddTask = view.findViewById(R.id.btnAddTask);
        lvTasks = view.findViewById(R.id.lvTasks);

        dbHelper = new DatabaseHelper(requireContext());

        // Load tasks from DB
        taskList = dbHelper.getAllTasks();
        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, taskList);
        lvTasks.setAdapter(adapter);

        // Add new task
        btnAddTask.setOnClickListener(v -> {
            String task = etTask.getText().toString().trim();
            if (!task.isEmpty()) {
                boolean inserted = dbHelper.addTask(task);
                if (inserted) {
                    taskList.clear();
                    taskList.addAll(dbHelper.getAllTasks()); // reload list from DB
                    adapter.notifyDataSetChanged();
                    etTask.setText("");
                    Toast.makeText(requireContext(), "Task added!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Error adding task", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(requireContext(), "Please enter a task", Toast.LENGTH_SHORT).show();
            }
        });

        // Long press to delete task
        lvTasks.setOnItemLongClickListener((parent, view1, position, id) -> {
            // We need to delete using the taskId from DB, not just text.
            // But since getAllTasks() returns formatted text (task ✅/⏳),
            // let's delete by task text only (simpler approach).
            String taskWithStatus = taskList.get(position);
            String taskText = taskWithStatus.replace(" ✅", "").replace(" ⏳", ""); // clean status

            // Find taskId to delete
            int taskId = getTaskIdByText(taskText);
            if (taskId != -1) {
                dbHelper.deleteTask(taskId);
                taskList.clear();
                taskList.addAll(dbHelper.getAllTasks());
                adapter.notifyDataSetChanged();
                Toast.makeText(requireContext(), "Task deleted", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        return view;
    }

    // Helper: get taskId by text
    private int getTaskIdByText(String taskText) {
        int taskId = -1;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TASKS,
                new String[]{DatabaseHelper.TASK_ID},
                DatabaseHelper.TASK_TEXT + "=?",
                new String[]{taskText}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            taskId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.TASK_ID));
            cursor.close();
        }
        db.close();
        return taskId;
    }
}
