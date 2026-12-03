
package com.nyp.scaffoldingapp.alarms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {

                Log.d(
                    "AlarmBootReceiver",
                    "Restoring scheduled alarms"
                )

                AlarmScheduler.refreshAll(context)
            }
        }
    }
}
