package com.yallaseva.models_api.agora.add_to_chat.req

data class AddToChatReq(
    val channelId: String,
    val userId: String //toUserId
)