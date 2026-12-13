package com.example.pedro3tia.Workout

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pedro3tia.Data.Entity.WorkoutReportEntity
import com.example.pedro3tia.databinding.ItemWorkoutReportBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkoutReportAdapter(
    private val items: List<WorkoutReportEntity>,
    private val onItemClick: (WorkoutReportEntity) -> Unit,
    private val onDeleteClick: (WorkoutReportEntity) -> Unit
) : RecyclerView.Adapter<WorkoutReportAdapter.ReportViewHolder>() {

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

    inner class ReportViewHolder(val binding: ItemWorkoutReportBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemWorkoutReportBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val item = items[position]
        val percent = if (item.totalExercises > 0) {
            (item.completedExercises * 100) / item.totalExercises
        } else {
            0
        }

        val durationLabel = if (item.durationSeconds >= 60) {
            val mins = (item.durationSeconds + 30) / 60
            "$mins mnt"
        } else {
            "${item.durationSeconds} dtk"
        }

        holder.binding.tvItemProgram.text = item.programName
        holder.binding.tvItemDate.text = "${item.category} • ${dateFormatter.format(Date(item.completedAt))}"
        holder.binding.tvItemPercent.text = "$percent%"
        holder.binding.tvItemExercises.text = "${item.completedExercises}/${item.totalExercises} gerakan"
        holder.binding.tvItemDuration.text = durationLabel
        holder.binding.tvItemCalories.text = "${item.calories} kkal"

        holder.binding.root.setOnClickListener { onItemClick(item) }
        holder.binding.btnDeleteReport.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = items.size
}
