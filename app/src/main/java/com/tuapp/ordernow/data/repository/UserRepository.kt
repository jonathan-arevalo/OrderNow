package com.tuapp.ordernow.data.repository

import com.tuapp.ordernow.data.local.dao.UserDao
import com.tuapp.ordernow.data.local.entity.UserEntity
import com.tuapp.ordernow.util.Constants
import com.tuapp.ordernow.util.UserRole
import com.tuapp.ordernow.util.Validators

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class UserRepository(private val userDao: UserDao) {

    suspend fun register(name: String, email: String, password: String, age: Int, role: UserRole): AuthResult {
        if (!Validators.isValidEmail(email)) return AuthResult.Error("Correo inválido")
        if (!Validators.isStrongPassword(password)) return AuthResult.Error("La contraseña debe tener al menos 6 caracteres, con letras y números")
        if (!Validators.isAdult(age)) return AuthResult.Error("Debes ser mayor de 18 años para registrarte")
        if (userDao.countByEmail(email) > 0) return AuthResult.Error("Ya existe una cuenta con ese correo")

        val newUser = UserEntity(name = name, email = email, password = password, age = age, role = role)
        val id = userDao.insert(newUser)
        return AuthResult.Success(newUser.copy(id = id))
    }

    suspend fun login(email: String, password: String): AuthResult {
        val user = userDao.findByEmail(email) ?: return AuthResult.Error("No existe una cuenta con ese correo")

        if (user.isLocked) return AuthResult.Error("Cuenta bloqueada tras varios intentos fallidos. Contacta soporte.")

        if (user.password != password) {
            val attempts = user.failedLoginAttempts + 1
            val locked = attempts >= Constants.MAX_LOGIN_ATTEMPTS
            userDao.update(user.copy(failedLoginAttempts = attempts, isLocked = locked))
            return if (locked) {
                AuthResult.Error("Cuenta bloqueada tras 3 intentos fallidos")
            } else {
                AuthResult.Error("Contraseña incorrecta. Intento $attempts de ${Constants.MAX_LOGIN_ATTEMPTS}")
            }
        }

        val unlockedUser = user.copy(failedLoginAttempts = 0)
        userDao.update(unlockedUser)
        return AuthResult.Success(unlockedUser)
    }

    suspend fun toggleResponsibleMode(user: UserEntity, enabled: Boolean): UserEntity {
        val updated = user.copy(responsibleModeEnabled = enabled)
        userDao.update(updated)
        return updated
    }

    suspend fun toggleNotifications(user: UserEntity, enabled: Boolean): UserEntity {
        val updated = user.copy(notificationsEnabled = enabled)
        userDao.update(updated)
        return updated
    }

    suspend fun addEcoPoints(user: UserEntity, points: Int): UserEntity {
        val updated = user.copy(ecoPoints = user.ecoPoints + points)
        userDao.update(updated)
        return updated
    }

    suspend fun updateAddress(user: UserEntity, address: String): UserEntity {
        val updated = user.copy(address = address)
        userDao.update(updated)
        return updated
    }
}