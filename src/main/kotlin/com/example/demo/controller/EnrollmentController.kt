package com.example.demo.controller

import com.example.demo.dto.EnrollmentRequest
import com.example.demo.dto.EnrollmentResponse
import com.example.demo.dto.EnrollmentStatusUpdateRequest
import com.example.demo.service.EnrollmentService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/enrollments")
class EnrollmentController(private val enrollmentService: EnrollmentService) {

    @PostMapping
    fun createEnrollment(@RequestBody request: EnrollmentRequest): ResponseEntity<EnrollmentResponse> {
        val response = enrollmentService.createEnrollment(request)
        return ResponseEntity(response, HttpStatus.CREATED)
    }

    @GetMapping
    fun getAllEnrollments(): ResponseEntity<List<EnrollmentResponse>> {
        val response = enrollmentService.getAllEnrollments()
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{id}")
    fun getEnrollmentById(@PathVariable id: Long): ResponseEntity<EnrollmentResponse> {
        val response = enrollmentService.getEnrollmentById(id)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{id}")
    fun updateEnrollmentStatus(@PathVariable id: Long, @RequestBody request: EnrollmentStatusUpdateRequest): ResponseEntity<EnrollmentResponse> {
        val response = enrollmentService.updateEnrollmentStatus(id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{id}")
    fun deleteEnrollment(@PathVariable id: Long): ResponseEntity<Void> {
        enrollmentService.deleteEnrollment(id)
        return ResponseEntity.noContent().build()
    }
}