package com.example.my_uth_todo.data

/**
 * Mô hình OOP đại diện cho thông tin tài khoản người dùng
 */
data class UserData(
    val name: String = "Minh Anh",
    val email: String = "minhanh@example.com",
    val avatarText: String = "MA",
    val isGoogleLinked: Boolean = true,
    val completedCount: Int = 2,
    val pendingCount: Int = 4,
    val completionPercentage: String = "33%"
) {
    fun getGreeting(): String {
        val displayName = if (name.isBlank() || name == "null") "Bạn" else name
        return "Chào $displayName!"
    }
    fun getFullEmail(): String = email
}
