package com.adhd.todoreminder.ui

import android.app.TimePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.adhd.todoreminder.TodoApp
import com.adhd.todoreminder.data.Prefs
import com.adhd.todoreminder.databinding.ActivitySettingsBinding
import com.adhd.todoreminder.reminder.AlarmScheduler

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private var summaryHour = 8
    private var summaryMinute = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Settings"

        when (Prefs.getThemeMode(this)) {
            Prefs.THEME_LIGHT -> binding.radioLight.isChecked = true
            Prefs.THEME_DARK -> binding.radioDark.isChecked = true
            else -> binding.radioSystem.isChecked = true
        }

        summaryHour = Prefs.getSummaryHour(this)
        summaryMinute = Prefs.getSummaryMinute(this)
        binding.switchSummary.isChecked = Prefs.isSummaryEnabled(this)
        updateSummaryTimeLabel()
        binding.buttonSummaryTime.visibility =
            if (binding.switchSummary.isChecked) android.view.View.VISIBLE else android.view.View.GONE

        binding.switchSummary.setOnCheckedChangeListener { _, checked ->
            binding.buttonSummaryTime.visibility =
                if (checked) android.view.View.VISIBLE else android.view.View.GONE
        }

        binding.buttonSummaryTime.setOnClickListener {
            TimePickerDialog(this, { _, hour, minute ->
                summaryHour = hour
                summaryMinute = minute
                updateSummaryTimeLabel()
            }, summaryHour, summaryMinute, false).show()
        }

        binding.buttonSaveSettings.setOnClickListener { saveSettings() }
    }

    private fun updateSummaryTimeLabel() {
        val h12 = if (summaryHour % 12 == 0) 12 else summaryHour % 12
        val ampm = if (summaryHour < 12) "AM" else "PM"
        binding.buttonSummaryTime.text = "Time: %d:%02d %s".format(h12, summaryMinute, ampm)
    }

    private fun saveSettings() {
        val mode = when (binding.radioTheme.checkedRadioButtonId) {
            binding.radioLight.id -> Prefs.THEME_LIGHT
            binding.radioDark.id -> Prefs.THEME_DARK
            else -> Prefs.THEME_SYSTEM
        }
        Prefs.setThemeMode(this, mode)
        TodoApp.applyThemeMode(mode)

        val summaryOn = binding.switchSummary.isChecked
        Prefs.setSummary(this, summaryOn, summaryHour, summaryMinute)

        val scheduler = AlarmScheduler(this)
        if (summaryOn) {
            scheduler.scheduleDailySummary(summaryHour, summaryMinute)
        } else {
            scheduler.cancelDailySummary()
        }

        finish()
    }
}
