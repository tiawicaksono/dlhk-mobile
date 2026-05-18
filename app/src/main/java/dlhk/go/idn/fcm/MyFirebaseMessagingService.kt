package dlhk.go.idn.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.JsonObject
import dlhk.go.idn.R
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.models.Device
import dlhk.go.idn.models.Notification
import dlhk.go.idn.models.NotificationData
import dlhk.go.idn.models.NotificationMessage
import dlhk.go.idn.ui.app.MainActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(p0: String) {
        super.onNewToken(p0)
        updateFCMToken(p0)
    }
    private fun updateFCMToken(token: String) {
        val postRepository = Repository.create()
        postRepository.updateFCMToken(
            Device.getDeviceId(applicationContext),
            token)
            .enqueue(object : Callback<JsonObject> {
                override fun onFailure(call: Call<JsonObject>, t: Throwable) {  }
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                }
            })
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        if (remoteMessage.notification != null) {
            showNotification(remoteMessage.notification?.title, remoteMessage.notification?.body)
        }
    }

    private fun showNotification(title: String?, body: String?) {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT)
        val channelId = "dlhk"
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notificationBuilder = NotificationCompat.Builder(this)
            .setSmallIcon(R.drawable.icon_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setContentIntent(pendingIntent)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val channel = NotificationChannel(channelId,"Channel DLHK Care", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }
        notificationManager.notify(0, notificationBuilder.build())
    }

    companion object {
        private const val TAG = "MyFirebaseMsgService"

        fun sendNotification() {
            println("SEEEEEEEND")
            val to = "fFHNEjQSQki9zD4eZYqYXo:APA91bE4r1iUVxUAlz-2GkmHX-wWbNMCyOAwh97lqJmelMkgrm0mlZsDnsu6pxORI4g-oMhlqo3vukxl07YgVvH2o-2ME8T5IAUjtq5Ki5qRU3W3KCpnxkP-Dw6_ATIDxAIdKUu1pQSo"
            val collapseKey = ""
            val notification = Notification("title", "body")
            val data = NotificationData(" Title Hello2", "Data title2", "key1")
            val notificationTask = NotificationMessage(to, collapseKey, notification, data)

            val postRepository = Repository.global("https://fcm.googleapis.com/")
            postRepository.sendMessage(
                ApplicationConfig.FCM_SERVER_KEY,
                notificationTask)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {  }
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    }
                })
        }
    }
}