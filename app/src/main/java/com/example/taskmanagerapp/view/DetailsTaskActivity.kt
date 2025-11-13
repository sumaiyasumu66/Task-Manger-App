package com.example.taskmanagerapp.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.taskmanagerapp.R
import com.example.taskmanagerapp.data.Task
import com.example.taskmanagerapp.data.TaskDatabase
import com.example.taskmanagerapp.databinding.ActivityDeatilsTaskBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailsTaskActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDeatilsTaskBinding
    // FIX 1: Declare taskId at the class level to be accessible in the click listener
    private var taskId: Int = -1

    private val db: TaskDatabase by lazy {
        Room.databaseBuilder(
            applicationContext, TaskDatabase::class.java, "task_database"
        ).build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeatilsTaskBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        taskId = intent.getIntExtra("taskId", -1)
        if (taskId != -1) {
            setTextForEditing(taskId)
            binding.btnSave.text = getString(R.string.update)
        }

        binding.btnCancel.setOnClickListener {
            navigateToMainActivity()
        }

        binding.btnSave.setOnClickListener {
            saveTask()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun saveTask() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val isComplete = binding.cbCompleted.isChecked

        if (validateInput(title, description)) {
            if (taskId != -1) {
                updateTask(taskId, title, description, isComplete)
            } else {
                addTask(title, description, isComplete)
            }
        } else {
            Toast.makeText(
                this@DetailsTaskActivity,
                "Title and description cannot be empty.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun validateInput(title: String, description: String): Boolean {
        return !(title.isBlank() || description.isBlank())
    }

    private fun setTextForEditing(taskId: Int) {
        lifecycleScope.launch {
            val task = withContext(Dispatchers.IO) {
                db.taskDao().findTaskById(taskId)
            }
            withContext(Dispatchers.Main) {
                with(binding) {
                    etTitle.setText(task?.title)
                    etDescription.setText(task?.description)
                    cbCompleted.isChecked = task?.isCompleted ?: false
                }
            }
        }
    }

    private fun addTask(title: String, description: String, isCompleted: Boolean) {
        lifecycleScope.launch {
            val newTask = Task(
                title = title,
                description = description,
                isCompleted = isCompleted
            )
            withContext(Dispatchers.IO) {
                db.taskDao().addTask(newTask)
            }
            navigateToMainActivity()
        }
    }

    private fun updateTask(id: Int, title: String, description: String, isCompleted: Boolean) {
        lifecycleScope.launch {
            val taskToUpdate = Task(
                id = id,
                title = title,
                description = description,
                isCompleted = isCompleted
            )
            withContext(Dispatchers.IO) {
                db.taskDao().updateTask(taskToUpdate)
            }
            navigateToMainActivity()
        }
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}