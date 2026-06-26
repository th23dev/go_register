package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String = "",
    val passwordHash: String = "",
    val role: UserRole = UserRole.OPERATOR, // ADMIN or OPERATOR
    val isActive: Boolean = true
)

enum class UserRole {
    ADMIN, OPERATOR
}
