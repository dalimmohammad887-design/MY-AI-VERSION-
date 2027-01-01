package com.myaiversion.app

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificationReaderService : NotificationListenerService() {

    override fun onCreate() {
        super.onCreate()
        TTSHelper.init(this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val packageName = sbn?.packageName ?: return
        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""

        if (title.isEmpty() && text.isEmpty()) return

        val messageToSpeak = when {
            packageName.contains("facebook.orca") -> {
                "মেসেঞ্জারে $title মেসেজ দিয়েছেন। মেসেজটি হলো: $text"
            }
            packageName.contains("facebook.katana") -> {
                "ফেসবুক থেকে নোটিফিকেশন এসেছে: $title, $text"
            }
            packageName.contains("imo") -> {
                "ইমুতে $title মেসেজ দিয়েছেন: $text"
            }
            packageName.contains("whatsapp") -> {
                "হোয়াটসঅ্যাপে $title লিখেছেন: $text"
            }
            else -> {
                val appName = getAppName(packageName)
                "$appName অ্যাপ থেকে নোটিফিকেশন এসেছে: $title, $text"
            }
        }

        TTSHelper.speak(messageToSpeak)
    }

    private fun getAppName(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            "অজানা"
        }
    }
}
