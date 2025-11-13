package com.example.taskmanagerapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TaskDao {

    @Query("SELECT * FROM task")
    fun getAllTask(): List<Task>

    @Insert
    fun addTask(task: Task)

    @Query("SELECT * FROM task WHERE id = :taskId")
    fun findTaskById(taskId: Int): Task?

    @Update()
    fun updateTask(task: Task)

}