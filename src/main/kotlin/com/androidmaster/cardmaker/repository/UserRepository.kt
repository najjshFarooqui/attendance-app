package com.androidmaster.cardmaker.repository

import com.androidmaster.cardmaker.model.AppUser
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<AppUser, Long> {
    fun findByUsername(username: String): AppUser?
    fun existsByUsername(username: String): Boolean
    fun existsByEmail(email: String): Boolean
}