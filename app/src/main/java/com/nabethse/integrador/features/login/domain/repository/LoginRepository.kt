package com.nabethse.integrador.features.login.domain.repository

import com.nabethse.integrador.features.login.domain.model.User

interface LoginRepository {
    suspend fun login(username: String, password: String): Result<User>
}
