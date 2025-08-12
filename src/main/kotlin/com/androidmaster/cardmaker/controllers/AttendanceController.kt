package com.androidmaster.cardmaker.controllers

import com.androidmaster.cardmaker.model.Attendance
import com.androidmaster.cardmaker.repository.AttendanceRepository
import com.androidmaster.cardmaker.repository.UserRepository
import com.androidmaster.cardmaker.util.MultipartInputStreamFileResource
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestTemplate
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.time.LocalDate
import java.time.LocalTime

@RestController
@RequestMapping("/api/attendance")
class AttendanceController(
    private val attendanceRepository: AttendanceRepository,
    private val userRepository: UserRepository
) {

    @GetMapping("/today")
    fun getTodayAttendance(): ResponseEntity<ApiResponse<Attendance>> {
        return try {
            val userId = getCurrentUserId()
            val today = LocalDate.now()
            val attendance = attendanceRepository.findByUserIdAndDate(userId, today)

            if (attendance == null) {
                ResponseEntity.ok(
                    ApiResponse(
                        success = true,
                        message = "No attendance record found for today",
                        data = null
                    )
                )
            } else {
                ResponseEntity.ok(
                    ApiResponse(
                        success = true,
                        message = "Today's attendance retrieved successfully",
                        data = attendance
                    )
                )
            }
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Failed to fetch attendance: ${ex.message}",
                    data = null
                )
            )
        }
    }

  /*  @PostMapping("/check-in")
    fun checkIn(): ResponseEntity<ApiResponse<Attendance>> {
        return try {
            val userId = getCurrentUserId()
            val today = LocalDate.now()

            val attendance = attendanceRepository.findByUserIdAndDate(userId, today)
                ?: Attendance(userId = userId, date = today)

            if (attendance.checkInTime != null) {
                ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    ApiResponse(
                        success = false,
                        message = "Already checked in today",
                        data = attendance
                    )
                )
            } else {
                attendance.checkInTime = LocalTime.now()
                val savedAttendance = attendanceRepository.save(attendance)

                ResponseEntity.ok(
                    ApiResponse(
                        success = true,
                        message = "Check-in successful at ${savedAttendance.checkInTime}",
                        data = savedAttendance
                    )
                )
            }
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Check-in failed: ${ex.message}",
                    data = null
                )
            )
        }
    }*/



    @PostMapping("/check-in")
    fun checkIn(
        @RequestParam("img1") img1: MultipartFile,
        @RequestParam("img2") img2: MultipartFile
    ): ResponseEntity<ApiResponse<Attendance>> {
        return try {
            val userId = getCurrentUserId()
            val today = LocalDate.now()

            val attendance = attendanceRepository.findByUserIdAndDate(userId, today)
                ?: Attendance(userId = userId, date = today)

            if (attendance.checkInTime != null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    ApiResponse(
                        success = false,
                        message = "Already checked in today",
                        data = attendance
                    )
                )
            }

            // Step 1: Verify faces using Python API
            val verified = verifyFaceWithPython(img1.bytes, img2.bytes)

            if (!verified) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse(
                        success = false,
                        message = "Face verification failed. Attendance not marked.",
                        data = null
                    )
                )
            }

            // Step 2: Mark attendance
            attendance.checkInTime = LocalTime.now()
            val savedAttendance = attendanceRepository.save(attendance)

            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Check-in successful at ${savedAttendance.checkInTime}",
                    data = savedAttendance
                )
            )
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Check-in failed: ${ex.message}",
                    data = null
                )
            )
        }
    }





    /*@PostMapping("/check-out")
    fun checkOut(): ResponseEntity<ApiResponse<Attendance>> {
        return try {
            val userId = getCurrentUserId()
            val today = LocalDate.now()

            val attendance = attendanceRepository.findByUserIdAndDate(userId, today)
                ?: return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    ApiResponse(
                        success = false,
                        message = "Please check-in first",
                        data = null
                    )
                )

            if (attendance.checkOutTime != null) {
                ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    ApiResponse(
                        success = false,
                        message = "Already checked out today",
                        data = attendance
                    )
                )
            } else {
                attendance.checkOutTime = LocalTime.now()
                val savedAttendance = attendanceRepository.save(attendance)

                ResponseEntity.ok(
                    ApiResponse(
                        success = true,
                        message = "Check-out successful at ${savedAttendance.checkOutTime}",
                        data = savedAttendance
                    )
                )
            }
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Check-out failed: ${ex.message}",
                    data = null
                )
            )
        }
    }*/



    @PostMapping("/check-out")
    fun checkOut(
        @RequestParam("img1") img1: MultipartFile,
        @RequestParam("img2") img2: MultipartFile
    ): ResponseEntity<ApiResponse<Attendance>> {
        return try {
            val userId = getCurrentUserId()
            val today = LocalDate.now()

            val attendance = attendanceRepository.findByUserIdAndDate(userId, today)
                ?: return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    ApiResponse(
                        success = false,
                        message = "Please check-in first",
                        data = null
                    )
                )

            if (attendance.checkOutTime != null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    ApiResponse(
                        success = false,
                        message = "Already checked out today",
                        data = attendance
                    )
                )
            }

            // Step 1: Verify faces using Python API
            val verified = verifyFaceWithPython(img1.bytes, img2.bytes)

            if (!verified) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse(
                        success = false,
                        message = "Face verification failed. Attendance not marked.",
                        data = null
                    )
                )
            }


            // --- Step 4: Mark checkout if face match ---
            attendance.checkOutTime = LocalTime.now()
            val savedAttendance = attendanceRepository.save(attendance)

            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Check-out successful at ${savedAttendance.checkOutTime}",
                    data = savedAttendance
                )
            )

        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Check-out failed: ${ex.message}",
                    data = null
                )
            )
        }
    }





    private fun getCurrentUserId(): Long {
        val principal = SecurityContextHolder.getContext().authentication.principal
        val username = (principal as org.springframework.security.core.userdetails.User).username
        val user = userRepository.findByUsername(username)
            ?: throw RuntimeException("User not found: $username")
        return user.id
    }




    fun verifyFaceWithPython(img1: ByteArray, img2: ByteArray): Boolean {
        val pythonUrl = "http://127.0.0.1:5000/verify"

        val body = LinkedMultiValueMap<String, Any>()
        body.add("img1", MultipartInputStreamFileResource(img1.inputStream(), "img1.jpg"))
        body.add("img2", MultipartInputStreamFileResource(img2.inputStream(), "img2.jpg"))

        val headers = HttpHeaders()
        headers.contentType = MediaType.MULTIPART_FORM_DATA

        val requestEntity = HttpEntity(body, headers)
        val restTemplate = RestTemplate()

        val response = restTemplate.exchange(pythonUrl, HttpMethod.POST, requestEntity, Map::class.java)

        return response.body?.get("verified") as? Boolean ?: false
    }

}

