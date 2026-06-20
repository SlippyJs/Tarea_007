package com.example.demo.service

import com.example.demo.Mappers.toEntity
import com.example.demo.Mappers.toResponse
import com.example.demo.dto.SubjectRequest
import com.example.demo.dto.SubjectResponse
import com.example.demo.exceptions.BlankMesaggeException
import com.example.demo.exceptions.ProfessorNotFoundException
import com.example.demo.exceptions.SubjectNotFoundException
import com.example.demo.repository.ProfessorRepository
import com.example.demo.repository.SubjectRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SubjectService(
    private val subjectRepository: SubjectRepository,
    private val professorRepository: ProfessorRepository
) {

    fun createSubject(request: SubjectRequest): SubjectResponse {
        if (request.name.isBlank() || request.code.isBlank()) {
            throw BlankMesaggeException("El nombre y código de la materia son requeridos")
        }
        val professor = professorRepository.findById(request.professorId)
            .orElseThrow { ProfessorNotFoundException("No existe profesor con ID: ${request.professorId}") }
        val subject = request.toEntity(professor)
        val savedSubject = subjectRepository.save(subject)
        return savedSubject.toResponse()
    }

    fun getAllSubjects(): List<SubjectResponse> {
        return subjectRepository.findAll().map { it.toResponse() }
    }

    fun getSubjectById(id: Long): SubjectResponse {
        val subject = subjectRepository.findById(id)
            .orElseThrow { SubjectNotFoundException("No existe materia con ID: $id") }
        return subject.toResponse()
    }

    @Transactional
    fun updateSubject(id: Long, request: SubjectRequest): SubjectResponse {
        if (request.name.isBlank() || request.code.isBlank()) {
            throw BlankMesaggeException("El nombre y código de la materia son requeridos")
        }
        val professor = professorRepository.findById(request.professorId)
            .orElseThrow { ProfessorNotFoundException("No existe profesor con ID: ${request.professorId}") }
        val subject = subjectRepository.findById(id)
            .orElseThrow { SubjectNotFoundException("No existe materia con ID: $id") }
        
        subject.name = request.name
        subject.code = request.code
        subject.professor = professor
        
        return subject.toResponse()
    }

    fun deleteSubject(id: Long) {
        if (!subjectRepository.existsById(id)) {
            throw SubjectNotFoundException("No existe materia con ID: $id")
        }
        subjectRepository.deleteById(id)
    }
}