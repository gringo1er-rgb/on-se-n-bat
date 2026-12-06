package fr.delaguila.onseenbat

import android.animation.ObjectAnimator
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import kotlin.math.roundToInt
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var soundPool: SoundPool
    private var soundId = 0
    private var streamId = 0
    private var taps = 0
    private lateinit var root: FrameLayout
    private lateinit var bigButton: Button
    private lateinit var counterText: TextView
    private lateinit var phraseText: TextView

    private val phrases = listOf(
        "On s'en bat. Point.",
        "C'est noté. On s'en bat quand même.",
        "Tu appuyes, on s'en bat.",
        "La vie est trop courte pour s'en soucier.",
        "Encore ? Bah oui, on s'en bat.",
        "Zéro souci à compter.",
        "Ce bouton a un avis très tranché.",
        "Le stress vient de quitter le corps.",
        "À partir de maintenant : on s'en bat.",
        "Même le bouton s'en bat.",
    )

    private val emojis = listOf("🥚", "💥", "😎", "🤷", "🍆", "🎶", "😂", "🫠")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        root = findViewById(R.id.root)
        bigButton = findViewById(R.id.big_button)
        counterText = findViewById(R.id.counter_text)
        phraseText = findViewById(R.id.phrase_text)

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        soundPool = SoundPool.Builder().setMaxStreams(2).setAudioAttributes(attrs).build()

        try {
            val assetName = try {
                assets.openFd("chant.mp3").close(); "chant.mp3"
            } catch (e: Exception) { "chant.wav" }
            assets.openFd(assetName).use { afd ->
                soundId = soundPool.load(afd, 1)
            }
        } catch (e: Exception) { /* pas de son: l'app tourne quand même */ }

        taps = getPrefs().getInt("taps", 0)
        updateCounter()

        bigButton.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    onBeat()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopSound()
                    v.performClick()
                    true
                }
                else -> false
            }
        }
    }

    private fun stopSound() {
        if (streamId != 0) {
            soundPool.stop(streamId)
            streamId = 0
        }
    }

    private fun onBeat() {
        // Instantané : SoundPool déjà chargé en mémoire ; boucle tant qu'on maintient
        stopSound()
        streamId = soundPool.play(soundId, 1f, 1f, 1, 1, 1f)

        taps++
        getPrefs().edit { putInt("taps", taps) }
        updateCounter()
        phraseText.text = phrases[Random.nextInt(phrases.size)]

        wobble(bigButton)
        vibrate()
        for (i in 0 until 6) spawnFallingEmoji()
    }

    private fun updateCounter() {
        counterText.text = when {
            taps == 0 -> "Le compteur de foutage de raie : 0"
            taps < 10 -> "On s'en bat depuis $taps fois"
            taps < 100 -> "Foutage de raie accumulé : $taps — bravo."
            else -> "$taps fois qu'on s'en bat. C'est devenu un mode de vie."
        }
    }

    private fun wobble(v: View) {
        ObjectAnimator.ofFloat(v, "rotation", 0f, -6f, 6f, -4f, 4f, 0f)
            .setDuration(350).start()
        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60)
            .withEndAction { v.animate().scaleX(1f).scaleY(1f).setDuration(120).start() }
            .start()
    }

    private fun spawnFallingEmoji() {
        val tv = TextView(this)
        tv.text = emojis[Random.nextInt(emojis.size)]
        tv.textSize = (28 + Random.nextInt(26)).toFloat()
        val lp = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
        )
        lp.gravity = Gravity.TOP or Gravity.START
        tv.translationX = Random.nextInt(0, maxOf(root.width - 80, 100)).toFloat()
        root.addView(tv, lp)
        tv.animate()
            .translationY(root.height.toFloat() + 100f)
            .rotation(Random.nextInt(-360, 360).toFloat())
            .alpha(0.3f)
            .setDuration((1200 + Random.nextInt(900)).toLong())
            .withEndAction { root.removeView(tv) }
            .start()
    }

    private fun vibrate() {
        try {
            val vib = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(40)
            }
        } catch (e: Exception) { /* vibreur indisponible: on s'en bat */ }
    }

    private fun getPrefs() = getSharedPreferences("onseenbat", Context.MODE_PRIVATE)

    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
    }
}
