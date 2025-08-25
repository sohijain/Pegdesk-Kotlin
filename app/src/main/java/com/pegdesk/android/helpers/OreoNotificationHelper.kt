package com.pegdesk.android.repository.com.pegdesk.android.helpers

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.ApprovalStatusActivity
import com.pegdesk.android.views.main.MainActivity


@RequiresApi(Build.VERSION_CODES.O)
class OreoNotificationHelper(context: Context) : ContextWrapper(context) {

    private val CHANNEL_ID = "com.pegdesk.android"
    private val CHANNEL_NAME = "PegDesk"

    private var notifManager: NotificationManager? = null

    init {
        createChannels()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createChannels() {

        val hostChannel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT
        )
        hostChannel.enableLights(true)
        hostChannel.lightColor = ContextCompat.getColor(baseContext, R.color.secondary)
        hostChannel.setShowBadge(true)
        hostChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        getManager().createNotificationChannel(hostChannel)


    }

    //Create the notification that’ll be posted to Channel One//

    public fun getNotification(
        title: String,
        body: String,
        userId: Int?,
        leave_id: Int?,
        token: String?
    ): NotificationCompat.Builder {

        val resultIntent = if (token != null) {
            Intent(this, ApprovalStatusActivity::class.java)
        } else {
            Intent(this, MainActivity::class.java)
        }

        resultIntent.putExtra(PegDeskConstants.USER_ID, userId)
        resultIntent.putExtra(PegDeskConstants.LEAVE_ID, leave_id)
        resultIntent.putExtra(PegDeskConstants.BUNDLE_AUTO_TOKEN, token)

        // resultIntent.putExtra(Constants.CLIENT_ID, eventId)

        val resultPendingIntent: PendingIntent? = TaskStackBuilder.create(this).run {
            // Add the intent, which inflates the back stack
            addNextIntentWithParentStack(resultIntent)
            // Get the PendingIntent containing the entire back stack
            getPendingIntent(
                0,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        return NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(resultPendingIntent)
            .setSmallIcon(R.drawable.new_logo)
            .setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.new_logo))
            .setAutoCancel(true)
    }

    //Create the notification that’ll be posted to Channel One//
    @RequiresApi(api = Build.VERSION_CODES.O)
    fun getHostNotification(notificationSoundPath: Uri?, hour: Int?): NotificationCompat.Builder? {
        var title = ""
        if (hour != null) {
            if (hour == 17) {
                title = (getString(R.string.app_name))
            } else if (hour == 21) {
                title = getString(R.string.app_name)
            }
        }
        return NotificationCompat.Builder(
            applicationContext,
            CHANNEL_ID
        )
            .setSmallIcon(R.drawable.new_logo)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(title)

            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setSound(notificationSoundPath)
            .setColor(ContextCompat.getColor(this, R.color.primary))
    }


    //Just for checking
    fun notify(id: Int, notification: NotificationCompat.Builder) {
        getManager().notify(id, notification.build())
    }


    private fun getManager(): NotificationManager {
        if (notifManager == null) {
            notifManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        }
        return notifManager as NotificationManager
    }

}