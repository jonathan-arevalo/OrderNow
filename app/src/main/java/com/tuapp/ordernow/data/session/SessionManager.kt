package com.tuapp.ordernow.data.session

import com.tuapp.ordernow.data.local.entity.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SessionManager {
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser

    fun login(user: UserEntity) {
        _currentUser.value = user
    }

    fun updateUser(user: UserEntity) {
        _currentUser.value = user
    }

    fun logout() {
        _currentUser.value = null
    }

    fun requireUserId(): Long = _currentUser.value?.id ?: error("No hay sesión activa")
}