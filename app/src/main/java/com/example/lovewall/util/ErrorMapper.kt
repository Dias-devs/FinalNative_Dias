package com.example.lovewall.util

import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.ConnectException

fun Throwable.userMessage(): String = when (this) {
    is UnknownHostException, is ConnectException -> "No internet connection."
    is SocketTimeoutException -> "Network timeout. Please try again."
    else -> message?.takeIf { it.isNotBlank() } ?: "Something went wrong. Please try again."
}