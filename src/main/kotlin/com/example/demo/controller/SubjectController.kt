package com.example.demo.controller

import com.example.demo.dto.SubjectRequest
import com.example.demo.dto.SubjectResponse
import com.example.demo.service.SubjectService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/subjects")
class SubjectController(private val subjectService: SubjectService) {

    @PostMapping
    fun createSubject(@RequestBody request: SubjectRequest): ResponseEntity<SubjectResponse> {
        val response = subjectService.createSubject(request)
        return ResponseEntity(response, HttpStatus.CREATED)
    }

    @GetMapping
    fun getAllSubjects(): ResponseEntity<List<SubjectResponse>> {
        val response = subjectService.getAllSubjects()
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{id}")
    fun getSubjectById(@PathVariable id: Long): ResponseEntity<SubjectResponse> {
        val response = subjectService.getSubjectById(id)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{id}")
    fun updateSubject(@PathVariable id: Long, @RequestBody request: SubjectRequest): ResponseEntity<SubjectResponse> {
        val response = subjectService.updateSubject(id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{id}")
    fun deleteSubject(@PathVariable id: Long): ResponseEntity<Void> {
        subjectService.deleteSubject(id)
        return ResponseEntity.noContent().build()
    }
}