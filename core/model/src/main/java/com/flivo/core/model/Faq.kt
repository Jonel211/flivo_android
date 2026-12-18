package com.flivo.core.model

import java.util.UUID

data class Faq(
    val id: String = UUID.randomUUID().toString(),
    val question: String,
    val answer: String
)
