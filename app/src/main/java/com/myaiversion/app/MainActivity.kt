package com.myaiversion.app

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TTSHelper.init(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 80, 50, 50)
        }

        val title = TextView(this).apply {
            text = "My AI VERSION"
            textSize = 26f
            setPadding(0, 0, 0, 40)
        }

        val btnPermissions = Button(this).apply {
            text = "১. মাইক্রোফোন ও কল পারমিশন দিন"
            setOnClickListener {
                ActivityCompat.requestPermissions(
                    this@MainActivity,
                    arrayOf(
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.READ_CALL_LOG,
                        Manifest.permission.READ_CONTACTS,
                        Manifest.permission.CALL_PHONE
                    ),
                    101
                )
            }
        }

        val btnNotification = Button(this).apply {
            text = "২. নোটিফিকেশন রিডার চালু করুন"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        val btnAccessibility = Button(this).apply {
            text = "৩. ভয়েস কন্ট্রোল (Accessibility) চালু করুন"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnTest = Button(this).apply {
            text = "৪. ভয়েস টেস্ট করুন"
            setOnClickListener {
                TTSHelper.speak("হ্যালো, আমি মাই এআই ভার্সন। আমি আপনার নির্দেশের জন্য প্রস্তুত।")
            }
        }

        layout.addView(title)
        layout.addView(btnPermissions)
        layout.addView(btnNotification)
        layout.addView(btnAccessibility)
        layout.addView(btnTest)

        setContentView(layout)
    }
}
