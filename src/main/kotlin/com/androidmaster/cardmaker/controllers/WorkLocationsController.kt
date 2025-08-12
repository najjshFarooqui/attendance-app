package com.androidmaster.cardmaker.controllers



import com.androidmaster.cardmaker.model.WorkLocation
import com.androidmaster.cardmaker.repository.WorkLocationRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/public/work-locations")
class WorkLocationController(
    private val workLocationRepository: WorkLocationRepository
) {

    @PostMapping
    fun createWorkLocation(@RequestBody request: CreateWorkLocationRequest): ResponseEntity<ApiResponse<WorkLocation>> {
        return try {
            val workLocation = WorkLocation(
                name = request.name,
                address = request.address,
                latitude = request.latitude,
                longitude =  request.longitude
            )
            val savedWorkLocation = workLocationRepository.save(workLocation)

            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Work location created successfully",
                    data = savedWorkLocation
                )
            )
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Failed to create work location: ${ex.message}",
                    data = null
                )
            )
        }
    }

    @GetMapping
    fun getAllWorkLocations(): ResponseEntity<ApiResponse<List<WorkLocation>>> {
        return try {
            val workLocations = workLocationRepository.findAll()

            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = if (workLocations.isEmpty()) "No work locations found"
                    else "Work locations retrieved successfully",
                    data = workLocations
                )
            )
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse(
                    success = false,
                    message = "Failed to retrieve work locations: ${ex.message}",
                    data = null
                )
            )
        }
    }




    data class UserDto(val id: Long, val name: String, val username: String, val email: String)
}

data class CreateWorkLocationRequest(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude : Double)



