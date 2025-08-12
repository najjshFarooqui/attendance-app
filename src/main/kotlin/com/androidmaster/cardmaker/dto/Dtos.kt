package com.androidmaster.cardmaker.dto

import java.time.Instant
import java.time.LocalDate

// Auth DTOs
data class SignUpRequest(
    val email: String,
    val password: String,
    val fullName: String,
    val phoneNumber: String,
    val departmentIds: List<Long>
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

// User DTO
data class UserDto(
    val id: Long,
    val email: String,
    val fullName: String,
    val phoneNumber: String,
    val departments: List<DepartmentDto>
)

// Department DTO
data class DepartmentDto(
    val id: Long,
    val name: String,
    val description: String?
)

// Attendance DTOs
data class CheckInRequest(
    val workLocationId: Long,
    val coordinates: String // "latitude,longitude"
)

data class CheckOutRequest(
    val coordinates: String // "latitude,longitude"
)

data class AttendanceDto(
    val id: Long,
    val checkInTime: Instant,
    val checkOutTime: Instant?,
    val workLocation: WorkLocationDto,
    val date: LocalDate
)

data class AttendanceStatusDto(
    val hasCheckedIn: Boolean,
    val hasCheckedOut: Boolean,
    val todayAttendance: AttendanceDto?
)

// Settings DTOs
data class UserSettingsDto(
    val attendanceRadius: Int,
    val allowShortBreaks: Boolean,
    val shortBreakDuration: Int?,
    val updatedAt: Instant
)

data class UpdateSettingsRequest(
    val attendanceRadius: Int?,
    val allowShortBreaks: Boolean?,
    val shortBreakDuration: Int?
)

// Work Location DTO
data class WorkLocationDto(
    val id: Long,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)



