package com.example.mysmallworld.model.entity

data class UserSignIn(
    val userName: String,
    val password: String
)

data class UserRegister(
    val userName: String,
    val setPassword: String,
    val confirmPassword: String
)