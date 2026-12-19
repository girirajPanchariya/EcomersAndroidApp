package com.cscorner.ecormersapp.data.model

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
