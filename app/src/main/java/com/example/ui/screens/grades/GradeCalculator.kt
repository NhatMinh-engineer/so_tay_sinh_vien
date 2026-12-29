package com.example.ui.screens.grades

import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.SemesterEntity
import com.example.data.local.entity.SettingsEntity
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

object CourseInputMode {
    const val FINAL_ONLY = "FINAL_ONLY"
    const val PROCESS_EXAM = "PROCESS_EXAM"
}

enum class AcademicRank(val labelVi: String) {
    XUAT_SAC("Xuất sắc"),
    GIOI("Giỏi"),
    KHA("Khá"),
    TRUNG_BINH("Trung bình"),
    YEU("Yếu"),
    KEM("Kém"),
}

data class GradeConversion(
    val finalScore10: BigDecimal,
    val letter: String,
    val gpa4: BigDecimal,
    val isPassed: Boolean,
)

data class AcademicWarning(
    val yearLevel: Int,
    val isYearFourOrMore: Boolean,
    val thresholdGpa: BigDecimal,
    val currentGpa: BigDecimal,
)

data class SemesterSummary(
    val semester: SemesterEntity,
    val courses: List<CourseEntity>,
    val gpa: BigDecimal?,
    val rank: AcademicRank?,
    val totalCredits: Int,
)

data class CumulativeSummary(
    val hasAnyCourses: Boolean,
    val gpa: BigDecimal?,
    val accumulatedCredits: Int,
    val rank: AcademicRank?,
    val warning: AcademicWarning?,
    val semesterSummaries: List<SemesterSummary>,
)

object GradeCalculator {

    private val ZERO = BigDecimal.ZERO
    private val TEN = BigDecimal("10")
    private val WEIGHT_PROCESS = BigDecimal("0.4")
    private val WEIGHT_EXAM = BigDecimal("0.6")

    private val THRESHOLD_A_PLUS = BigDecimal("9.0")
    private val THRESHOLD_A = BigDecimal("8.5")
    private val THRESHOLD_B_PLUS = BigDecimal("8.0")
    private val THRESHOLD_B = BigDecimal("7.0")
    private val THRESHOLD_C_PLUS = BigDecimal("6.5")
    private val THRESHOLD_C = BigDecimal("5.5")
    private val THRESHOLD_D_PLUS = BigDecimal("5.0")
    private val THRESHOLD_D = BigDecimal("4.0")

    private val RANK_XUAT_SAC = BigDecimal("3.60")
    private val RANK_GIOI = BigDecimal("3.20")
    private val RANK_KHA = BigDecimal("2.50")
    private val RANK_TRUNG_BINH = BigDecimal("2.00")
    private val RANK_YEU = BigDecimal("1.00")

    private val WARN_YEAR_1 = BigDecimal("1.20")
    private val WARN_YEAR_2 = BigDecimal("1.40")
    private val WARN_YEAR_3 = BigDecimal("1.60")
    private val WARN_YEAR_4_PLUS = BigDecimal("1.80")

    /**
     * Parses a decimal string accepting both comma ',' and dot '.', validating range [0, 10].
     */
    fun parseScore(raw: String): BigDecimal? {
        val cleaned = raw.trim().replace(',', '.')
        if (cleaned.isEmpty()) return null
        val value = cleaned.toBigDecimalOrNull() ?: return null
        if (value < ZERO || value > TEN) return null
        return value
    }

    /**
     * Computes final 10-point score rounded to 1 decimal place (0.05 rounds UP).
     */
    fun roundScore10(score: BigDecimal): BigDecimal =
        score.setScale(1, RoundingMode.HALF_UP)

    /**
     * Computes final score from process (40%) and exam (60%), rounded to 1 decimal place (HALF_UP).
     */
    fun calculateProcessExamScore(processScore: BigDecimal, examScore: BigDecimal): BigDecimal {
        val raw = processScore.multiply(WEIGHT_PROCESS).add(examScore.multiply(WEIGHT_EXAM))
        return roundScore10(raw)
    }

    fun convertScore10(score10: BigDecimal): GradeConversion {
        val rounded = roundScore10(score10)
        val (letter, gpa4, passed) = when {
            rounded >= THRESHOLD_A_PLUS -> Triple("A+", BigDecimal("4.0"), true)
            rounded >= THRESHOLD_A -> Triple("A", BigDecimal("3.7"), true)
            rounded >= THRESHOLD_B_PLUS -> Triple("B+", BigDecimal("3.5"), true)
            rounded >= THRESHOLD_B -> Triple("B", BigDecimal("3.0"), true)
            rounded >= THRESHOLD_C_PLUS -> Triple("C+", BigDecimal("2.5"), true)
            rounded >= THRESHOLD_C -> Triple("C", BigDecimal("2.0"), true)
            rounded >= THRESHOLD_D_PLUS -> Triple("D+", BigDecimal("1.5"), true)
            rounded >= THRESHOLD_D -> Triple("D", BigDecimal("1.0"), true)
            else -> Triple("F", BigDecimal("0.0"), false)
        }
        return GradeConversion(
            finalScore10 = rounded,
            letter = letter,
            gpa4 = gpa4,
            isPassed = passed,
        )
    }

    fun convertScore10(score10: Double): GradeConversion =
        convertScore10(BigDecimal.valueOf(score10))

    /**
     * Classifies a GPA already rounded to 2 decimal places.
     */
    fun classifyGpa(roundedGpa2: BigDecimal): AcademicRank {
        val gpa = roundedGpa2.setScale(2, RoundingMode.HALF_UP)
        return when {
            gpa >= RANK_XUAT_SAC -> AcademicRank.XUAT_SAC
            gpa >= RANK_GIOI -> AcademicRank.GIOI
            gpa >= RANK_KHA -> AcademicRank.KHA
            gpa >= RANK_TRUNG_BINH -> AcademicRank.TRUNG_BINH
            gpa >= RANK_YEU -> AcademicRank.YEU
            else -> AcademicRank.KEM
        }
    }

    fun calculateSemesterSummary(
        semester: SemesterEntity,
        courses: List<CourseEntity>,
    ): SemesterSummary {
        if (courses.isEmpty()) {
            return SemesterSummary(
                semester = semester,
                courses = emptyList(),
                gpa = null,
                rank = null,
                totalCredits = 0,
            )
        }

        var weightedSum = ZERO
        var totalCredits = 0
        for (course in courses) {
            if (course.credits <= 0) continue
            val conv = convertScore10(course.finalScore)
            val creditsBd = BigDecimal.valueOf(course.credits.toLong())
            weightedSum = weightedSum.add(conv.gpa4.multiply(creditsBd))
            totalCredits += course.credits
        }

        if (totalCredits == 0) {
            return SemesterSummary(
                semester = semester,
                courses = courses,
                gpa = null,
                rank = null,
                totalCredits = 0,
            )
        }

        val gpa = weightedSum.divide(
            BigDecimal.valueOf(totalCredits.toLong()),
            2,
            RoundingMode.HALF_UP,
        )
        return SemesterSummary(
            semester = semester,
            courses = courses,
            gpa = gpa,
            rank = classifyGpa(gpa),
            totalCredits = totalCredits,
        )
    }

    fun calculateCumulativeSummary(
        semesters: List<SemesterEntity>,
        allCourses: List<CourseEntity>,
        creditsPerYear: Int = SettingsEntity.DEFAULT_CREDITS_PER_YEAR,
    ): CumulativeSummary {
        val safeM = if (creditsPerYear > 0) creditsPerYear else SettingsEntity.DEFAULT_CREDITS_PER_YEAR
        val coursesBySemester = allCourses.groupBy { it.semesterId }
        val sortedSemesters = semesters.sortedWith(
            compareBy<SemesterEntity> { it.orderIndex }.thenBy { it.id },
        )

        val semesterSummaries = sortedSemesters.map { sem ->
            calculateSemesterSummary(sem, coursesBySemester[sem.id].orEmpty())
        }

        if (allCourses.isEmpty()) {
            return CumulativeSummary(
                hasAnyCourses = false,
                gpa = null,
                accumulatedCredits = 0,
                rank = null,
                warning = null,
                semesterSummaries = semesterSummaries,
            )
        }

        val uniqueBestCourses = deduplicateKeepingHighestScore(allCourses)

        var weightedSum = ZERO
        var totalGpaCredits = 0
        var accumulatedCredits = 0
        for (course in uniqueBestCourses) {
            if (course.credits <= 0) continue
            val conv = convertScore10(course.finalScore)
            val creditsBd = BigDecimal.valueOf(course.credits.toLong())
            weightedSum = weightedSum.add(conv.gpa4.multiply(creditsBd))
            totalGpaCredits += course.credits
            if (conv.isPassed) {
                accumulatedCredits += course.credits
            }
        }

        val cumulativeGpa = if (totalGpaCredits > 0) {
            weightedSum.divide(
                BigDecimal.valueOf(totalGpaCredits.toLong()),
                2,
                RoundingMode.HALF_UP,
            )
        } else {
            BigDecimal("0.00")
        }

        val rank = classifyGpa(cumulativeGpa)
        val warning = evaluateWarning(
            accumulatedCredits = accumulatedCredits,
            creditsPerYear = safeM,
            roundedGpa2 = cumulativeGpa,
        )

        return CumulativeSummary(
            hasAnyCourses = true,
            gpa = cumulativeGpa,
            accumulatedCredits = accumulatedCredits,
            rank = rank,
            warning = warning,
            semesterSummaries = semesterSummaries,
        )
    }

    fun evaluateWarning(
        accumulatedCredits: Int,
        creditsPerYear: Int,
        roundedGpa2: BigDecimal,
    ): AcademicWarning? {
        val m = if (creditsPerYear > 0) creditsPerYear else SettingsEntity.DEFAULT_CREDITS_PER_YEAR
        val (yearLevel, isFourOrMore, threshold) = when {
            accumulatedCredits < m -> Triple(1, false, WARN_YEAR_1)
            accumulatedCredits < 2 * m -> Triple(2, false, WARN_YEAR_2)
            accumulatedCredits < 3 * m -> Triple(3, false, WARN_YEAR_3)
            else -> Triple(4, true, WARN_YEAR_4_PLUS)
        }
        return if (roundedGpa2 < threshold) {
            AcademicWarning(
                yearLevel = yearLevel,
                isYearFourOrMore = isFourOrMore,
                thresholdGpa = threshold,
                currentGpa = roundedGpa2,
            )
        } else {
            null
        }
    }

    /**
     * Two courses represent the same subject if:
     * - both have non-blank codes and normalized codes match; OR
     * - either lacks a code and normalized names match.
     * Keeps the attempt with the highest rounded finalScore.
     */
    internal fun deduplicateKeepingHighestScore(courses: List<CourseEntity>): List<CourseEntity> {
        val groups = mutableListOf<MutableList<CourseEntity>>()

        for (course in courses) {
            val matchingGroup = groups.firstOrNull { group ->
                group.any { existing -> isSameCourse(existing, course) }
            }
            if (matchingGroup != null) {
                matchingGroup.add(course)
            } else {
                groups.add(mutableListOf(course))
            }
        }

        return groups.map { group ->
            group.maxWith(
                compareBy<CourseEntity> { roundScore10(BigDecimal.valueOf(it.finalScore)) }
                    .thenBy { it.credits }
                    .thenBy { it.id },
            )
        }
    }

    internal fun isSameCourse(a: CourseEntity, b: CourseEntity): Boolean {
        val codeA = normalizeText(a.code)
        val codeB = normalizeText(b.code)
        return if (codeA.isNotEmpty() && codeB.isNotEmpty()) {
            codeA == codeB
        } else {
            normalizeText(a.name) == normalizeText(b.name)
        }
    }

    private fun normalizeText(raw: String?): String =
        raw?.trim()
            ?.replace(Regex("\\s+"), " ")
            ?.lowercase(Locale.ROOT)
            .orEmpty()

    fun formatGpa(gpa: BigDecimal): String =
        gpa.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

    fun formatScore10(score: BigDecimal): String =
        score.setScale(1, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

    fun formatScore10(score: Double): String =
        formatScore10(BigDecimal.valueOf(score))

    fun formatGpa4(gpa4: BigDecimal): String =
        gpa4.setScale(1, RoundingMode.HALF_UP).toPlainString().replace('.', ',')
}
