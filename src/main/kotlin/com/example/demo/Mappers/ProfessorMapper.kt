package com.example.demo.Mappers

import com.example.demo.dto.ProfessorRequest
import com.example.demo.dto.ProfessorResponse
import com.example.demo.entity.Professor

fun ProfessorRequest.toEntity(): Professor {
    return Professor(
        name = this.name,
        email = this.email
    )
}

fun Professor.toResponse(): ProfessorResponse {
    return ProfessorResponse(
        id = this.id ?: throw IllegalStateException("El ID del profesor no puede ser nulo al mapear"),
        name = this.name,
        email = this.email
    )
}