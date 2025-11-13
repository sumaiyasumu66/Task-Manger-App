package com.example.taskmanagerapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task")
data class Task(
    @PrimaryKey(true)
    val id: Int = 0,
    val title: String,
    val description: String?,
    val isCompleted: Boolean = false
)