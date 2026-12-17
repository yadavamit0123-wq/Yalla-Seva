package com.yallaseva.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.yallaseva.R
import com.yallaseva.models_api.agora.FCMNotificationData
import com.yallaseva.models_api.agora.SimpleNotificationData
import com.yallaseva.models_api.auth.update_device_token.req.UpdateDeviceTokenReq
import com.yallaseva.models_api.send_notification.req.SendNotificationReq
import com.yallaseva.ui.activities.NotificationActivity
import com.yallaseva.ui.activities.agora.ChatActivity
import com.yallaseva.ui.activities.agora.VoiceCallActivity
import com.yallaseva.utils.MyConstants.CALL_NOTIFICATION_TYPE
import com.yallaseva.utils.MyConstants.CALL_NOTIFICATION_TYPE_END
import com.yallaseva.utils.MyConstants.CALL_NOTIFICATION_TYPE_REJECT
import com.yallaseva.utils.MyConstants.CHAT_NOTIFICATION_TYPE
import com.yallaseva.view_models.api_helpers.ChatVoiceApiHelper

class MyFirebaseMessagingService : FirebaseMessagingService() {

//    lateinit var updateDeviceTokenViewModel: UpdateDeviceTokenViewModel
    lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    var token=""
//    var userId=""
    var myDeviceId=""

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        updateDeviceTokenApiCall()
    }

    fun updateDeviceTokenApiCall(){

        sharedPreferencesHelper=SharedPreferencesHelper.getInstance(this)
//        updateDeviceTokenViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(application).create(UpdateDeviceTokenViewModel::class.java)
        token =sharedPreferencesHelper.getString("KeyToken","")
//        userId=sharedPreferencesHelper.getString("KeyUserId","")
        myDeviceId=sharedPreferencesHelper.getString("KeyMyDeviceId","")


        FirebaseMessaging.getInstance().token.addOnCompleteListener {
            if(it.isSuccessful){
                val fcmToken = it.result
                Log.d("TAGMyFirebase123", "fcmToken: $fcmToken")

                val updateDeviceTokenReq= UpdateDeviceTokenReq(""+myDeviceId,""+fcmToken)
                if(token!=""){
                    ChatVoiceApiHelper.updateDeviceTokenApiCall(this,""+token,updateDeviceTokenReq){

                    }
                }
//                updateDeviceTokenViewModel.updateDeviceTokenData(token,updateDeviceTokenReq)
            }
        }




    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d("TAG_ON_MESSAGE_RECEIVED","onMessageReceived User: "+remoteMessage?.data)

    }

    override fun handleIntent(intent: Intent?) {
        super.handleIntent(intent)



//        val jsonObject = JsonObject()


        val callBroadcastReceiverIntent = Intent(this,CallBroadcastReceiver::class.java)

        val myData = intent?.extras?.getString("body") ?: "Unknown Body"
        val title = intent?.extras?.getString("title") ?: "Unknown Body"
        val notificationType = intent?.extras?.getString("notificationType") ?: "Unknown Body"
        val jsonObj=convertStringToJson(myData)

        jsonObj.addProperty("title",title)
        jsonObj.addProperty("notificationType",notificationType)


        Log.d("TAG67438478","handleIntent jsonObj.fromUserName: ${jsonObj?.get("fromUserName")}")
        Log.d("TAG67438478","handleIntent jsonObj.title: ${jsonObj?.get("title")}")
        Log.d("TAG67438478","handleIntent jsonObj.notificationType: ${jsonObj?.get("notificationType")}")

        intent?.extras?.keySet()?.forEach {
            Log.d("TAG789547854789","$it ->  ${intent?.extras?.get(it)}")
        }


        Log.d("TAG67438478","handleIntent data: "+myData)
        Log.d("TAG8754784","fcmNotificationData.fromUserPic0 "+"${jsonObj?.get("fromUserPic")}")
        Log.d("TAG8754784","fcmNotificationData.fromUserPic0 "+"${jsonObj}")

        if(notificationType=="1" || notificationType=="2"  || notificationType=="11"  || notificationType=="12"  || notificationType=="13" ){

            callBroadcastReceiverIntent.putExtra(MyConstants.KEY_FCM_CALL_JSON_INTENT,jsonObj.toString())
            sendBroadcast(callBroadcastReceiverIntent)
        }
        else if(""+title!="Unknown Body"){
            callBroadcastReceiverIntent.putExtra(MyConstants.KEY_FCM_CALL_JSON_INTENT,jsonObj.toString())
            callBroadcastReceiverIntent.putExtra("KeyIsSimple",true)
            sendBroadcast(callBroadcastReceiverIntent)
        }


    }

    fun convertStringToJson(dataString: String): JsonObject {
        val jsonObject = JsonObject()

        // Split the string by commas to separate key-value pairs
        val keyValuePairs = dataString.split(",")

        // Loop through each key-value pair
        for (pair in keyValuePairs) {
            // Split only by the first colon to handle cases like URLs
            val keyValue = pair.split(":", limit = 2)

            // Ensure the key-value pair is valid (i.e., contains 2 parts)
            if (keyValue.size == 2) {
                val key = keyValue[0].trim()
                val value = keyValue[1].trim()

                // Add the key-value pair to the JSON object
                jsonObject.addProperty(key, value)
            }
        }

        return jsonObject
    }

}


class CallBroadcastReceiver : BroadcastReceiver(){
    override fun onReceive( context : Context?, intent : Intent?) {
        context?.let {

            val jsonObject = intent?.extras?.getString(MyConstants.KEY_FCM_CALL_JSON_INTENT)

            val fcmNotificationData = Gson().fromJson(jsonObject.toString(), FCMNotificationData::class.java)
            Log.d("TAG8754784","fcmNotificationData.fromUserPic3 "+fcmNotificationData.fromUserPic)
            Log.d("TAG8754784","fcmNotificationData.fromUserPic3 "+fcmNotificationData)



            if(fcmNotificationData.notificationType==""+CALL_NOTIFICATION_TYPE){
                createCallNotificationChannel(context,fcmNotificationData, jsonObject)
            }
            if(fcmNotificationData.notificationType==""+ CALL_NOTIFICATION_TYPE_END){
               
                Log.d("TAG89897584", "onReject fcmNotificationData: $fcmNotificationData")
                Log.d("TAG9349390HAHA","End call by caller notification")
                val notificationManager =
                    context?.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(MyConstants.CALL_NOTIFICATION_ID)

            }


            if(fcmNotificationData.notificationType==""+ CALL_NOTIFICATION_TYPE_REJECT){
                
                Log.d("TAGMyFirebase123", "onReject fcmNotificationData: $fcmNotificationData")
                Log.d("TAGMyFirebase123","reject call notification")

                LocalBroadcastManager.getInstance(context).sendBroadcast(Intent(MyConstants.VoiceCallRejectByReceiver))
            }

            if(fcmNotificationData.notificationType==""+CHAT_NOTIFICATION_TYPE){
                createTextNotificationChannel(context,fcmNotificationData, jsonObject)
                Log.d("TAG8754784","fcmNotificationData.fromUserPic2 "+fcmNotificationData.fromUserPic)
                Log.d("TAG8754784","fcmNotificationData.fromUserPic2 "+fcmNotificationData)

            }

            if(intent?.getBooleanExtra("KeyIsSimple",false) == true){

                Log.d("TAGMyFirebase123", "goAndCreate jsonObjectA: $jsonObject")
                createSimpleNotificationChannel(context,fcmNotificationData, jsonObject)
            }
        } ?: return  // Exit if context is null

    }

    private fun createSimpleNotificationChannel(
        context: Context?,
        fcmNotificationData: FCMNotificationData,
        jsonObject: String?
    ){
        val notificationManager = context?.getSystemService(FirebaseMessagingService.NOTIFICATION_SERVICE) as NotificationManager

        val simpleNotificationData = Gson().fromJson(jsonObject.toString(), SimpleNotificationData::class.java)
        Log.d("TAG2442", "on Receive: 2runs..")
        Log.d("TAG2442", "on Receive: 2runs..${simpleNotificationData.notificationType}")
        Log.d("TAG2442", "on Receive: 2runs..${simpleNotificationData.title}")
        Log.d("TAG2442", "on Receive: 2runs..${simpleNotificationData.body}")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(context.getString(R.string.default_notification_channel_id_simple),context?.getString(
                R.string.default_notification_channel_id_simple),NotificationManager.IMPORTANCE_HIGH)

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setLegacyStreamType(AudioManager.STREAM_RING)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).build()

//            notificationChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),audioAttributes)
            notificationManager.createNotificationChannel(notificationChannel)
        }



        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        }




        val intent = Intent(context,NotificationActivity::class.java)


        val fullScreenPendingIntent = PendingIntent.getActivity(context, 0, intent, flags)


        val acceptCallingScreenPendingIntent = PendingIntent.getActivity(context, 1, intent, flags)


        val builder: NotificationCompat.Builder = NotificationCompat.Builder(context, context.getString(R.string.default_notification_channel_id_simple))
            .setContentTitle(simpleNotificationData.title)
            .setContentText(simpleNotificationData.body)
            .setSmallIcon(R.drawable.ys_user_logo_blue)
            .setContentIntent(acceptCallingScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, false)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVibrate(longArrayOf(1000,1000,1000,1000,1000))
            .setAutoCancel(true)
//        notificationManager.notify(MyConstants.CHAT_NOTIFICATION_ID,builder.build())
        notificationManager.notify(MyConstants.SIMPLE_NOTIFICATION_ID, builder.build())
    }

    private fun createTextNotificationChannel(
        context: Context?,
        fcmNotificationData: FCMNotificationData,
        jsonObject: String?
    ){
        val notificationManager = context?.getSystemService(FirebaseMessagingService.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(context.getString(R.string.default_notification_channel_id_chat),context?.getString(
                R.string.default_notification_channel_id_chat),NotificationManager.IMPORTANCE_HIGH)

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setLegacyStreamType(AudioManager.STREAM_RING)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).build()

//            notificationChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),audioAttributes)
            notificationManager.createNotificationChannel(notificationChannel)
        }


        val incomingCaller = Person.Builder()
            .setName(fcmNotificationData.fromUserName)
            .setImportant(true)
            .build()
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        }

        Log.d("TAG8754784","fcmNotificationData.fromUserPic1 "+fcmNotificationData.fromUserPic)
        Log.d("TAG8754784","fcmNotificationData.fromUserPic1 "+fcmNotificationData)

        val senderDetail=ArrayList<String>()
        senderDetail.add(fcmNotificationData.fromUserPic)
        senderDetail.add(fcmNotificationData.fromUserName)
        senderDetail.add(fcmNotificationData.fromUserGender)
        senderDetail.add("Hey! I'm available")
        senderDetail.add(fcmNotificationData.fromUserId)
        senderDetail.add(fcmNotificationData.toUserId)

        val intent = Intent(context, ChatActivity::class.java)
        intent.putExtra(MyConstants.KEY_FCM_CALL_JSON_INTENT,jsonObject)
        intent.putExtra("KeyPersonDetail",senderDetail)

        //   intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

        val fullScreenPendingIntent = PendingIntent.getActivity(context, 0, intent, flags)


        val acceptCallingScreenPendingIntent = PendingIntent.getActivity(context, 1, intent, flags)
        val rejectCallingScreenPendingIntent = PendingIntent.getActivity(context, 2, intent, flags)


        val builder: NotificationCompat.Builder = NotificationCompat.Builder(context, context.getString(R.string.default_notification_channel_id_chat))
            .setContentTitle(""+fcmNotificationData.title)
            .setContentText("Received a message from ${fcmNotificationData.fromUserName}")
            .setSmallIcon(R.drawable.ys_user_logo_blue)
            .setContentIntent(acceptCallingScreenPendingIntent)
            //  .addAction(NotificationCompat.Action.Builder(R.drawable.baseline_call_end_24,"Reject",rejectCallingScreenPendingIntent).build())
            //  .addAction(NotificationCompat.Action.Builder(androidx.core.R.drawable.ic_call_answer,"Accept",acceptCallingScreenPendingIntent).build())
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVibrate(longArrayOf(1000,1000,1000,1000,1000))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
//          .setStyle(NotificationCompat.CallStyle.forIncomingCall(incomingCaller, rejectCallingScreenPendingIntent, acceptCallingScreenPendingIntent))
            .addPerson(incomingCaller)
        //  builder.addAction(NotificationCompat.Action.Builder(R.drawable.baseline_call_end_24,"Reject",))

//        notificationManager.notify(MyConstants.CHAT_NOTIFICATION_ID,builder.build())
        notificationManager.notify(MyConstants.CHAT_NOTIFICATION_ID, builder.build())
    }




    private fun createCallNotificationChannel(
        context: Context?,
        fcmNotificationData: FCMNotificationData,
        jsonObject: String?
    ){
        val notificationManager = context?.getSystemService(FirebaseMessagingService.NOTIFICATION_SERVICE) as NotificationManager

//        playRingtone(context,true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(
                context.getString(R.string.default_notification_channel_id_call),
                context?.getString(R.string.default_notification_channel_id_call),
                NotificationManager.IMPORTANCE_HIGH)

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setLegacyStreamType(AudioManager.STREAM_RING)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).build()

            notificationChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),audioAttributes)
            notificationManager.createNotificationChannel(notificationChannel)
        }


        val incomingCaller = Person.Builder()
            .setName(fcmNotificationData.fromUserName)
            .setImportant(true)
            .build()
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        }



        val senderDetail=ArrayList<String>()
        senderDetail.add(fcmNotificationData.fromUserPic)
        senderDetail.add(fcmNotificationData.fromUserName)
        senderDetail.add(fcmNotificationData.fromUserGender)
        senderDetail.add("Hey! I'm available")
        senderDetail.add(fcmNotificationData.fromUserId)
        senderDetail.add(fcmNotificationData.toUserId)

        val intent = Intent(context, VoiceCallActivity::class.java)
        intent.putExtra(MyConstants.KEY_FCM_CALL_JSON_INTENT,jsonObject)
        intent.putExtra("KeyPersonDetail",senderDetail)
        intent.putExtra("KeyChannelId",""+fcmNotificationData.channelName)
        intent.putExtra("KeyIsComingCall",true)

        val fullScreenPendingIntent = PendingIntent.getActivity(context, 0, intent, flags)

//
//        val acceptCallingScreenPendingIntent = PendingIntent.getActivity(context, 1, intent, flags)
//        val rejectCallingScreenPendingIntent = PendingIntent.getActivity(context, 2, intent, flags)


        val acceptIntent = Intent(context, YourAcceptReceiver::class.java)
        acceptIntent.putExtra(MyConstants.KEY_FCM_CALL_JSON_INTENT,jsonObject)
        acceptIntent.putExtra("KeyPersonDetail",senderDetail)
        acceptIntent.putExtra("KeyChannelId",""+fcmNotificationData.channelName)
        acceptIntent.putExtra("KeyIsComingCall",true)
        val acceptPendingIntent = PendingIntent.getBroadcast(context, 1, acceptIntent, flags)

        val rejectIntent = Intent(context, YourRejectReceiver::class.java)
        rejectIntent.putExtra(MyConstants.KEY_FCM_CALL_JSON_INTENT,jsonObject)
        rejectIntent.putExtra("KeyPersonDetail",senderDetail)
        rejectIntent.putExtra("KeyChannelId",""+fcmNotificationData.channelName)
//        rejectIntent.putExtra("KeyIsComingCall",true)
        val rejectPendingIntent = PendingIntent.getBroadcast(context, 2, rejectIntent, flags)


        val builder: NotificationCompat.Builder = NotificationCompat.Builder(context, context.getString(R.string.default_notification_channel_id_call))
            .setContentTitle(""+fcmNotificationData.title)
            .setContentText("Voice-call from ${fcmNotificationData.fromUserName}")
            .setSmallIcon(R.drawable.ys_user_logo_blue)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(R.drawable.ic_call, "Answer", acceptPendingIntent)
            .addAction(R.drawable.ic_call_end, "Reject", rejectPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, false)
            .setTimeoutAfter(30000L)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVibrate(longArrayOf(0,1000,1000,1000,1000))
            .setAutoCancel(false)
            .setOngoing(true)
//          .setStyle(NotificationCompat.CallStyle.forIncomingCall(incomingCaller, rejectCallingScreenPendingIntent, acceptCallingScreenPendingIntent))
            .addPerson(incomingCaller)

        //  builder.addAction(NotificationCompat.Action.Builder(R.drawable.baseline_call_end_24,"Reject",))


//        notificationManager.notify(MyConstants.CALL_NOTIFICATION_ID,builder.build())
        notificationManager.notify(MyConstants.CALL_NOTIFICATION_ID, builder.build())
    }



    /*companion object{
        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        var ringtone: Ringtone? = null

        fun stopRingtone(context: Context) {
            ringtone?.stop()
            Log.d("CallBroadcastReceiver", "Ringtone stopped")
        }

        *//*fun playRingtone(context: Context, flag: Boolean) {
            Log.d("CallBroadcastReceiver", "playRingtone: $flag")
            if (flag) {
                if (ringtone == null || !ringtone!!.isPlaying) {
                    ringtone = RingtoneManager.getRingtone(context, ringtoneUri)
//                    ringtone?.play()
                }
            } else {
                ringtone?.stop()
            }
        }*//*

    }*/



}
class YourAcceptReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        context?.let {

            val notificationManager =
                context?.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(MyConstants.CALL_NOTIFICATION_ID)

            val answerIntent = Intent(context, VoiceCallActivity::class.java).apply {
                putExtra("action", "answer")
                putExtra(MyConstants.KEY_FCM_CALL_JSON_INTENT, intent?.getStringExtra(MyConstants.KEY_FCM_CALL_JSON_INTENT))
                putExtra("KeyPersonDetail", intent?.getStringArrayListExtra("KeyPersonDetail"))
                putExtra("KeyChannelId", intent?.getStringExtra("KeyChannelId"))
                putExtra("KeyIsComingCall", intent?.getBooleanExtra("KeyIsComingCall", true))
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            context.startActivity(answerIntent)
        } ?: return
    }
}

class YourRejectReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        context?.let {
//            CallBroadcastReceiver.stopRingtone(context!!)
            Log.d("YourRejectReceiver", "2Ringtone stopped")
            // Dismiss the call notification
            val notificationManager =
                context?.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(MyConstants.CALL_NOTIFICATION_ID)

            val arrPersonDetail =intent?.getStringArrayListExtra("KeyPersonDetail")
            val sharedPreferencesHelper= SharedPreferencesHelper.getInstance(context)
            val token =sharedPreferencesHelper.getString("KeyToken","")

            val channelName=intent?.getStringExtra("KeyChannelId")

//            arrPersonDetail?.get(2)
            //exchanged 4 & 5
            val msg="channelName:$channelName,fromUserId:${arrPersonDetail?.get(5)},toUserId:${arrPersonDetail?.get(4)},notificationType:$CALL_NOTIFICATION_TYPE_REJECT,fromUserGender:${arrPersonDetail?.get(2)},fromUserName:${arrPersonDetail?.get(1)},fromUserPic:${arrPersonDetail?.get(0)},content:Started"
            sendNotificationApiCall(context,""+token,""+arrPersonDetail?.get(4),
                "Voice-Call from ${arrPersonDetail?.get(1)}",
                ""+msg,CALL_NOTIFICATION_TYPE_REJECT)


        } ?: return  // Exit if context is null
    }

    private fun sendNotificationApiCall(context: Context,token: String,toUserId:String,title:String,msg:String,notificationType:Int=CALL_NOTIFICATION_TYPE_REJECT) {

        val sendNotificationReq= SendNotificationReq(
            toUserId,""+msg,""+title,
            notificationType)

        ChatVoiceApiHelper.sendNotificationApiCall(context,token,sendNotificationReq){ sendNotificationRes->
            if(sendNotificationRes!=null){

                sendNotificationRes.data.apply {
                    Log.d("MyTAG", ""+sendNotificationRes?.message)
                    Log.d("MyTAG", ""+sendNotificationRes?.data)

                }
            }
            else{

            }

        }
    }




}