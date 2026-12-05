package pb.first_app.callblockerandroid

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pb.first_app.callblockerandroid.app.CallBlockerApplication

class CallScreeningService : CallScreeningService() {

    private val serviceScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        Log.d("ScreeningTest", "onScreenCall was invoked")

        val incomingNumber = callDetails.handle
            ?.schemeSpecificPart
            ?.filter { it in '0'..'9' }
            .orEmpty()

        Log.d("ScreeningTest", "Incoming digits: $incomingNumber")

        serviceScope.launch {
            val isBlocked = try {
                if (incomingNumber.isEmpty()) {
                    false
                } else {
                    val app = application as CallBlockerApplication

                    val savedNumbers = app.database
                        .blockedNumberDao()
                        .getAllBlockedNumbers()
                        .first()

                    savedNumbers.any { blockedNumber ->
                        val savedDigits = blockedNumber.phoneNumber
                            .filter { it in '0'..'9' }

                        if (
                            incomingNumber.length >= 10 &&
                            savedDigits.length >= 10
                        ) {
                            incomingNumber.takeLast(10) ==
                                    savedDigits.takeLast(10)
                        } else {
                            incomingNumber == savedDigits
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("ScreeningTest", "Database check failed", e)
                false
            }

            Log.d("ScreeningTest", "Number blocked: $isBlocked")

            val response = CallResponse.Builder()
                .setDisallowCall(isBlocked)
                .setRejectCall(isBlocked)
                .setSkipCallLog(false)
                .setSkipNotification(false)
                .build()

            respondToCall(callDetails, response)

            if (isBlocked) {
                showBlockedCallNotification(incomingNumber)
            }
        }
    }

    private fun showBlockedCallNotification(number: String) {
        val channelId = "blocked_calls"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Blocked calls",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications when a call is blocked"
            }

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.d("ScreeningTest", "Notification permission not granted")
            return
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.sym_call_missed)
            .setContentTitle("Call blocked")
            .setContentText("Blocked call from $number")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(this).notify(
                System.currentTimeMillis().toInt(),
                notification
            )
        } catch (e: SecurityException) {
            Log.e("ScreeningTest", "Unable to show notification", e)
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}