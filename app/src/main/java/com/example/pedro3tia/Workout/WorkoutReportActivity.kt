package com.example.pedro3tia.Workout

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pedro3tia.Data.AppDatabase
import com.example.pedro3tia.Data.Entity.WorkoutReportEntity
import com.example.pedro3tia.R
import com.example.pedro3tia.databinding.ActivityWorkoutReportBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WorkoutReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkoutReportBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: WorkoutReportAdapter
    private val reportList = mutableListOf<WorkoutReportEntity>()
    private var highlightedReportId: Int = -1
    private var currentCategory: String = CalisthenicsWorkoutData.PROGRAM_CATEGORY

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.forLanguageTag("id-ID"))

    companion object {
        const val EXTRA_HIGHLIGHT_REPORT_ID = "extra_highlight_report_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityWorkoutReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = AppDatabase.getInstance(this)
        highlightedReportId = intent.getIntExtra(EXTRA_HIGHLIGHT_REPORT_ID, -1)

        adapter = WorkoutReportAdapter(
            items = reportList,
            onItemClick = { selected -> bindLatestSessionCard(selected) },
            onDeleteClick = { selected -> confirmDeleteReport(selected) }
        )

        binding.rvWorkoutReports.layoutManager = LinearLayoutManager(this)
        binding.rvWorkoutReports.adapter = adapter

        binding.btnBack.setOnClickListener { finish() }

        binding.btnStartAgain.setOnClickListener {
            val intent = Intent(this, WorkoutSessionActivity::class.java).apply {
                if (currentCategory.equals(PilatesWorkoutData.PROGRAM_CATEGORY, ignoreCase = true)) {
                    putExtra(WorkoutSessionActivity.EXTRA_PROGRAM, WorkoutSessionActivity.PROGRAM_PILATES)
                }
            }
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadReports()
    }

    private fun loadReports() {
        lifecycleScope.launch {
            val allReports = db.workoutReportDao().getAll()
            reportList.clear()
            reportList.addAll(allReports)
            adapter.notifyDataSetChanged()

            bindSummaryStats(allReports)
            renderWeeklyChart(allReports)

            if (allReports.isEmpty()) {
                binding.tvEmptyReport.visibility = View.VISIBLE
                binding.cardLatestSession.visibility = View.GONE
            } else {
                binding.tvEmptyReport.visibility = View.GONE
                val featured = allReports.firstOrNull { it.id == highlightedReportId } ?: allReports.first()
                bindLatestSessionCard(featured)
            }
        }
    }

    private fun bindSummaryStats(reports: List<WorkoutReportEntity>) {
        val totalSessions = reports.size
        val totalSeconds = reports.sumOf { it.durationSeconds }
        val totalCalories = reports.sumOf { it.calories }

        binding.tvTotalSessions.text = totalSessions.toString()
        binding.tvTotalCalories.text = totalCalories.toString()

        if (totalSeconds >= 60) {
            binding.tvTotalDuration.text = ((totalSeconds + 30) / 60).toString()
            binding.tvTotalDurationLabel.text = "Total Menit"
        } else {
            binding.tvTotalDuration.text = totalSeconds.toString()
            binding.tvTotalDurationLabel.text = "Total Detik"
        }
    }

    private fun bindLatestSessionCard(report: WorkoutReportEntity) {
        currentCategory = report.category
        binding.cardLatestSession.visibility = View.VISIBLE
        binding.tvLatestDate.text = dateFormatter.format(Date(report.completedAt))
        binding.tvLatestProgram.text = "${report.category} — ${report.programName}"

        val durationText = if (report.durationSeconds >= 60) {
            "${(report.durationSeconds + 30) / 60} menit"
        } else {
            "${report.durationSeconds} detik"
        }
        binding.tvLatestMetrics.text =
            "${report.completedExercises}/${report.totalExercises} gerakan • $durationText • ${report.calories} kkal"

        val breakdownLines = if (report.exerciseSummary.isBlank()) {
            "Tidak ada rincian gerakan."
        } else {
            report.exerciseSummary.split("|").joinToString("\n") { token ->
                val parts = token.split(":")
                val name = parts.getOrNull(0).orEmpty()
                val done = parts.getOrNull(1) == "1"
                if (done) "✓  $name (Selesai)" else "○  $name (Dilewati)"
            }
        }
        binding.tvLatestExerciseBreakdown.text = breakdownLines
    }

    private fun renderWeeklyChart(reports: List<WorkoutReportEntity>) {
        val container = binding.layoutWeeklyChart
        container.removeAllViews()

        val dayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        val dailyCalories = IntArray(7) { 0 }

        // Hitung awal minggu (Senin 00:00)
        val weekStartCal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val weekStartMillis = weekStartCal.timeInMillis

        val todayCal = Calendar.getInstance()
        val todayIndex = (todayCal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Senin=0 .. Minggu=6

        reports.forEach { report ->
            if (report.completedAt >= weekStartMillis) {
                val cal = Calendar.getInstance().apply { timeInMillis = report.completedAt }
                val idx = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
                if (idx in 0..6) {
                    dailyCalories[idx] += report.calories.coerceAtLeast(10)
                }
            }
        }

        val weeklyTotal = dailyCalories.sum()
        binding.tvWeeklyBadge.text = "$weeklyTotal kkal minggu ini"

        val maxVal = (dailyCalories.maxOrNull() ?: 0).coerceAtLeast(100)
        val density = resources.displayMetrics.density
        val maxBarHeightPx = (74 * density).toInt()
        val minBarHeightPx = (10 * density).toInt()
        val barWidthPx = (18 * density).toInt()

        val limeColor = ContextCompat.getColor(this, R.color.lime)
        val borderColor = ContextCompat.getColor(this, R.color.border)
        val offWhiteColor = ContextCompat.getColor(this, R.color.off_white)
        val mutedColor = ContextCompat.getColor(this, R.color.muted_gray)

        for (i in 0..6) {
            val column = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            }

            val value = dailyCalories[i]
            val ratio = value.toFloat() / maxVal.toFloat()
            val barHeightPx = if (value > 0) {
                (minBarHeightPx + (maxBarHeightPx - minBarHeightPx) * ratio).toInt()
            } else {
                minBarHeightPx
            }

            // Label angka di atas bar (jika ada aktivitas)
            val tvVal = TextView(this).apply {
                text = if (value > 0) value.toString() else ""
                textSize = 9f
                setTextColor(limeColor)
                gravity = Gravity.CENTER
            }
            column.addView(tvVal)

            // Batang grafik
            val barView = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(barWidthPx, barHeightPx).apply {
                    topMargin = (4 * density).toInt()
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 6 * density
                    setColor(if (value > 0) limeColor else borderColor)
                }
            }
            column.addView(barView)

            // Label hari (Sen..Min)
            val tvDay = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (6 * density).toInt()
                }
                text = dayLabels[i]
                textSize = 11f
                setTextColor(if (i == todayIndex) offWhiteColor else mutedColor)
            }
            column.addView(tvDay)

            container.addView(column)
        }
    }

    private fun confirmDeleteReport(report: WorkoutReportEntity) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Laporan")
            .setMessage("Yakin ingin menghapus riwayat latihan \"${report.programName}\"?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    db.workoutReportDao().delete(report)
                    loadReports()
                }
            }
            .show()
    }
}
