package com.example.taskmanagerapp.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import com.example.taskmanagerapp.R
import com.example.taskmanagerapp.data.TaskDatabase
import com.example.taskmanagerapp.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainActivity : AppCompatActivity(), ClickListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskAdapter: TaskAdapter
    private val db: TaskDatabase by lazy {
        Room.databaseBuilder(
                applicationContext, TaskDatabase::class.java, "task_database"
            ).build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadData()

        binding.btnAddTask.setOnClickListener {
            navigateToAddTask()
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(emptyList(), this@MainActivity)
        binding.rvTask.layoutManager = LinearLayoutManager(this)
        binding.rvTask.adapter = taskAdapter
    }

    private fun loadData() {
        lifecycleScope.launch {
           val task =  withContext(Dispatchers.IO) {
                db.taskDao().getAllTask()
            }
            withContext(Dispatchers.Main){
                if (task.isEmpty()){
                    finish()
                }
                binding.emtyState.visibility = View.GONE
                binding.rvTask.visibility = View.VISIBLE
                taskAdapter = TaskAdapter(task, this@MainActivity)
                binding.rvTask.adapter = taskAdapter
            }
        }
    }


    private fun navigateToAddTask() {
        val intent = Intent(this@MainActivity, DetailsTaskActivity::class.java)
        startActivity(intent)
    }

    override fun onTaskClick(taskId: Int) {
        val intent = Intent(this@MainActivity, DetailsTaskActivity::class.java)
        intent.putExtra("taskId", taskId)
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}
