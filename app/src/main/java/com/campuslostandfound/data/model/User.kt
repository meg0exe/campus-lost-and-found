package com.campuslostandfound.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val email: String,
    val name: String? = null,
    val role: String? = "Student",
    val rollno: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)
