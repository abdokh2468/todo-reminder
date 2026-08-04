package com.adhd.todoreminder.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhd.todoreminder.data.Task
import com.adhd.todoreminder.data.TaskRepository
import kotlinx.coroutines.launch

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    val allTasks: LiveData<List<Task>> = repository.allTasks

    fun save(task: Task) = viewModelScope.launch {
        repository.save(task)
    }

    fun delete(task: Task) = viewModelScope.launch {
        repository.delete(task)
    }

    fun setDone(task: Task, done: Boolean) = viewModelScope.launch {
        repository.setDone(task, done)
    }

    suspend fun getTaskById(id: Long): Task? = repository.getTaskById(id)
}
