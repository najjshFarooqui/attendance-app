package com.androidmaster.cardmaker.controllers



import com.androidmaster.cardmaker.dto.WorkLocationDto
import com.androidmaster.cardmaker.model.AppUser
import com.androidmaster.cardmaker.model.Department
import com.androidmaster.cardmaker.model.WorkLocation
import com.androidmaster.cardmaker.repository.DepartmentRepository
import com.androidmaster.cardmaker.repository.UserRepository
import com.androidmaster.cardmaker.repository.WorkLocationRepository
import com.androidmaster.cardmaker.service.CustomUserDetailsService
import com.androidmaster.cardmaker.util.JwtTokenUtil
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val userRepository: UserRepository,
    private val jwtTokenUtil: JwtTokenUtil,
    private val userDetailsService: CustomUserDetailsService,
    private val departmentRepository: DepartmentRepository,
    private val passwordEncoder: PasswordEncoder,
    private val workLocationRepository: WorkLocationRepository,
) {

    @PostMapping("/signup")
    fun registerUser(@RequestBody signUpRequest: SignUpRequest): ResponseEntity<ApiResponse<AuthResponse>> {
        try {
          //  val workLocations = workLocationRepository.findAllById(signUpRequest.workLocationIds)

            val workLocations = workLocationRepository.findAllById(signUpRequest.workLocationIds)
                .takeIf { it.size == signUpRequest.workLocationIds.size }
                ?: throw IllegalArgumentException("Some work locations not found")


            if (userRepository.existsByUsername(signUpRequest.username)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    ApiResponse(
                        success = false,
                        message = "Username is already taken!",
                        data = null
                    )
                )
            }

            if (userRepository.existsByEmail(signUpRequest.email)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    ApiResponse(
                        success = false,
                        message = "Email is already in use!",
                        data = null
                    )
                )
            }

            val department = departmentRepository.findById(signUpRequest.departmentId)
                .orElseThrow { RuntimeException("Invalid department ID!") }





// Step 2: Assign it to user
            val appUser = AppUser(
                name = signUpRequest.name,
                username = signUpRequest.username,
                email = signUpRequest.email,
                password = passwordEncoder.encode(signUpRequest.password),
                departmentId = signUpRequest.departmentId,
                workLocations = workLocations.toMutableSet() // ✅ SAFE assignment
            )

            val savedUser = userRepository.save(appUser)
            val userDetails = userDetailsService.loadUserByUsername(savedUser.username)
            val token = jwtTokenUtil.generateToken(userDetails)

            val authResponse = createAuthResponse(savedUser, department, token)

            return ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "User registered successfully",
                    data = authResponse
                )
            )
        } catch (ex: Exception) {
            ex.printStackTrace()
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Registration failed: ${ex.message}",
                    data = null
                )
            )
        }
    }

    @PostMapping("/login")
    fun authenticateUser(@RequestBody loginRequest: LoginRequest): ResponseEntity<ApiResponse<AuthResponse>> {
        try {
            val authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(
                    loginRequest.username,
                    loginRequest.password
                )
            )

            SecurityContextHolder.getContext().authentication = authentication
            val userDetails = userDetailsService.loadUserByUsername(loginRequest.username)
            val token = jwtTokenUtil.generateToken(userDetails)

            val user = userRepository.findByUsername(loginRequest.username)
                ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    ApiResponse(
                        success = false,
                        message = "User not found",
                        data = null
                    )
                )

            val department = departmentRepository.findById(user.departmentId)
                .orElseThrow { RuntimeException("Department not found!") }

            val authResponse = createAuthResponse(user, department, token)

            return ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Login successful",
                    data = authResponse
                )
            )
        } catch (ex: BadCredentialsException) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiResponse(
                    success = false,
                    message = "Incorrect username or password",
                    data = null
                )
            )
        } catch (ex: Exception) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Authentication failed: ${ex.message}",
                    data = null
                )
            )
        }
    }

    private fun createAuthResponse(appUser: AppUser, department: Department, token: String): AuthResponse {

        val workLocationDtos = appUser.workLocations.map {
            WorkLocationDto(
                id = it.id,
                name = it.name,
                address = it.address,
                latitude = it.latitude,
                longitude = it.longitude
            )
        }



        return AuthResponse(
            userId = appUser.id,
            name = appUser.name,
            username = appUser.username,
            email = appUser.email,
            departmentId = department.id,
            departmentName = department.name,
            departmentAddress = department.address,
            jwtToken = token,
            workLocations = workLocationDtos

        ).apply {
            // Remove password from response for security
            this.password = null
        }
    }
}

// Data classes
data class SignUpRequest(
    val name: String,
    val username: String,
    val email: String,
    val password: String,
    val departmentId: Long,
    val workLocationIds: List<Long> = listOf()
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    val userId: Long? = null,
    val name: String? = null,
    val username: String? = null,
    val email: String? = null,
    var password: String? = null, // Marked as nullable and var to allow removal
    val departmentId: Long? = null,
    val departmentName: String? = null,
    val departmentAddress: String? = null,
    val jwtToken: String? = null,
    val workLocations: List<WorkLocationDto>
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)