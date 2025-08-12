package com.androidmaster.cardmaker.repository

import com.androidmaster.cardmaker.model.Attendance
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate

interface AttendanceRepository : JpaRepository<Attendance, Long> {
    fun findByUserIdAndDate(userId: Long, date: LocalDate): Attendance?
}
