package com.example.coachfootjeune.ui.match

import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

fun interface SignalRotation {
    fun declencher()
}

class AndroidSignalRotation(context: Context) : SignalRotation {

    private val appContext = context.applicationContext

    override fun declencher() {
        vibrer()
        jouerSon()
    }

    private fun vibrer() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            appContext.getSystemService(Vibrator::class.java)
        }
        vibrator?.vibrate(VibrationEffect.createWaveform(MOTIF_VIBRATION, PAS_DE_REPETITION))
    }

    private fun jouerSon() {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        RingtoneManager.getRingtone(appContext, uri)?.play()
    }

    private companion object {
        val MOTIF_VIBRATION = longArrayOf(0, 400, 200, 400, 200, 400)
        const val PAS_DE_REPETITION = -1
    }
}
