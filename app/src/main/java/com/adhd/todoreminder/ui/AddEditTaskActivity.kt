package com.adhd.todoreminder.ui

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.adhd.todoreminder.data.AppDatabase
import com.adhd.todoreminder.data.Task
import com.adhd.todoreminder.data.TaskRepository
import com.adhd.todoreminder.databinding.ActivityAddEditTaskBinding
import com.adhd.todoreminder.reminder.AlarmScheduler
import com.adhd.todoreminder.viewmodel.TaskViewModel
import com.adhd.todoreminder.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditTaskBinding
    private lateinit var viewModel: TaskViewModel

    private var editingTask: Task? = null
    private var deadlineCal: Calendar? = null
    private var reminderCal: Calendar? = null

    private val dateFormat = SimpleDateFormat("EEE d MMM yyyy, HH:mm", Locale.getDefault())

    // Preset repeat intervals, in minutes. ADHD-friendly: includes short "nag" intervals.
    private val repeatOptions = listOf(5L, 10L, 15L, 30L, 60L, 120L, 240L)
    private val repeatLabels = listOf(
        "Every 5 minutes", "Every 10 minutes", "Every 15 minutes",
        "Every 30 minutes", "Every hour", "Every 2 hours", "Every 4 hours"
    )
    private var selectedRepeatIndex = 2 // default: 15 minutes

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dao = AppDatabase.getInstance(this).taskDao()
        val repository = TaskRepository(dao, AlarmScheduler(this))
        viewModel = ViewModelProvider(this, TaskViewModelFactory(repository))[TaskViewModel::class.java]

        setupToggleVisibility()

        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId != -1L) {
            lifecycleScope.launch {
                editingTask = viewModel.getTaskById(taskId)
                editingTask?.let { populateFields(it) }
            }
            title = "Edit Task"
            binding.buttonDelete.visibility = android.view.View.VISIBLE
            binding.buttonDelete.setOnClickListener {
                editingTask?.let { viewModel.delete(it) }
                finish()
            }
        } else {
            title = "New Task"
        }

        binding.switchDeadline.setOnCheckedChangeListener { _, _ -> setupToggleVisibility() }
        binding.switchReminder.setOnCheckedChangeListener { _, _ -> setupToggleVisibility() }
        binding.switchRepeat.setOnCheckedChangeListener { _, _ -> setupToggleVisibility() }

        binding.buttonPickDeadline.setOnClickListener { pickDateTime(isDeadline = true) }
        binding.buttonPickReminder.setOnClickListener { pickDateTime(isDeadline = false) }

        binding.spinnerRepeatInterval.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, repeatLabels
        )
        binding.spinnerRepeatInterval.setSelection(selectedRepeatIndex)

        binding.spinnerPriority.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, listOf("Low", "Medium", "High")
        )
        binding.spinnerPriority.setSelection(1) // default: Medium

        binding.buttonSave.setOnClickListener { saveTask() }
    }

    private fun populateFields(task: Task) {
        binding.editTitle.setText(task.title)
        binding.editDescription.setText(task.description)

        binding.editCategory.setText(task.category)
        binding.spinnerPriority.setSelection(task.priority)

        binding.switchDeadline.isChecked = task.hasDeadline
        task.deadlineAt?.let {
            deadlineCal = Calendar.getInstance().apply { timeInMillis = it }
            binding.buttonPickDeadline.text = dateFormat.format(it)
        }

        binding.switchReminder.isChecked = task.reminderEnabled
        task.firstReminderAt?.let {
            reminderCal = Calendar.getInstance().apply { timeInMillis = it }
            binding.buttonPickReminder.text = dateFormat.format(it)
        }

        binding.switchRepeat.isChecked = task.isRepeating
        task.repeatIntervalMinutes?.let { minutes ->
            val idx = repeatOptions.indexOf(minutes)
            if (idx != -1) {
                selectedRepeatIndex = idx
                binding.spinnerRepeatInterval.setSelection(idx)
            }
        }

        setupToggleVisibility()
    }

    private fun setupToggleVisibility() {
        binding.buttonPickDeadline.visibility =
            if (binding.switchDeadline.isChecked) android.view.View.VISIBLE else android.view.View.GONE

        val reminderVisible = binding.switchReminder.isChecked
        binding.buttonPickReminder.visibility =
            if (reminderVisible) android.view.View.VISIBLE else android.view.View.GONE
        binding.switchRepeat.visibility =
            if (reminderVisible) android.view.View.VISIBLE else android.view.View.GONE
        binding.spinnerRepeatInterval.visibility =
            if (reminderVisible && binding.switchRepeat.isChecked) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun pickDateTime(isDeadline: Boolean) {
        val now = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            TimePickerDialog(this, { _, hour, minute ->
                val cal = Calendar.getInstance().apply {
                    set(year, month, day, hour, minute, 0)
                }
                if (isDeadline) {
                    deadlineCal = cal
                    binding.buttonPickDeadline.text = dateFormat.format(cal.time)
                } else {
                    reminderCal = cal
                    binding.buttonPickReminder.text = dateFormat.format(cal.time)
                }
            }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), false).show()
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun saveTask() {
        val titleText = binding.editTitle.text.toString().trim()
        if (titleText.isEmpty()) {
            binding.editTitle.error = "Give this task a name"
            return
        }

        val hasDeadline = binding.switchDeadline.isChecked
        if (hasDeadline && deadlineCal == null) {
            AlertDialog.Builder(this)
                .setMessage("Pick a deadline date and time, or turn the deadline switch off.")
                .setPositiveButton("OK", null).show()
            return
        }

        val reminderEnabled = binding.switchReminder.isChecked
        if (reminderEnabled && reminderCal == null) {
            AlertDialog.Builder(this)
                .setMessage("Pick a reminder date and time, or turn reminders off.")
                .setPositiveButton("OK", null).show()
            return
        }

        val isRepeating = reminderEnabled && binding.switchRepeat.isChecked
        val intervalMinutes = if (isRepeating) {
            repeatOptions[binding.spinnerRepeatInterval.selectedItemPosition]
        } else null

        val task = Task(
            id = editingTask?.id ?: 0L,
            title = titleText,
            description = binding.editDescription.text.toString().trim(),
            isDone = editingTask?.isDone ?: false,
            hasDeadline = hasDeadline,
            deadlineAt = if (hasDeadline) deadlineCal!!.timeInMillis else null,
            reminderEnabled = reminderEnabled,
            firstReminderAt = if (reminderEnabled) reminderCal!!.timeInMillis else null,
            isRepeating = isRepeating,
            repeatIntervalMinutes = intervalMinutes,
            category = binding.editCategory.text.toString().trim(),
            priority = binding.spinnerPriority.selectedItemPosition,
            createdAt = editingTask?.createdAt ?: System.currentTimeMillis()
        )

        viewModel.save(task)
        finish()
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
