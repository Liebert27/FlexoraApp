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
    val breathingTip: String,
    val pilatesMove: PilatesMove? = null // diisi untuk gerakan pilates agar avatar bisa bergerak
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
            breathingTip = "Tarik napas saat menurunkan badan, embuskan napas saat mendorong ke atas.",
            pilatesMove = PilatesMove.PUSH_UP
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
            breathingTip = "Tarik napas saat turun ke posisi jongkok, embuskan napas saat berdiri.",
            pilatesMove = PilatesMove.SQUAT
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
            breathingTip = "Bernapas secara stabil dan teratur, jangan menahan napas selama plank.",
            pilatesMove = PilatesMove.PLANK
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
            breathingTip = "Embuskan napas saat mengangkat tubuh ke atas, tarik napas saat kembali berbaring.",
            pilatesMove = PilatesMove.SIT_UP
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
            breathingTip = "Jaga ritme napas tetap pendek dan konsisten mengikuti tempo lompatan.",
            pilatesMove = PilatesMove.JUMPING_JACK
        )
    )
}

object PilatesWorkoutData {
    const val PROGRAM_NAME = "Flexibility & Mobility"
    const val PROGRAM_CATEGORY = "Pilates"

    fun getExercises(): List<WorkoutExercise> = listOf(
        WorkoutExercise(
            id = 101,
            name = "The Hundred",
            type = ExerciseType.TIMER,
            targetValue = 40,
            setsInfo = "2 set • 40 detik",
            calories = 20,
            imageRes = R.drawable.pilates,
            targetMuscles = "Core, Perut, Hip Flexor",
            steps = listOf(
                "Berbaring telentang, angkat kepala dan bahu sedikit dari matras sambil menatap perut.",
                "Angkat kedua kaki lurus membentuk sudut sekitar 45 derajat dari lantai.",
                "Luruskan tangan di samping badan lalu pompa naik-turun dengan cepat dan pendek."
            ),
            breathingTip = "Tarik napas selama 5 pompaan, lalu embuskan napas selama 5 pompaan.",
            pilatesMove = PilatesMove.HUNDRED
        ),
        WorkoutExercise(
            id = 102,
            name = "Roll Up",
            type = ExerciseType.REPS,
            targetValue = 8,
            setsInfo = "2 set • 8 repetisi",
            calories = 15,
            imageRes = R.drawable.pilates,
            targetMuscles = "Perut, Punggung, Hamstring",
            steps = listOf(
                "Berbaring telentang dengan kaki lurus dan kedua tangan lurus di atas kepala.",
                "Angkat tangan ke atas lalu gulung tulang belakang satu per satu sampai duduk.",
                "Raih ujung kaki, lalu gulung kembali perlahan ke posisi berbaring."
            ),
            breathingTip = "Tarik napas saat mengangkat tangan, embuskan napas saat menggulung badan ke depan.",
            pilatesMove = PilatesMove.ROLL_UP
        ),
        WorkoutExercise(
            id = 103,
            name = "Single Leg Circle",
            type = ExerciseType.TIMER,
            targetValue = 30,
            setsInfo = "2 set • 30 detik",
            calories = 15,
            imageRes = R.drawable.pilates,
            targetMuscles = "Pinggul, Paha, Core",
            steps = listOf(
                "Berbaring telentang dengan tangan di samping badan dan satu kaki lurus di matras.",
                "Angkat kaki lainnya lurus ke atas dengan ujung kaki menunjuk ke langit-langit.",
                "Putar kaki membentuk lingkaran kecil, jaga pinggul tetap diam di matras."
            ),
            breathingTip = "Tarik napas di setengah putaran pertama, embuskan di setengah putaran berikutnya.",
            pilatesMove = PilatesMove.LEG_CIRCLE
        ),
        WorkoutExercise(
            id = 104,
            name = "Shoulder Bridge",
            type = ExerciseType.REPS,
            targetValue = 10,
            setsInfo = "2 set • 10 repetisi",
            calories = 20,
            imageRes = R.drawable.pilates,
            targetMuscles = "Glutes, Hamstring, Punggung Bawah",
            steps = listOf(
                "Berbaring telentang, tekuk lutut dan letakkan telapak kaki rata di matras.",
                "Angkat pinggul perlahan sampai bahu, pinggul, dan lutut membentuk garis lurus.",
                "Tahan sebentar, lalu turunkan pinggul ruas demi ruas ke matras."
            ),
            breathingTip = "Embuskan napas saat mengangkat pinggul, tarik napas saat menurunkannya.",
            pilatesMove = PilatesMove.SHOULDER_BRIDGE
        ),
        WorkoutExercise(
            id = 105,
            name = "Swimming",
            type = ExerciseType.TIMER,
            targetValue = 30,
            setsInfo = "2 set • 30 detik",
            calories = 20,
            imageRes = R.drawable.pilates,
            targetMuscles = "Punggung, Glutes, Bahu",
            steps = listOf(
                "Berbaring telungkup dengan tangan lurus ke depan dan kaki lurus ke belakang.",
                "Angkat dada sedikit, lalu angkat satu tangan dan kaki yang berlawanan.",
                "Ganti sisi dengan cepat dan terkontrol seperti gerakan berenang."
            ),
            breathingTip = "Tarik napas selama 5 hitungan, embuskan napas selama 5 hitungan.",
            pilatesMove = PilatesMove.SWIMMING
        )
    )
}
