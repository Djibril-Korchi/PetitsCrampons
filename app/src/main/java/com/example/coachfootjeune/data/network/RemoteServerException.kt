package com.example.coachfootjeune.data.network

class RemoteServerException(val code: Int) : Exception("HTTP $code") {
    val isServerError: Boolean get() = code in 500..599
}
