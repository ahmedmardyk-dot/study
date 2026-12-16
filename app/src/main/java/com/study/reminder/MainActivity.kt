package com.study.reminder

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 48)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        scroll.addView(root)

        fun title(t: String) = TextView(this).apply {
            text = t; textSize = 22f; gravity = Gravity.START
            setPadding(0, 32, 0, 16)
        }
        fun button(t: String, onClick: () -> Unit) = Button(this).apply {
            text = t; setOnClickListener { onClick() }
        }

        root.addView(title("ذاكر يا علق 📚"))

        root.addView(TextView(this).apply {
            text = "اكتب رسايلك (كل رسالة في سطر). في كل مرة تفتح فيها التليفون هتظهر واحدة عشوائي."
        })

        val input = EditText(this).apply {
            setText(Messages.load(this@MainActivity).joinToString("\n"))
            minLines = 5
            gravity = Gravity.TOP or Gravity.START
        }
        root.addView(input)

        root.addView(button("حفظ الرسايل") {
            Messages.save(this, input.text.toString())
            Toast.makeText(this, "اتحفظت ✅", Toast.LENGTH_SHORT).show()
        })

        root.addView(title("الخطوات المطلوبة (مرة واحدة)"))

        root.addView(button("1) إذن عرض الرسالة فوق التطبيقات") {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            )
        })

        root.addView(button("2) إذن الإشعارات") {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            } else {
                Toast.makeText(this, "مش محتاج على نسختك", Toast.LENGTH_SHORT).show()
            }
        })

        root.addView(button("3) تشغيل التذكير ▶️") {
            startForegroundService(Intent(this, UnlockService::class.java))
            Toast.makeText(this, "التذكير اشتغل ✅", Toast.LENGTH_SHORT).show()
        })

        root.addView(button("إيقاف التذكير ⏹️") {
            stopService(Intent(this, UnlockService::class.java))
            Toast.makeText(this, "اتوقف", Toast.LENGTH_SHORT).show()
        })

        root.addView(button("جرّب الرسالة دلوقتي") {
            startActivity(Intent(this, MessageActivity::class.java))
        })

        root.addView(TextView(this).apply {
            text = "\nملحوظة: في بعض الموبايلات (شاومي، أوبو، سامسونج) لازم تقفل \"توفير البطارية\" للتطبيق ده وتسمحله يشتغل في الخلفية."
            textSize = 13f
        })

        setContentView(scroll)
    }
}
