package com.example

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.repository.StudentNotebookRepository

class AppContainer(context: Context) {
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    val repository: StudentNotebookRepository by lazy {
        StudentNotebookRepository(
            classSessionDao = database.classSessionDao(),
            deadlineDao = database.deadlineDao(),
            semesterDao = database.semesterDao(),
            courseDao = database.courseDao(),
            settingsDao = database.settingsDao(),
        )
    }
}
