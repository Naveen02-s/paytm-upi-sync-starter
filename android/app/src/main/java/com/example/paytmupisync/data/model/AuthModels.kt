package com.example.paytmupisync.data.model

data class SignupRequest(
    val name: String,
    val email: String,
    val password: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
)

data class AuthResponse(
    val token: String,
    val user: UserDto,
)

data class UserResponse(
    val user: UserDto,
)
