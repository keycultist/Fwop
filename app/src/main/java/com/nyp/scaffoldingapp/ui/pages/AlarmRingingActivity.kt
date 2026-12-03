
package com.nyp.scaffoldingapp.ui.pages

import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.*
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.nyp.scaffoldingapp.alarms.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlarmRingingActivity : ComponentActivity() {

    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null

    private var alarmId: String = ""
    private var alarmName: String = ""
    private var alarmDescription: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }

        alarmId = intent.getStringExtra("alarmId") ?: ""
        alarmName = intent.getStringExtra("alarmName") ?: "Alarm"
        alarmDescription =
            intent.getStringExtra("alarmDescription") ?: ""

        NotificationManagerCompat.from(this)
            .cancel(alarmId.hashCode())

        startRinging()

        setContent {
            MaterialTheme {
                RingingScreen(
                    alarmName = alarmName,
                    description = alarmDescription,
                    onSnooze = {
                        val alarm = AlarmRepository.getAlarms(this)
                            .find { it.id == alarmId }

                        if (alarm != null) {
                            stopRinging()
                            AlarmScheduler.scheduleSnooze(
                                this,
                                alarm,
                                5
                            )
                        }

                        finish()
                    },
                    onDismiss = {
                        stopRinging()
                        finish()
                    }
                )
            }
        }
    }

    private fun startRinging() {

        try {
            val soundUri =
                RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_ALARM
                ) ?: RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_NOTIFICATION
                )

            ringtone = RingtoneManager.getRingtone(
                this,
                soundUri
            )

            ringtone?.audioAttributes =
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(
                        AudioAttributes.CONTENT_TYPE_SONIFICATION
                    )
                    .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone?.isLooping = true
            }

            ringtone?.play()

        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            vibrator = if (Build.VERSION.SDK_INT >= 31) {
                val manager = getSystemService(
                    VIBRATOR_MANAGER_SERVICE
                ) as VibratorManager

                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as Vibrator
            }

            if (vibrator?.hasVibrator() == true) {
                val pattern = longArrayOf(
                    0, 500, 300, 500, 300, 500
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createWaveform(
                            pattern,
                            0
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, 0)
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopRinging() {
        try {
            ringtone?.stop()
            ringtone = null

            vibrator?.cancel()
            vibrator = null

            NotificationManagerCompat.from(this)
                .cancel(alarmId.hashCode())

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        stopRinging()
        super.onDestroy()
    }
}

@Composable
fun RingingScreen(
    alarmName: String,
    description: String,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    var sliderValue by remember { mutableFloatStateOf(0f) }

    var currentTime by remember {
        mutableStateOf(
            SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(Date())
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(Date())

            kotlinx.coroutines.delay(1000)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {

            Text(
                "ALARM",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 4.sp
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    currentTime,
                    fontSize = 76.sp,
                    style = MaterialTheme.typography.displayLarge
                )

                Text(
                    alarmName,
                    style = MaterialTheme.typography.headlineMedium
                )

                if (description.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Snooze · 5 minutes")
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    "Slide to dismiss",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Slider(
                    value = sliderValue,
                    onValueChange = {
                        sliderValue = it
                    },
                    onValueChangeFinished = {
                        if (sliderValue >= 0.95f) {
                            onDismiss()
                        }

                        sliderValue = 0f
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
