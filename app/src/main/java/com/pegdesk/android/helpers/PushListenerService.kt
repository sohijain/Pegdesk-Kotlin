package com.pegdesk.android.repository.com.pegdesk.android.helpers

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.managers.SharedPrefManager
import org.json.JSONObject
import kotlin.random.Random

class PushListenerService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)

//        Log.d(
//            TAG,
//            "Registering push notifications token: $token"
//        )
//        SharedPrefManager.getInstance(applicationContext).setPreference(MemorialConstants.PUSH_NOTIFCATIONS,token)
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener(OnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w(
                        "Message",
                        "Fetching FCM registration token failed",
                        task.exception
                    )
                    return@OnCompleteListener
                }
                val token = task.result
                Log.d(
                    "Message",
                    "Registering push notifications token: $token"
                )

                if (applicationContext != null) {
                    SharedPrefManager.getInstance(applicationContext)
                        .setPreference(PegDeskConstants.PUSH_NOTIFCATIONS, token)
                }
            })

//        MyPinpointApp.getPinpointManager(applicationContext)?.getNotificationClient()
//            ?.registerDeviceToken(token)
    }


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "Message: " + remoteMessage.data)


        /*
        * {aps={"t":"tn","user_id":187,"message":"Test Notification for Memorials 1680267389808","send_by":187}}
        * */
//        {aps={"data":{"date":"2023-04-17T00:00:00.000Z","client_note":"Notification ","practitioner_id":"448","end_time":"2023-04-17T15:40:00.000Z","available":true,"appointment_number":"#TC-LC617423","unavailable_time_at":null,"created_at":"2023-04-17T11:16:08.317Z","type":null,"start_time":"2023-04-17T14:40:00.000Z","slot_duration":60,"active_status":"active","session_room":{"room_id":"643d2a77affdea979d3ca440","active_status":"active","updated_at":"2023-04-17T11:16:08.321Z","room_meta_data":{"template":"temocare_createown_09ddcd33-e28e-4790-a9d4-eb6affc4b20d","recording_info":null,"created_at":"2023-04-17T11:16:07.564Z","description":"This is a sample description for the room","enabled":true,"updated_at":"2023-04-17T11:16:07.101Z","name":"new-room-1681730165696","template_id":"635a4ea2b8fb87e17d0d90bf","id":"643d2a77affdea979d3ca440","region":"in","customer_id":"635a4e35e08863a3f2f9d32f","app_id":"635a4e35e08863a3f2f9d330","customer":"635a4e35e08863a3f2f9d32f"},"appointment_id":"1791","created_at":"2023-04-17T11:16:08.321Z","id":1862},"practitioner_note":null,"updated_at":"2023-04-17T11:16:28.071Z","user_id":"195","id":1791,"day":"monday","age":25,"status":"accepted"},"t":"ses_st","receiver_id":"195","message":"Meeting #TC-LC617423 in room 643d2a77affdea979d3ca440 has begun.","sender_id":"448","token":"eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJhY2Nlc3Nfa2V5IjoiNjM1YTRlMzVlMDg4NjNhM2YyZjlkMzMyIiwicm9vbV9pZCI6IjY0M2QyYTc3YWZmZGVhOTc5ZDNjYTQ0MCIsInVzZXJfaWQiOiI0NDgiLCJyb2xlIjoicHJhY3RpdGlvbmVyIiwianRpIjoiZjI4NzE0OTItOTU4OS00NjZiLTg3NDAtZjNmZmNlNmEwZjBhIiwidHlwZSI6ImFwcCIsInZlcnNpb24iOjIsImV4cCI6MTY4MTgxNzA4N30.3Xclgv9PysFb_7WhkQAs-FCpz8Hb9dhwqTiLPylRM6s"}}

        val user_id: Int? = JSONObject(remoteMessage.data.get("aps")).optInt("sender_id")

        val leave_id: Int? = JSONObject(remoteMessage.data.get("aps")).optInt("leave_id")
        //val clientId: String? = JSONObject(remoteMessage.data.get("aps")).getString("event_id")
        val message = JSONObject(remoteMessage.data.get("aps")).optString("message")
            ?: remoteMessage.data.toString()
        val token = JSONObject(remoteMessage.data.get("aps")).optString("token")


//        val message = map.get("message") ?: remoteMessage.data.toString()

        val notificationHelper = OreoNotificationHelper(baseContext)

        if (token != null) {
            val notificationBuilder = notificationHelper.getNotification(
                "PegDesk",
                 message, user_id, leave_id, token
            )


            notificationHelper.notify(Random.nextInt(), notificationBuilder)

        } else {
            val notificationBuilder = notificationHelper.getNotification(
                "PegDesk",
                 message, user_id, leave_id,null
            )


            notificationHelper.notify(Random.nextInt(), notificationBuilder)

        }


        /*  val notificationClient: NotificationClient? = MyPinpointApp.getPinpointManager(
              applicationContext
          )?.getNotificationClient()
          val notificationDetails = NotificationDetails.builder()
              .from(remoteMessage.from)
              .mapData(remoteMessage.data)
              .intentAction(NotificationClient.FCM_INTENT_ACTION)
              .build()
          val pushResult = notificationClient?.handleCampaignPush(notificationDetails)
          if (CampaignPushResult.NOT_HANDLED != pushResult) {
              */
        /**
         * The push message was due to a Pinpoint campaign.
         * If the app was in the background, a local notification was added
         * in the notification center. If the app was in the foreground, an
         * event was recorded indicating the app was in the foreground,
         * for the demo, you will broadcast the notification to let the main
         * activity display it in a dialog.
         *//**//*
            if (CampaignPushResult.APP_IN_FOREGROUND == pushResult) {
                *//**//* Create a message that will display the raw data of the campaign push in a dialog. *//**//*
                val dataMap = HashMap(remoteMessage.data)
                broadcast(remoteMessage.from, dataMap)
            }
            return
        }*//*
        }*/
    }

    private fun broadcast(from: String?, dataMap: HashMap<String, String>) {
        val intent = Intent(ACTION_PUSH_NOTIFICATION)
        intent.putExtra(INTENT_SNS_NOTIFICATION_FROM, from)
        intent.putExtra(INTENT_SNS_NOTIFICATION_DATA, dataMap)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    companion object {
        val TAG = PushListenerService::class.java.simpleName

        // Intent action used in local broadcast
        const val ACTION_PUSH_NOTIFICATION = "push-notification"

        // Intent keys
        const val INTENT_SNS_NOTIFICATION_FROM = "from"
        const val INTENT_SNS_NOTIFICATION_DATA = "data"

        /**
         * Helper method to extract push message from bundle.
         *
         * @param data bundle
         * @return message string from push notification
         */
        fun getMessage(data: Bundle): String {
            return (data["data"] as HashMap<*, *>?).toString()
        }

        fun patch(context: Context) {

        }
    }
}