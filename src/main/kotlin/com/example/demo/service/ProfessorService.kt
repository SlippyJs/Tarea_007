package com.example.demo.service

import com.example.demo.Mappers.toEntity
import com.example.demo.Mappers.toResponse
import com.example.demo.dto.ProfessorRequest
import com.example.demo.dto.ProfessorResponse
import com.example.demo.exceptions.BlankMesaggeException
import com.example.demo.exceptions.ProfessorNotFoundException
import com.example.demo.repository.ProfessorRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProfessorService(private val professorRepository: ProfessorRepository) {

    fun createProfessor(request: ProfessorRequest): ProfessorResponse {
        if (request.name.isBlank()) {
            throw BlankMesaggeException("El nombre del profesor es requerido")
        }
        val professor = request.toEntity()
        val savedProfessor = professorRepository.save(professor)
        return savedProfessor.toResponse()
    }

    fun getAllProfessors(): List<ProfessorResponse> {
        return professorRepository.findAll().map { it.toResponse() }
    }

    fun getProfessorById(id: Long): ProfessorResponse {
        val professor = professorRepository.findById(id)
            .orElseThrow { ProfessorNotFoundException("No existe profesor con ID: $id") }
        return professor.toResponse()
    }

    @Transactional
    fun updateProfessor(id: Long, request: ProfessorRequest): ProfessorResponse {
        if (request.name.isBlank()) {
            throw BlankMesaggeException("El nombre del profesor es requerido")
        }
        val professor = professorRepository.findById(id)
            .orElseThrow { ProfessorNotFoundException("No existe profesor con ID: $id") }
            
        professor.name = request.name
        professor.email = request.email
        
        return professor.toResponse()
    }

    fun deleteProfessor(id: Long) {
        if (!professorRepository.existsById(id)) {
            throw ProfessorNotFoundException("No existe profesor con ID: $id")
        }
        professorRepository.deleteById(id)
    }
}