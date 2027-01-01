package com.yehorsk.medical_platform_mobile.core.data.network

object UrlConstants {
    const val BASE_URL_HTTP = "$SERVER_URL/api"
    val BASE_URL_WS = "${SERVER_URL.replaceFirst("http", "ws")}/ws/chat"
}