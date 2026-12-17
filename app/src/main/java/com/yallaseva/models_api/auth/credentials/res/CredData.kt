package com.yallaseva.models_api.auth.credentials.res

data class CredData(
    val accessKey: String, // is the secretKey
    val bucketName: String,
    val keyId: String,  // is the accessKey
    val region: String
)