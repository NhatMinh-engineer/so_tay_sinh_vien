package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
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

@Database(
    entities = [
        ClassSessionEntity::class,
        DeadlineEntity::class,
        SemesterEntity::class,
        CourseEntity::class,
        SettingsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun classSessionDao(): ClassSessionDao
    abstract fun deadlineDao(): DeadlineDao
    abstract fun semesterDao(): SemesterDao
    abstract fun courseDao(): CourseDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        private const val DATABASE_NAME = "student_notebook.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME,
                )
                    .addCallback(DefaultSettingsCallback)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private val DefaultSettingsCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL(
                    "INSERT OR IGNORE INTO settings (id, creditsPerYear) VALUES (${SettingsEntity.SINGLE_ROW_ID}, ${SettingsEntity.DEFAULT_CREDITS_PER_YEAR})",
                )
            }
        }
    }
}
