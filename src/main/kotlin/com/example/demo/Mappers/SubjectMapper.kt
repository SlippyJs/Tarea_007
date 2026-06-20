package com.example.demo.Mappers

import com.example.demo.dto.SubjectRequest
import com.example.demo.dto.SubjectResponse
import com.example.demo.entity.Professor
import com.example.demo.entity.Subject

fun SubjectRequest.toEntity(professor: Professor): Subject {
    return Subject(
        name = this.name,
        code = this.code,
        professor = professor
    )
}

fun Subject.toResponse(): SubjectResponse {
    return SubjectResponse(
        id = this.id ?: throw IllegalStateException("El ID de la materia no puede ser nulo al mapear"),
        name = this.name,
        code = this.code,
        professor = this.professor.toResponse()
    )
}