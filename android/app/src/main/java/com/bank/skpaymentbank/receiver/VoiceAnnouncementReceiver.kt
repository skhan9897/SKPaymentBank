package com.bank.skpaymentbank.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceAnnouncementReceiver : BroadcastReceiver() {

    private var tts: TextToSpeech? = null

    override fun onReceive(context: Context, intent: Intent) {
        if ("com.bank.skpaymentbank.ACTION_PAYMENT_RECEIVED" == intent.action) {
            val amount = intent.getDoubleExtra("amount", 0.0)
            val status = intent.getStringExtra("status")

            // Verified success only
            if ("SUCCESS" == status && amount > 0) {
                val announcement = "Received Rupees ${amount.toInt()} in S K Payment Bank"

                tts = TextToSpeech(context.applicationContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale("en", "IN")
                        tts?.speak(announcement, TextToSpeech.QUEUE_FLUSH, null, "PAYMENT_ANNOUNCEMENT")
                    }
                }
            }
        }
    }
}
