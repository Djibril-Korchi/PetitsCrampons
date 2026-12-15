package com.example.coachfootjeune.ui.match

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.MainActivity
import com.example.coachfootjeune.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MatchChronoService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collecte: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var dernierContenu: Pair<String, String>? = null

    private val session: MatchSession
        get() = (application as CoachFootApplication).container.matchSession

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        creerCanal()
        val state = session.uiState.value
        demarrerPremierPlan(construireNotification(titre(state), texte(state)))
        acquerirWakeLock()
        if (collecte == null) {
            collecte = scope.launch { session.uiState.collect(::surEtat) }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
        super.onDestroy()
    }

    private fun surEtat(state: MatchUiState) {
        if (state.signalRotationEnAttente) {
            AndroidSignalRotation(this).declencher()
            session.signalRotationDeclenche()
        }
        if (state.enPause) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }
        val contenu = titre(state) to texte(state)
        if (contenu != dernierContenu) {
            dernierContenu = contenu
            getSystemService(NotificationManager::class.java)
                .notify(ID_NOTIFICATION, construireNotification(contenu.first, contenu.second))
        }
    }

    private fun titre(state: MatchUiState): String =
        getString(R.string.notification_match_titre, state.numeroMatch, formaterChrono(state.tempsEcouleMs))

    private fun texte(state: MatchUiState): String =
        if (state.alerteRotation) {
            getString(R.string.match_rotation_alerte)
        } else {
            getString(R.string.match_rotation_dans, formaterCompteARebours(state.rotationRestanteMs))
        }

    private fun construireNotification(titre: String, texte: String): Notification {
        val ouvrirApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(
                Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP,
            ),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, ID_CANAL)
            .setSmallIcon(R.drawable.ic_notification_chrono)
            .setContentTitle(titre)
            .setContentText(texte)
            .setContentIntent(ouvrirApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun demarrerPremierPlan(notification: Notification) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, ID_NOTIFICATION, notification, type)
    }

    private fun creerCanal() {
        val canal = NotificationChannel(
            ID_CANAL,
            getString(R.string.notification_canal_chrono),
            NotificationManager.IMPORTANCE_LOW,
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    private fun acquerirWakeLock() {
        if (wakeLock?.isHeld == true) return
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, TAG_WAKE_LOCK)
            .apply { acquire(DUREE_MAX_WAKE_LOCK_MS) }
    }

    companion object {
        private const val ID_CANAL = "chrono_match"
        private const val ID_NOTIFICATION = 1
        private const val TAG_WAKE_LOCK = "CoachFootJeune:chrono"
        private const val DUREE_MAX_WAKE_LOCK_MS = 3 * 60 * 60 * 1_000L

        fun demarrer(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, MatchChronoService::class.java))
        }
    }
}
