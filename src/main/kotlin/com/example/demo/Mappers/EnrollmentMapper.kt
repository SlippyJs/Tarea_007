package com.example.demo.Mappers

import com.example.demo.dto.EnrollmentRequest
import com.example.demo.dto.EnrollmentResponse
import com.example.demo.entity.Enrollment
import com.example.demo.entity.Student
import com.example.demo.entity.Subject

fun EnrollmentRequest.toEntity(student: Student, subject: Subject): Enrollment {
    return Enrollment(
        student = student,
        subject = subject
    )
}

fun Enrollment.toResponse(): EnrollmentResponse {
    return EnrollmentResponse(
        id = this.id ?: throw IllegalStateException("El ID de la matrícula no puede ser nulo al mapear"),
        createdAt = this.createdAt,
        status = this.status,
        student = this.student.toResponse(),
        subject = this.subject.toResponse()
    )
}