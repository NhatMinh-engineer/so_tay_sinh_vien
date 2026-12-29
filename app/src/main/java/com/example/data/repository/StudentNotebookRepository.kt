package com.example.data.repository

import com.example.data.local.dao.ClassSessionDao
import com.example.data.local.dao.CourseDao
import com.example.data.local.dao.DeadlineDao
import com.example.data.local.dao.SemesterDao
import com.example.data.local.dao.SettingsDao
import com.example.data.local.entity.ClassSessionEntity
import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.DeadlineEntity
import com.example.data.local.entity.SemesterEntity
import com.example.data.local.entity.SettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudentNotebookRepository(
    private val classSessionDao: ClassSessionDao,
    private val deadlineDao: DeadlineDao,
    private val semesterDao: SemesterDao,
    private val courseDao: CourseDao,
    private val settingsDao: SettingsDao,
) {
    val allSessions: Flow<List<ClassSessionEntity>> = classSessionDao.getAllSessions()
    val allDeadlines: Flow<List<DeadlineEntity>> = deadlineDao.getAllDeadlines()
    val upcomingDeadlines: Flow<List<DeadlineEntity>> = deadlineDao.getUpcomingDeadlines()
    val allSemesters: Flow<List<SemesterEntity>> = semesterDao.getAllSemesters()
    val allCourses: Flow<List<CourseEntity>> = courseDao.getAllCourses()
    val settings: Flow<SettingsEntity> = settingsDao.observeSettings()
        .map { it ?: SettingsEntity() }

    fun getSessionsByDay(dayOfWeek: Int): Flow<List<ClassSessionEntity>> =
        classSessionDao.getSessionsByDay(dayOfWeek)

    fun getCoursesBySemester(semesterId: Long): Flow<List<CourseEntity>> =
        courseDao.getCoursesBySemester(semesterId)

    suspend fun insertSession(session: ClassSessionEntity): Long = classSessionDao.insert(session)
    suspend fun updateSession(session: ClassSessionEntity) = classSessionDao.update(session)
    suspend fun deleteSession(session: ClassSessionEntity) = classSessionDao.delete(session)

    suspend fun insertDeadline(deadline: DeadlineEntity): Long = deadlineDao.insert(deadline)
    suspend fun updateDeadline(deadline: DeadlineEntity) = deadlineDao.update(deadline)
    suspend fun deleteDeadline(deadline: DeadlineEntity) = deadlineDao.delete(deadline)
    suspend fun setDeadlineDone(id: Long, isDone: Boolean) = deadlineDao.setDone(id, isDone)

    suspend fun insertSemester(semester: SemesterEntity): Long = semesterDao.insert(semester)
    suspend fun updateSemester(semester: SemesterEntity) = semesterDao.update(semester)
    suspend fun deleteSemester(semester: SemesterEntity) = semesterDao.delete(semester)

    suspend fun insertCourse(course: CourseEntity): Long = courseDao.insert(course)
    suspend fun updateCourse(course: CourseEntity) = courseDao.update(course)
    suspend fun deleteCourse(course: CourseEntity) = courseDao.delete(course)

    suspend fun updateCreditsPerYear(creditsPerYear: Int) {
        settingsDao.upsert(
            SettingsEntity(
                id = SettingsEntity.SINGLE_ROW_ID,
                creditsPerYear = creditsPerYear,
            ),
        )
    }

    suspend fun ensureDefaultSettings() {
        if (settingsDao.getSettings() == null) {
            settingsDao.upsert(SettingsEntity())
        }
    }
}
