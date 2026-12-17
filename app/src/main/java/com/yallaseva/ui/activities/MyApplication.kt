package com.yallaseva.ui.activities

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import io.agora.CallBack
import io.agora.chat.ChatClient
import io.agora.chat.ChatMessage
import io.agora.chat.ChatMessage.ChatType
import io.agora.chat.CmdMessageBody


class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }

    fun sendCMDMessage( message : String, toUserName : String?){
        val cmdMsg = ChatMessage.createSendMessage(ChatMessage.Type.CMD)
        cmdMsg.setChatType(ChatType.Chat)
        val cmdBody = CmdMessageBody(message)
        cmdMsg.setTo(toUserName)
        cmdMsg.addBody(cmdBody)
        ChatClient.getInstance().chatManager().sendMessage(cmdMsg)
        cmdMsg.setMessageStatusCallback(object : CallBack{
            override fun onSuccess() {
                Log.d("vvmkfvmfkv","success")
            }
            override fun onError(code: Int, error: String?) {
                Log.d("vvmkfvmfkv",error.toString())
            }
        })
    }

    fun sendTextMessage( message : String?, userName : String?, onSuccess : () -> Unit = {}){
        val txtMessage = ChatMessage.createTextSendMessage(message, userName)
        ChatClient.getInstance().chatManager().sendMessage(txtMessage)
        txtMessage.setMessageStatusCallback(object : CallBack{
            override fun onSuccess() {
                Log.d("vvmkfv86767mfkv","Success")
                onSuccess()
            }
            override fun onError(code: Int, error: String?) {
                Log.d("vvmkfv86767mfkv",error.toString() + " Failure")
            }
        })
    }


}