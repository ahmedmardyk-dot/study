package com.study.reminder

import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.Color
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.CycleInterpolator
import android.widget.*
import kotlin.random.Random

class MessageActivity : Activity() {

    private var ringtone: Ringtone? = null
    private var player: MediaPlayer? = null
    private val emojis = listOf("📚", "✏️", "🔥", "💪", "😤", "⏰", "🎯", "🧠", "🚀", "⭐", "📖", "🏆")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val msg = intent.getStringExtra("msg") ?: Messages.random(this)

        val frame = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#B71C1C"))
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
        }
        val msgView = TextView(this).apply {
            text = msg
            textSize = 34f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        content.addView(msgView, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 96 })
        val okBtn = Button(this).apply {
            text = "حاضر، هذاكر دلوقتي 💪"
            textSize = 18f
            setOnClickListener { finish() }
        }
        content.addView(okBtn)
        frame.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(frame)

        frame.post { startEmojiRain(frame) }
        startAnimations(frame, content, msgView, okBtn)
        playSound()
        vibrate()
    }

    private fun pulse(v: View, from: Float, to: Float, duration: Long) {
        val sx = ObjectAnimator.ofFloat(v, View.SCALE_X, from, to)
        val sy = ObjectAnimator.ofFloat(v, View.SCALE_Y, from, to)
        listOf(sx, sy).forEach {
            it.duration = duration
            it.repeatCount = ValueAnimator.INFINITE
            it.repeatMode = ValueAnimator.REVERSE
            it.interpolator = AccelerateDecelerateInterpolator()
            it.start()
        }
    }

    private fun startAnimations(frame: FrameLayout, content: View, msgView: View, okBtn: View) {
        // 1) هزة في أول الشاشة
        ObjectAnimator.ofFloat(content, View.TRANSLATION_X, 0f, 40f).apply {
            duration = 700
            interpolator = CycleInterpolator(6f)
            start()
        }
        // 2) الرسالة تنبض
        pulse(msgView, 1f, 1.12f, 600)
        // 3) الزرار ينبض
        pulse(okBtn, 1f, 1.08f, 450)
        // 4) الخلفية تتبدل بين الأحمر والبرتقالي
        ValueAnimator.ofObject(
            ArgbEvaluator(), Color.parseColor("#B71C1C"), Color.parseColor("#E65100")
        ).apply {
            duration = 900
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener { frame.setBackgroundColor(it.animatedValue as Int) }
            start()
        }
    }

    private fun startEmojiRain(frame: FrameLayout) {
        val w = frame.width
        val h = frame.height
        if (w == 0 || h == 0) return
        repeat(30) { i ->
            val tv = TextView(this).apply {
                text = emojis.random()
                textSize = Random.nextInt(24, 48).toFloat()
                x = Random.nextInt(0, w - 100).toFloat()
                y = -150f
            }
            frame.addView(tv, 0)  // وراء النص والزرار
            tv.animate()
                .translationY(h.toFloat() + 150f)
                .rotation(Random.nextInt(-180, 180).toFloat())
                .setStartDelay((i * 150).toLong())
                .setDuration(Random.nextLong(2500, 4500))
                .withEndAction { frame.removeView(tv) }
                .start()
        }
    }

    private fun playSound() {
        try {
            // لو حطيت ملف res/raw/reminder.mp3 هيشتغل، وإلا هيستخدم نغمة النظام
            val resId = resources.getIdentifier("reminder", "raw", packageName)
            if (resId != 0) {
                player = MediaPlayer.create(this, resId)?.apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    start()
                }
            } else {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ringtone = RingtoneManager.getRingtone(this, uri)?.apply {
                    audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                    play()
                }
            }
        } catch (_: Exception) {}
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        try {
            val v = getSystemService(Vibrator::class.java)
            v?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300, 150, 600), -1))
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        try { ringtone?.stop() } catch (_: Exception) {}
        try { player?.release() } catch (_: Exception) {}
        super.onDestroy()
    }
}
