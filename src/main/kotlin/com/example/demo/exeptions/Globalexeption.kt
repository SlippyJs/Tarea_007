package com.example.demo.exceptions

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice


@RestControllerAdvice
class Globalexeption {

    @ExceptionHandler(BlankMesaggeException::class)
    fun handleBlankNameException(e: BlankMesaggeException): ResponseEntity<ExceptionMessage> {
        val response = ExceptionMessage(
            message = e.message ?: "Campo requerido faltante",
            source = "Validación de campos"
        )
        return ResponseEntity.badRequest().body(response)
    }

    @ExceptionHandler(StudentNotFoundException::class)
    fun handleStudentNotFound(e: StudentNotFoundException): ResponseEntity<ExceptionMessage> {
        val response = ExceptionMessage(
            message = e.message ?: "Registro de estudiante no encontrado",
            source = "Base de datos - Estudiantes"
        )
        return ResponseEntity.status(404).body(response)
    }

    @ExceptionHandler(ProfessorNotFoundException::class)
    fun handleProfessorNotFound(e: ProfessorNotFoundException): ResponseEntity<ExceptionMessage> {
        val response = ExceptionMessage(
            message = e.message ?: "Registro de profesor no encontrado",
            source = "Base de datos - Profesores"
        )
        return ResponseEntity.status(404).body(response)
    }

    @ExceptionHandler(SubjectNotFoundException::class)
    fun handleSubjectNotFound(e: SubjectNotFoundException): ResponseEntity<ExceptionMessage> {
        val response = ExceptionMessage(
            message = e.message ?: "Registro de materia no encontrado",
            source = "Base de datos - Materias"
        )
        return ResponseEntity.status(404).body(response)
    }

    @ExceptionHandler(EnrollmentNotFoundException::class)
    fun handleEnrollmentNotFound(e: EnrollmentNotFoundException): ResponseEntity<ExceptionMessage> {
        val response = ExceptionMessage(
            message = e.message ?: "Registro de inscripción no encontrado",
            source = "Base de datos - Inscripciones"
        )
        return ResponseEntity.status(404).body(response)
    }
}

data class ExceptionMessage(
    val message: String,
    val source: String
)