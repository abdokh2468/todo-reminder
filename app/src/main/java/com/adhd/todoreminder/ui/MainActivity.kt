package com.adhd.todoreminder.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.adhd.todoreminder.data.AppDatabase
import com.adhd.todoreminder.data.TaskRepository
import com.adhd.todoreminder.databinding.ActivityMainBinding
import com.adhd.todoreminder.reminder.AlarmScheduler
import com.adhd.todoreminder.viewmodel.TaskViewModel
import com.adhd.todoreminder.viewmodel.TaskViewModelFactory
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: TaskViewModel
    private lateinit var alarmScheduler: AlarmScheduler

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dao = AppDatabase.getInstance(this).taskDao()
        alarmScheduler = AlarmScheduler(this)
        val repository = TaskRepository(dao, alarmScheduler)
        viewModel = ViewModelProvider(this, TaskViewModelFactory(repository))[TaskViewModel::class.java]

        val adapter = TaskAdapter(
            onCheckedChanged = { task, checked -> viewModel.setDone(task, checked) },
            onClick = { task ->
                startActivity(
                    Intent(this, AddEditTaskActivity::class.java)
                        .putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.id)
                )
            }
        )
        binding.recyclerTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerTasks.adapter = adapter

        viewModel.allTasks.observe(this) { tasks ->
            adapter.submitList(tasks)
            binding.emptyState.visibility =
                if (tasks.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        binding.fabAddTask.setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java))
        }

        binding.buttonSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        requestNotificationPermissionIfNeeded()
        checkExactAlarmPermission()
    }

    override fun onResume() {
        super.onResume()
        checkExactAlarmPermission()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    /** Android 12+ requires the user to explicitly allow exact-time alarms in system settings. */
    private fun checkExactAlarmPermission() {
        if (!alarmScheduler.canScheduleExactAlarms()) {
            Snackbar.make(
                binding.root,
                "Allow exact alarms so reminders fire on time",
                Snackbar.LENGTH_INDEFINITE
            ).setAction("Settings") {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                }
            }.show()
        }
    }
}
