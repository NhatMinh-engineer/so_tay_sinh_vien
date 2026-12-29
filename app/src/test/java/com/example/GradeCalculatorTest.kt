package com.example

import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.SemesterEntity
import com.example.ui.screens.grades.AcademicRank
import com.example.ui.screens.grades.CourseInputMode
import com.example.ui.screens.grades.GradeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class GradeCalculatorTest {

    @Test
    fun testCase1_semester1WithFailingCourse() {
        val sem1 = SemesterEntity(id = 1L, name = "Học kỳ 1", orderIndex = 0)
        val courses = listOf(
            CourseEntity(
                id = 1L,
                semesterId = 1L,
                code = null,
                name = "Môn A",
                credits = 3,
                inputMode = CourseInputMode.FINAL_ONLY,
                finalScore = 8.7,
            ),
            CourseEntity(
                id = 2L,
                semesterId = 1L,
                code = null,
                name = "Môn B",
                credits = 2,
                inputMode = CourseInputMode.FINAL_ONLY,
                finalScore = 6.5,
            ),
            CourseEntity(
                id = 3L,
                semesterId = 1L,
                code = null,
                name = "Môn C",
                credits = 4,
                inputMode = CourseInputMode.FINAL_ONLY,
                finalScore = 3.5,
            ),
        )

        val result = GradeCalculator.calculateCumulativeSummary(
            semesters = listOf(sem1),
            allCourses = courses,
            creditsPerYear = 32,
        )

        val semSummary = result.semesterSummaries.single()
        assertEquals(BigDecimal("1.79"), semSummary.gpa)
        assertEquals(AcademicRank.YEU, semSummary.rank)

        assertTrue(result.hasAnyCourses)
        assertEquals(BigDecimal("1.79"), result.gpa)
        assertEquals(AcademicRank.YEU, result.rank)
        assertEquals(5, result.accumulatedCredits)
        assertNull(result.warning)
    }

    @Test
    fun testCase2_retakeReplacesLowerScore() {
        val sem1 = SemesterEntity(id = 1L, name = "Học kỳ 1", orderIndex = 0)
        val sem2 = SemesterEntity(id = 2L, name = "Học kỳ 2", orderIndex = 1)
        val courses = listOf(
            CourseEntity(
                id = 1L,
                semesterId = 1L,
                code = null,
                name = "Môn A",
                credits = 3,
                inputMode = CourseInputMode.FINAL_ONLY,
                finalScore = 8.7,
            ),
            CourseEntity(
                id = 2L,
                semesterId = 1L,
                code = null,
                name = "Môn B",
                credits = 2,
                inputMode = CourseInputMode.FINAL_ONLY,
                finalScore = 6.5,
            ),
            CourseEntity(
                id = 3L,
                semesterId = 1L,
                code = null,
                name = "Môn C",
                credits = 4,
                inputMode = CourseInputMode.FINAL_ONLY,
                finalScore = 3.5,
            ),
            CourseEntity(
                id = 4L,
                semesterId = 2L,
                code = null,
                name = "  môn   c  ",
                credits = 4,
                inputMode = CourseInputMode.FINAL_ONLY,
                finalScore = 7.2,
            ),
        )

        val result = GradeCalculator.calculateCumulativeSummary(
            semesters = listOf(sem1, sem2),
            allCourses = courses,
            creditsPerYear = 32,
        )

        assertEquals(BigDecimal("3.12"), result.gpa)
        assertEquals(AcademicRank.KHA, result.rank)
        assertEquals(9, result.accumulatedCredits)
        assertNull(result.warning)
    }

    @Test
    fun testCase3_processExamFormulaAndConversion() {
        val process = GradeCalculator.parseScore("8")!!
        val exam = GradeCalculator.parseScore("7")!!
        val finalScore = GradeCalculator.calculateProcessExamScore(process, exam)
        val conversion = GradeCalculator.convertScore10(finalScore)

        assertEquals(BigDecimal("7.4"), finalScore)
        assertEquals("B", conversion.letter)
        assertEquals(BigDecimal("3.0"), conversion.gpa4)
        assertTrue(conversion.isPassed)
    }

    @Test
    fun testCase4_singleFailingCourseProducesZeroGpaAndWarning() {
        val sem1 = SemesterEntity(id = 1L, name = "Học kỳ 1", orderIndex = 0)
        val courses = listOf(
            CourseEntity(
                id = 1L,
                semesterId = 1L,
                code = "IT101",
                name = "Nhập môn",
                credits = 3,
                inputMode = CourseInputMode.FINAL_ONLY,
                finalScore = 2.0,
            ),
        )

        val result = GradeCalculator.calculateCumulativeSummary(
            semesters = listOf(sem1),
            allCourses = courses,
            creditsPerYear = 32,
        )

        assertTrue(result.hasAnyCourses)
        assertEquals(BigDecimal("0.00"), result.gpa)
        assertEquals(0, result.accumulatedCredits)
        assertEquals(AcademicRank.KEM, result.rank)
        val warning = result.warning
        assertNotNull(warning)
        assertEquals(1, warning!!.yearLevel)
        assertEquals(BigDecimal("1.20"), warning.thresholdGpa)
    }

    @Test
    fun testCase5_noCoursesShowsNoGradeAndNoWarning() {
        val result = GradeCalculator.calculateCumulativeSummary(
            semesters = emptyList(),
            allCourses = emptyList(),
            creditsPerYear = 32,
        )

        assertTrue(!result.hasAnyCourses)
        assertNull(result.gpa)
        assertEquals(0, result.accumulatedCredits)
        assertNull(result.rank)
        assertNull(result.warning)
    }

    @Test
    fun extra_roundingHalfUpAndCommaParsing() {
        val parsed = GradeCalculator.parseScore("8,45")
        assertNotNull(parsed)
        assertEquals(BigDecimal("8.5"), GradeCalculator.roundScore10(parsed!!))
        assertEquals("A", GradeCalculator.convertScore10(parsed).letter)

        // Same code matches even with different names/casing/spaces
        val sem1 = SemesterEntity(id = 1L, name = "HK1", orderIndex = 0)
        val sem2 = SemesterEntity(id = 2L, name = "HK2", orderIndex = 1)
        val courses = listOf(
            CourseEntity(1L, 1L, " CS101 ", "Cấu trúc dữ liệu", 3, CourseInputMode.FINAL_ONLY, finalScore = 5.0),
            CourseEntity(2L, 2L, "cs101", "CTDL & GT", 3, CourseInputMode.FINAL_ONLY, finalScore = 8.5),
        )
        val res = GradeCalculator.calculateCumulativeSummary(listOf(sem1, sem2), courses, 32)
        assertEquals(3, res.accumulatedCredits)
        assertEquals(BigDecimal("3.70"), res.gpa)
    }
}
