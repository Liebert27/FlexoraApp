package com.example.pedro3tia.Workout

import androidx.annotation.DrawableRes
import com.example.pedro3tia.R

enum class ExerciseType {
    REPS,
    TIMER
}

data class WorkoutExercise(
    val id: Int,
    val name: String,
    val type: ExerciseType,
    val targetValue: Int, // jumlah repetisi jika REPS, atau detik jika TIMER
    val setsInfo: String,
    val calories: Int,
    @param:DrawableRes val imageRes: Int,
    val targetMuscles: String,
    val steps: List<String>,
    val breathingTip: String
) {
    fun formattedTarget(): String {
        return when (type) {
            ExerciseType.REPS -> "X$targetValue"
            ExerciseType.TIMER -> String.format("%02d:%02d", targetValue / 60, targetValue % 60)
        }
    }

    fun shortTargetLabel(): String {
        return when (type) {
            ExerciseType.REPS -> "x$targetValue"
            ExerciseType.TIMER -> "${targetValue}d"
        }
    }
}

object CalisthenicsWorkoutData {
    const val PROGRAM_NAME = "Bodyweight Foundations"
    const val PROGRAM_CATEGORY = "Calisthenics"
    const val DEFAULT_REST_SECONDS = 15

    fun getExercises(): List<WorkoutExercise> = listOf(
        WorkoutExercise(
            id = 1,
            name = "Push-up",
            type = ExerciseType.REPS,
            targetValue = 12,
            setsInfo = "3 set • 12 repetisi",
            calories = 35,
            imageRes = R.drawable.pushup,
            targetMuscles = "Dada, Bahu, Trisep, Core",
            steps = listOf(
                "Posisikan kedua telapak tangan sedikit lebih lebar dari bahu dengan tubuh lurus dari kepala hingga tumit.",
                "Turunkan dada perlahan mendekati lantai sambil menjaga siku membentuk sudut sekitar 45 derajat.",
                "Dorong tubuh kembali ke posisi awal secara terkontrol tanpa menurunkan pinggul."
            ),
            breathingTip = "Tarik napas saat menurunkan badan, embuskan napas saat mendorong ke atas."
        ),
        WorkoutExercise(
            id = 2,
            name = "Bodyweight Squat",
            type = ExerciseType.REPS,
            targetValue = 15,
            setsInfo = "3 set • 15 repetisi",
            calories = 35,
            imageRes = R.drawable.bodyweight_squat,
            targetMuscles = "Paha Depan, Glutes, Hamstring",
            steps = listOf(
                "Berdiri dengan kaki dibuka selebar bahu dan ujung kaki sedikit mengarah keluar.",
                "Dorong pinggul ke belakang lalu tekuk lutut seperti hendak duduk hingga paha sejajar lantai.",
                "Jaga dada tetap tegak, lalu dorong tumit untuk kembali berdiri tegak."
            ),
            breathingTip = "Tarik napas saat turun ke posisi jongkok, embuskan napas saat berdiri."
        ),
        WorkoutExercise(
            id = 3,
            name = "Plank",
            type = ExerciseType.TIMER,
            targetValue = 40,
            setsInfo = "3 set • 40 detik",
            calories = 25,
            imageRes = R.drawable.plank,
            targetMuscles = "Core, Perut, Punggung Bawah, Bahu",
            steps = listOf(
                "Topang tubuh dengan kedua lengan bawah (siku tepat di bawah bahu) dan ujung kaki.",
                "Kencangkan otot perut dan bokong agar garis punggung hingga kaki tetap lurus.",
                "Tahan posisi ini selama timer berjalan tanpa menjatuhkan pinggul."
            ),
            breathingTip = "Bernapas secara stabil dan teratur, jangan menahan napas selama plank."
        ),
        WorkoutExercise(
            id = 4,
            name = "Sit-up",
            type = ExerciseType.REPS,
            targetValue = 15,
            setsInfo = "3 set • 15 repetisi",
            calories = 25,
            imageRes = R.drawable.situp,
            targetMuscles = "Otot Perut (Abs), Hip Flexor",
            steps = listOf(
                "Berbaring telentang dengan lutut ditekuk dan telapak kaki menapak rata di lantai.",
                "Letakkan tangan di belakang kepala atau menyilang di dada tanpa menarik leher.",
                "Angkat tubuh bagian atas ke arah lutut dengan mengaktifkan otot perut, lalu turunkan perlahan."
            ),
            breathingTip = "Embuskan napas saat mengangkat tubuh ke atas, tarik napas saat kembali berbaring."
        ),
        WorkoutExercise(
            id = 5,
            name = "Jumping Jack",
            type = ExerciseType.TIMER,
            targetValue = 30,
            setsInfo = "3 set • 30 detik",
            calories = 30,
            imageRes = R.drawable.jumping_jack,
            targetMuscles = "Full Body, Kardio, Betis, Bahu",
            steps = listOf(
                "Berdiri tegak dengan kedua kaki rapat dan tangan lurus di samping tubuh.",
                "Lompat sambil membuka kedua kaki selebar bahu dan mengangkat kedua tangan hingga bertemu di atas kepala.",
                "Lompat kembali ke posisi awal dengan ritme cepat namun mendarat lembut di ujung kaki."
            ),
            breathingTip = "Jaga ritme napas tetap pendek dan konsisten mengikuti tempo lompatan."
        )
    )
}
