package com.flivo.core.data

object PasswordRules {
    const val MAX_LENGTH: Int = 6

    fun limit(value: String): String = value.take(MAX_LENGTH)

    fun isValid(value: String): Boolean = value.length == MAX_LENGTH
}
