package com.androidmaster.cardmaker.controllers

import com.androidmaster.cardmaker.model.Department
import com.androidmaster.cardmaker.repository.DepartmentRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/public")
class DepartmentController(
    private val departmentRepository: DepartmentRepository
) {

    @PostMapping("/department")
    fun createDepartment(@RequestBody request: CreateDepartmentRequest): ResponseEntity<ApiResponse<Department>> {
        return try {
            val department = Department(
                name = request.name,
                address = request.address
            )
            val savedDepartment = departmentRepository.save(department)

            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Department created successfully",
                    data = savedDepartment
                )
            )
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Failed to create department: ${ex.message}",
                    data = null
                )
            )
        }
    }

    @GetMapping("/departments")
    fun getAllDepartments(): ResponseEntity<ApiResponse<List<Department>>> {
        return try {
            val departments = departmentRepository.findAll()

            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = if (departments.isEmpty()) "No departments found" else "Departments retrieved successfully",
                    data = departments
                )
            )
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Failed to retrieve departments: ${ex.message}",
                    data = null
                )
            )
        }
    }
}

data class CreateDepartmentRequest(
    val name: String,
    val address: String
)

