package com.example.demo.controller

import com.example.demo.dto.ProfessorRequest
import com.example.demo.dto.ProfessorResponse
import com.example.demo.service.ProfessorService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/professors")
class ProfessorController(private val professorService: ProfessorService) {

    @PostMapping
    fun createProfessor(@RequestBody request: ProfessorRequest): ResponseEntity<ProfessorResponse> {
        val response = professorService.createProfessor(request)
        return ResponseEntity(response, HttpStatus.CREATED)
    }

    @GetMapping
    fun getAllProfessors(): ResponseEntity<List<ProfessorResponse>> {
        val response = professorService.getAllProfessors()
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{id}")
    fun getProfessorById(@PathVariable id: Long): ResponseEntity<ProfessorResponse> {
        val response = professorService.getProfessorById(id)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{id}")
    fun updateProfessor(@PathVariable id: Long, @RequestBody request: ProfessorRequest): ResponseEntity<ProfessorResponse> {
        val response = professorService.updateProfessor(id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{id}")
    fun deleteProfessor(@PathVariable id: Long): ResponseEntity<Void> {
        professorService.deleteProfessor(id)
        return ResponseEntity.noContent().build()
    }
}