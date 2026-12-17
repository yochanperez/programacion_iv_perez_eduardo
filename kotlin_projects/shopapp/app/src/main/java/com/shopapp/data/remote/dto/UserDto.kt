package com.shopapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.shopapp.domain.model.User
import com.shopapp.domain.model.UserPayload

data class UserDto(
    val id: Int,
    val username: String,
    val email: String = "",
    @SerializedName("first_name")
    val firstName: String = "",
    @SerializedName("last_name")
    val lastName: String = "",
    @SerializedName("is_staff")
    val isStaff: Boolean = false,
    @SerializedName("is_active")
    val isActive: Boolean = true,
    @SerializedName("date_joined")
    val dateJoined: String = "",
    @SerializedName("num_orders")
    val numOrders: Int = 0,
)

data class UserRequestDto(
    val username: String,
    val email: String,
    @SerializedName("first_name")
    val firstName: String,
    @SerializedName("last_name")
    val lastName: String,
    @SerializedName("is_staff")
    val isStaff: Boolean,
    @SerializedName("is_active")
    val isActive: Boolean,
    val password: String? = null,
)

data class ToggleActiveResponseDto(
    val id: Int,
    @SerializedName("is_active")
    val isActive: Boolean,
)

data class UserStatsDto(
    @SerializedName("total_users")
    val totalUsers: Int = 0,
    @SerializedName("active_users")
    val activeUsers: Int = 0,
    @SerializedName("staff_users")
    val staffUsers: Int = 0,
)

fun UserDto.toDomain(): User = User(
    id = id,
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
    dateJoined = dateJoined,
    numOrders = numOrders,
)

fun UserPayload.toRequest(): UserRequestDto = UserRequestDto(
    username = username,
    email = email,
    firstName = firstName,
    lastName = lastName,
    isStaff = isStaff,
    isActive = isActive,
    password = password,
)
