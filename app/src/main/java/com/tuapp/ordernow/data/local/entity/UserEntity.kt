package com.tuapp.ordernow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tuapp.ordernow.util.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val password: String,
    val age: Int,
    val role: UserRole,
    val address: String = "",
    val ecoPoints: Int = 0,
    val notificationsEnabled: Boolean = true,
    val responsibleModeEnabled: Boolean = false,
    val failedLoginAttempts: Int = 0,
    val isLocked: Boolean = false
)