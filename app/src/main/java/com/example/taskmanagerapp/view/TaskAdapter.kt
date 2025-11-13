package com.example.taskmanagerapp.view

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.taskmanagerapp.data.Task
import com.example.taskmanagerapp.databinding.ItemTaskBinding

class TaskAdapter(private val taskList: List<Task>, private val listener: ClickListener) :
    RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {


    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): TaskViewHolder {
        return TaskViewHolder(
            binding = ItemTaskBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }


    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]
        holder.binding.apply {
            tvTaskTitle.text = task.title
            tvTaskDescription.text = task.description
            tvStatus.text = if (task.isCompleted) "Completed" else "Pending"

            root.setOnClickListener {
                listener.onTaskClick(task.id)
            }
        }

    }

    override fun getItemCount(): Int = taskList.size

    class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)
}
interface ClickListener{
    fun onTaskClick(taskId:Int)
}
