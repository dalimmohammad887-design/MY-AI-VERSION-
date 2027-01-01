package com.myaiversion.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class VoiceControlService : AccessibilityService() {

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var recognizerIntent: Intent
    private var pendingCallTarget: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        TTSHelper.init(this)
        setupSpeechRecognizer()
        startListening()
    }

    private fun setupSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
        }

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val command = matches?.firstOrNull()?.lowercase() ?: ""
                processVoiceCommand(command)
                restartListening()
            }

            override fun onError(error: Int) { restartListening() }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun startListening() {
        Handler(Looper.getMainLooper()).post {
            try {
                speechRecognizer.startListening(recognizerIntent)
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun restartListening() {
        Handler(Looper.getMainLooper()).postDelayed({ startListening() }, 1000)
    }

    private fun processVoiceCommand(command: String) {
        if (command.contains("ইমুতে যাও") || command.contains("open imo")) {
            TTSHelper.speak("ইমু ওপেন করছি")
            val launchIntent = packageManager.getLaunchIntentForPackage("com.imo.android.imoim")
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(launchIntent)
            }
        }
        else if (command.contains("কে কল দাও") || command.contains("কল দাও")) {
            val name = command.replace("কে কল দাও", "").replace("কল দাও", "").trim()
            if (name.isNotEmpty()) {
                pendingCallTarget = name
                TTSHelper.speak("$name কে কল দেওয়ার চেষ্টা করছি")
                searchAndClickInCurrentApp(name)
            }
        }
    }

    private fun searchAndClickInCurrentApp(targetName: String) {
        val rootNode = rootInActiveWindow ?: return
        val nodes = rootNode.findAccessibilityNodeInfosByText(targetName)
        if (!nodes.isNullOrEmpty()) {
            for (node in nodes) {
                var clickableNode: AccessibilityNodeInfo? = node
                while (clickableNode != null && !clickableNode.isClickable) {
                    clickableNode = clickableNode.parent
                }
                clickableNode?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
