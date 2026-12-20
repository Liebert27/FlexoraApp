package com.example.pedro3tia.Workout

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.speech.tts.TextToSpeech
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pedro3tia.R
import com.example.pedro3tia.databinding.ActivityWorkoutSessionBinding
import java.util.Locale

class WorkoutSessionActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityWorkoutSessionBinding

    // Program yang dijalankan: Calisthenics (default) atau Pilates
    private val isPilates by lazy { intent.getStringExtra(EXTRA_PROGRAM) == PROGRAM_PILATES }
    private val exercises by lazy {
        if (isPilates) PilatesWorkoutData.getExercises() else CalisthenicsWorkoutData.getExercises()
    }
    private var currentIndex = 0
    private var isRestMode = false
    private var isAnimationTabSelected = true
    private var isSoundEnabled = true

    // Timer state
    private var activeTimer: CountDownTimer? = null
    private var remainingMillis = 0L
    private var isTimerPaused = false

    // Tracking hasil sesi latihan
    private var sessionStartMillis = 0L
    private val completedExercisesMap = mutableMapOf<Int, Boolean>()

    // Animasi & Text-to-Speech
    private var pulseAnimator: ObjectAnimator? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    companion object {
        const val EXTRA_START_INDEX = "extra_start_index"
        const val EXTRA_PROGRAM = "extra_program"
        const val PROGRAM_PILATES = "pilates"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityWorkoutSessionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sessionStartMillis = System.currentTimeMillis()
        currentIndex = intent.getIntExtra(EXTRA_START_INDEX, 0).coerceIn(0, exercises.lastIndex)

        // Inisialisasi TextToSpeech untuk panduan suara
        try {
            tts = TextToSpeech(this, this)
        } catch (_: Exception) {
            isTtsReady = false
        }

        setupListeners()
        setupBackNavigation()
        showExercise(currentIndex)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val indoResult = tts?.setLanguage(Locale.forLanguageTag("id-ID"))
            if (indoResult == TextToSpeech.LANG_MISSING_DATA || indoResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
            isTtsReady = true
            if (!isRestMode) {
                val ex = exercises[currentIndex]
                speak("Mulai ${ex.name}, ${ex.setsInfo}")
            }
        }
    }

    private fun setupListeners() {
        // Tombol tutup (mode latihan & mode istirahat)
        binding.btnCloseExercise.setOnClickListener { confirmExitSession() }
        binding.btnCloseRest.setOnClickListener { confirmExitSession() }

        // Toggle suara panduan
        binding.btnSoundToggle.setOnClickListener {
            isSoundEnabled = !isSoundEnabled
            binding.btnSoundToggle.setImageResource(
                if (isSoundEnabled) R.drawable.ic_volume_on else R.drawable.ic_volume_off
            )
            if (!isSoundEnabled) {
                tts?.stop()
            } else {
                speak("Suara panduan aktif")
            }
        }

        // Segmented tab: Animasi | Panduan
        binding.tabAnimation.setOnClickListener { selectMediaTab(showAnimation = true) }
        binding.tabGuide.setOnClickListener { selectMediaTab(showAnimation = false) }

        // Tombol info (i)
        binding.btnExerciseInfo.setOnClickListener {
            showExerciseInfoDialog(exercises[currentIndex])
        }
        binding.btnRestInfo.setOnClickListener {
            showExerciseInfoDialog(exercises[currentIndex])
        }

        // Klik avatar pilates: hentikan / jalankan lagi gerakannya
        binding.avatarExercise.setOnClickListener {
            if (binding.avatarExercise.isPlaying) binding.avatarExercise.stop()
            else binding.avatarExercise.start()
        }

        // Tombol utama: SELESAI (untuk REPS) atau JEDA/LANJUTKAN (untuk TIMER)
        binding.btnPrimaryAction.setOnClickListener {
            val exercise = exercises[currentIndex]
            if (exercise.type == ExerciseType.REPS) {
                markExerciseCompletedAndAdvance()
            } else {
                toggleExerciseTimerPause()
            }
        }

        // Tombol Sebelumnya & Lewati
        binding.btnPrevious.setOnClickListener {
            if (currentIndex > 0) {
                cancelTimer()
                currentIndex--
                showExercise(currentIndex)
            }
        }

        binding.btnSkip.setOnClickListener {
            skipCurrentExercise()
        }

        // Tombol layar Rest: + 10d & Lewati Istirahat
        binding.btnAddRestTime.setOnClickListener {
            if (isRestMode) {
                remainingMillis += 10_000L
                startRestTimer(remainingMillis)
                speak("Tambah 10 detik")
            }
        }

        binding.btnSkipRest.setOnClickListener {
            cancelTimer()
            showExercise(currentIndex)
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                confirmExitSession()
            }
        })
    }

    private fun selectMediaTab(showAnimation: Boolean) {
        isAnimationTabSelected = showAnimation
        val limeColor = ContextCompat.getColor(this, R.color.lime)
        val charcoalColor = ContextCompat.getColor(this, R.color.charcoal)
        val mutedColor = ContextCompat.getColor(this, R.color.muted_gray)

        if (showAnimation) {
            binding.tabAnimation.setCardBackgroundColor(limeColor)
            binding.tvTabAnimation.setTextColor(charcoalColor)
            binding.tabGuide.setCardBackgroundColor(Color.TRANSPARENT)
            binding.tvTabGuide.setTextColor(mutedColor)

            val hasAvatar = exercises[currentIndex].pilatesMove != null
            binding.imgExercise.visibility = if (hasAvatar) View.GONE else View.VISIBLE
            binding.avatarExercise.visibility = if (hasAvatar) View.VISIBLE else View.GONE
            binding.scrollGuide.visibility = View.GONE
            binding.cardExerciseMedia.setCardBackgroundColor(Color.WHITE)
        } else {
            binding.tabAnimation.setCardBackgroundColor(Color.TRANSPARENT)
            binding.tvTabAnimation.setTextColor(mutedColor)
            binding.tabGuide.setCardBackgroundColor(limeColor)
            binding.tvTabGuide.setTextColor(charcoalColor)

            binding.imgExercise.visibility = View.GONE
            binding.avatarExercise.visibility = View.GONE
            binding.scrollGuide.visibility = View.VISIBLE
            binding.cardExerciseMedia.setCardBackgroundColor(
                ContextCompat.getColor(this, R.color.slate)
            )
        }
    }

    private fun showExercise(index: Int) {
        isRestMode = false
        isTimerPaused = false
        cancelTimer()

        val exercise = exercises[index]

        binding.main.setBackgroundColor(ContextCompat.getColor(this, R.color.charcoal))
        binding.layoutRest.visibility = View.GONE
        binding.layoutExercise.visibility = View.VISIBLE

        // Progress bar & indikator gerakan
        val progressPercent = ((index + 1) * 100) / exercises.size
        binding.progressWorkout.progress = progressPercent
        binding.tvStepIndicator.text = "Gerakan ${index + 1} dari ${exercises.size}"

        // Bind data gerakan
        binding.imgExercise.setImageResource(exercise.imageRes)
        exercise.pilatesMove?.let { binding.avatarExercise.setMove(it) }
        binding.tvExerciseName.text = exercise.name
        binding.tvGuideMuscles.text = exercise.targetMuscles
        binding.tvGuideSteps.text = exercise.steps
            .mapIndexed { i, step -> "${i + 1}. $step" }
            .joinToString("\n\n")
        binding.tvGuideBreathing.text = exercise.breathingTip

        // Reset ke tab Animasi setiap pindah gerakan
        selectMediaTab(showAnimation = true)

        // Tombol Previous aktif/nonaktif
        binding.btnPrevious.isEnabled = index > 0
        binding.btnPrevious.alpha = if (index > 0) 1.0f else 0.45f

        startIllustrationPulse()

        if (exercise.type == ExerciseType.REPS) {
            binding.tvExerciseMetric.text = exercise.formattedTarget()
            binding.btnPrimaryAction.text = "SELESAI"
            binding.btnPrimaryAction.setIconResource(R.drawable.ic_check)
            speak("${exercise.name}, ${exercise.targetValue} repetisi")
        } else {
            remainingMillis = exercise.targetValue * 1000L
            updateTimerText(remainingMillis, isRest = false)
            binding.btnPrimaryAction.text = "JEDA"
            binding.btnPrimaryAction.setIconResource(R.drawable.ic_pause)
            speak("${exercise.name}, ${exercise.targetValue} detik, mulai")
            startExerciseTimer(remainingMillis)
        }
    }

    private fun showRestScreen(nextIndex: Int) {
        isRestMode = true
        cancelTimer()
        stopIllustrationPulse()

        val nextExercise = exercises[nextIndex]

        binding.main.setBackgroundColor(ContextCompat.getColor(this, R.color.lime))
        binding.layoutExercise.visibility = View.GONE
        binding.layoutRest.visibility = View.VISIBLE

        binding.tvNextProgress.text = "Selanjutnya ${nextIndex + 1}/${exercises.size}"
        binding.tvNextExerciseTitle.text = "${nextExercise.name}  ${nextExercise.shortTargetLabel()}"
        binding.imgNextExercise.setImageResource(nextExercise.imageRes)
        val nextMove = nextExercise.pilatesMove
        binding.imgNextExercise.visibility = if (nextMove != null) View.GONE else View.VISIBLE
        binding.avatarNextExercise.visibility = if (nextMove != null) View.VISIBLE else View.GONE
        if (nextMove != null) {
            binding.avatarNextExercise.setMove(nextMove)
            binding.avatarNextExercise.start()
        }

        remainingMillis = CalisthenicsWorkoutData.DEFAULT_REST_SECONDS * 1000L
        updateTimerText(remainingMillis, isRest = true)
        speak("Istirahat. Selanjutnya ${nextExercise.name}")
        startRestTimer(remainingMillis)
    }

    private fun startExerciseTimer(durationMillis: Long) {
        cancelTimer()
        activeTimer = object : CountDownTimer(durationMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                updateTimerText(millisUntilFinished, isRest = false)
                val sec = ((millisUntilFinished + 999L) / 1000L).toInt()
                if (sec in 1..3) {
                    speak(sec.toString())
                }
            }

            override fun onFinish() {
                remainingMillis = 0L
                updateTimerText(0L, isRest = false)
                markExerciseCompletedAndAdvance()
            }
        }.start()
    }

    private fun startRestTimer(durationMillis: Long) {
        cancelTimer()
        activeTimer = object : CountDownTimer(durationMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                updateTimerText(millisUntilFinished, isRest = true)
                val sec = ((millisUntilFinished + 999L) / 1000L).toInt()
                if (sec in 1..3) {
                    speak(sec.toString())
                }
            }

            override fun onFinish() {
                remainingMillis = 0L
                updateTimerText(0L, isRest = true)
                showExercise(currentIndex)
            }
        }.start()
    }

    private fun toggleExerciseTimerPause() {
        if (isTimerPaused) {
            isTimerPaused = false
            binding.btnPrimaryAction.text = "JEDA"
            binding.btnPrimaryAction.setIconResource(R.drawable.ic_pause)
            startIllustrationPulse()
            startExerciseTimer(remainingMillis)
        } else {
            isTimerPaused = true
            cancelTimer()
            stopIllustrationPulse()
            binding.btnPrimaryAction.text = "LANJUTKAN"
            binding.btnPrimaryAction.setIconResource(R.drawable.ic_play)
        }
    }

    private fun markExerciseCompletedAndAdvance() {
        cancelTimer()
        completedExercisesMap[exercises[currentIndex].id] = true
        proceedToNextOrFinish()
    }

    private fun skipCurrentExercise() {
        cancelTimer()
        if (completedExercisesMap[exercises[currentIndex].id] != true) {
            completedExercisesMap[exercises[currentIndex].id] = false
        }
        proceedToNextOrFinish()
    }

    private fun proceedToNextOrFinish() {
        if (currentIndex < exercises.lastIndex) {
            currentIndex++
            showRestScreen(currentIndex)
        } else {
            finishWorkoutSession()
        }
    }

    private fun finishWorkoutSession() {
        cancelTimer()
        stopIllustrationPulse()
        speak("Selamat, latihan selesai")

        val elapsedSeconds = ((System.currentTimeMillis() - sessionStartMillis) / 1000L)
            .toInt()
            .coerceAtLeast(1)

        var completedCount = 0
        var totalCalories = 0
        val summaryParts = mutableListOf<String>()

        exercises.forEach { ex ->
            val isDone = completedExercisesMap[ex.id] == true
            if (isDone) {
                completedCount++
                totalCalories += ex.calories
            }
            summaryParts.add("${ex.name}:${if (isDone) 1 else 0}")
        }

        val intent = Intent(this, WorkoutCompletedActivity::class.java).apply {
            putExtra(
                WorkoutCompletedActivity.EXTRA_PROGRAM_NAME,
                if (isPilates) PilatesWorkoutData.PROGRAM_NAME else CalisthenicsWorkoutData.PROGRAM_NAME
            )
            putExtra(
                WorkoutCompletedActivity.EXTRA_CATEGORY,
                if (isPilates) PilatesWorkoutData.PROGRAM_CATEGORY else CalisthenicsWorkoutData.PROGRAM_CATEGORY
            )
            putExtra(WorkoutCompletedActivity.EXTRA_COMPLETED_COUNT, completedCount)
            putExtra(WorkoutCompletedActivity.EXTRA_TOTAL_COUNT, exercises.size)
            putExtra(WorkoutCompletedActivity.EXTRA_DURATION_SECONDS, elapsedSeconds)
            putExtra(WorkoutCompletedActivity.EXTRA_CALORIES, totalCalories)
            putExtra(WorkoutCompletedActivity.EXTRA_EXERCISE_SUMMARY, summaryParts.joinToString("|"))
        }
        startActivity(intent)
        finish()
    }

    private fun updateTimerText(millis: Long, isRest: Boolean) {
        val totalSec = ((millis + 999L) / 1000L).toInt().coerceAtLeast(0)
        val formatted = String.format(Locale.getDefault(), "%02d:%02d", totalSec / 60, totalSec % 60)
        if (isRest) {
            binding.tvRestTimer.text = formatted
        } else {
            binding.tvExerciseMetric.text = formatted
        }
    }

    private fun startIllustrationPulse() {
        stopIllustrationPulse()
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.04f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.04f)
        pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(binding.imgExercise, scaleX, scaleY).apply {
            duration = 950L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
        if (exercises[currentIndex].pilatesMove != null) binding.avatarExercise.start()
    }

    private fun stopIllustrationPulse() {
        pulseAnimator?.cancel()
        pulseAnimator = null
        binding.avatarExercise.stop()
        binding.avatarNextExercise.stop()
        binding.imgExercise.scaleX = 1f
        binding.imgExercise.scaleY = 1f
    }

    private fun showExerciseInfoDialog(exercise: WorkoutExercise) {
        val wasRunningTimer = !isRestMode && exercise.type == ExerciseType.TIMER && !isTimerPaused
        if (wasRunningTimer) {
            toggleExerciseTimerPause()
        }

        val message = buildString {
            append("Target Otot: ${exercise.targetMuscles}\n")
            append("Target: ${exercise.setsInfo}\n\n")
            append("Langkah:\n")
            exercise.steps.forEachIndexed { idx, step ->
                append("${idx + 1}. $step\n")
            }
            append("\nPernapasan: ${exercise.breathingTip}")
        }

        AlertDialog.Builder(this)
            .setTitle(exercise.name)
            .setMessage(message)
            .setPositiveButton("Mengerti") { dialog, _ ->
                dialog.dismiss()
                if (wasRunningTimer && isTimerPaused) {
                    toggleExerciseTimerPause()
                }
            }
            .setOnCancelListener {
                if (wasRunningTimer && isTimerPaused) {
                    toggleExerciseTimerPause()
                }
            }
            .show()
    }

    private fun confirmExitSession() {
        val currentEx = exercises[currentIndex]
        val wasRunningTimer = !isRestMode && currentEx.type == ExerciseType.TIMER && !isTimerPaused
        if (wasRunningTimer) {
            toggleExerciseTimerPause()
        }

        AlertDialog.Builder(this)
            .setTitle("Akhiri Latihan?")
            .setMessage("Progres sesi latihan saat ini belum tersimpan jika kamu keluar sekarang.")
            .setNegativeButton("Lanjutkan") { dialog, _ ->
                dialog.dismiss()
                if (wasRunningTimer && isTimerPaused) {
                    toggleExerciseTimerPause()
                }
            }
            .setPositiveButton("Keluar") { _, _ ->
                cancelTimer()
                finish()
            }
            .show()
    }

    private fun speak(text: String) {
        if (isSoundEnabled && isTtsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    private fun cancelTimer() {
        activeTimer?.cancel()
        activeTimer = null
    }

    override fun onPause() {
        super.onPause()
        val currentEx = exercises[currentIndex]
        if (!isRestMode && currentEx.type == ExerciseType.TIMER && !isTimerPaused) {
            toggleExerciseTimerPause()
        }
    }

    override fun onDestroy() {
        cancelTimer()
        stopIllustrationPulse()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
