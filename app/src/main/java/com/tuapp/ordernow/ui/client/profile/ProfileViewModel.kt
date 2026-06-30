package com.tuapp.ordernow.ui.client.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.local.entity.UserEntity
import com.tuapp.ordernow.data.repository.UserRepository
import com.tuapp.ordernow.data.session.SessionManager
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val currentUser: StateFlow<UserEntity?> = sessionManager.currentUser

    fun toggleResponsibleMode(enabled: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            sessionManager.updateUser(userRepository.toggleResponsibleMode(user, enabled))
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            sessionManager.updateUser(userRepository.toggleNotifications(user, enabled))
        }
    }

    fun updateAddress(address: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            sessionManager.updateUser(userRepository.updateAddress(user, address))
        }
    }

    fun logout() {
        sessionManager.logout()
    }
}