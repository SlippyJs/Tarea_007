package com.example.demo.service

import com.example.demo.dto.EnrollmentRequest
import com.example.demo.dto.EnrollmentStatusUpdateRequest
import com.example.demo.entity.Enrollment
import com.example.demo.entity.Professor
import com.example.demo.entity.Student
import com.example.demo.entity.Subject
import com.example.demo.exceptions.EnrollmentNotFoundException
import com.example.demo.exceptions.StudentNotFoundException
import com.example.demo.exceptions.SubjectNotFoundException
import com.example.demo.repository.EnrollmentRepository
import com.example.demo.repository.StudentRepository
import com.example.demo.repository.SubjectRepository
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class EnrollmentServiceTest {

    @Mock
    private lateinit var enrollmentRepository: EnrollmentRepository

    @Mock
    private lateinit var studentRepository: StudentRepository

    @Mock
    private lateinit var subjectRepository: SubjectRepository

    @InjectMocks
    private lateinit var enrollmentService: EnrollmentService

    // ---------- createEnrollment ----------

    @Test
    fun `createEnrollment lanza StudentNotFoundException cuando el estudiante no existe`() {
        // Arrange
        val request = EnrollmentRequest(studentId = 99L, subjectId = 1L)
        `when`(studentRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(StudentNotFoundException::class.java) {
            enrollmentService.createEnrollment(request)
        }
    }

    @Test
    fun `createEnrollment lanza SubjectNotFoundException cuando la materia no existe`() {
        // Arrange
        val request = EnrollmentRequest(studentId = 1L, subjectId = 99L)
        val student = Student(id = 1L, name = "Ana", email = "ana@puce.edu")
        `when`(studentRepository.findById(1L)).thenReturn(Optional.of(student))
        `when`(subjectRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(SubjectNotFoundException::class.java) {
            enrollmentService.createEnrollment(request)
        }
    }

    @Test
    fun `createEnrollment guarda y retorna la inscripcion cuando los datos son validos`() {
        // Arrange
        val request = EnrollmentRequest(studentId = 1L, subjectId = 1L)
        val student = Student(id = 1L, name = "Ana", email = "ana@puce.edu")
        val professor = Professor(id = 1L, name = "Maria", email = "maria@puce.edu")
        val subject = Subject(id = 1L, name = "Matematicas", code = "MAT101", professor = professor)
        val savedEnrollment = Enrollment(id = 1L, student = student, subject = subject)
        `when`(studentRepository.findById(1L)).thenReturn(Optional.of(student))
        `when`(subjectRepository.findById(1L)).thenReturn(Optional.of(subject))
        `when`(enrollmentRepository.save(any(Enrollment::class.java))).thenReturn(savedEnrollment)

        // Act
        val response = enrollmentService.createEnrollment(request)

        // Assert
        assertEquals(1L, response.id)
        assertEquals("Ana", response.student.name)
        assertEquals("Matematicas", response.subject.name)
    }

    // ---------- getAllEnrollments ----------

    @Test
    fun `getAllEnrollments retorna la lista de inscripciones`() {
        // Arrange
        val student = Student(id = 1L, name = "Ana", email = "ana@puce.edu")
        val professor = Professor(id = 1L, name = "Maria", email = "maria@puce.edu")
        val subject = Subject(id = 1L, name = "Matematicas", code = "MAT101", professor = professor)
        val enrollments = listOf(
            Enrollment(id = 1L, student = student, subject = subject),
            Enrollment(id = 2L, student = student, subject = subject)
        )
        `when`(enrollmentRepository.findAll()).thenReturn(enrollments)

        // Act
        val response = enrollmentService.getAllEnrollments()

        // Assert
        assertEquals(2, response.size)
    }

    // ---------- getEnrollmentById ----------

    @Test
    fun `getEnrollmentById retorna la inscripcion cuando existe`() {
        // Arrange
        val student = Student(id = 1L, name = "Ana", email = "ana@puce.edu")
        val professor = Professor(id = 1L, name = "Maria", email = "maria@puce.edu")
        val subject = Subject(id = 1L, name = "Matematicas", code = "MAT101", professor = professor)
        val enrollment = Enrollment(id = 1L, student = student, subject = subject)
        `when`(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment))

        // Act
        val response = enrollmentService.getEnrollmentById(1L)

        // Assert
        assertEquals(1L, response.id)
    }

    @Test
    fun `getEnrollmentById lanza EnrollmentNotFoundException cuando no existe`() {
        // Arrange
        `when`(enrollmentRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(EnrollmentNotFoundException::class.java) {
            enrollmentService.getEnrollmentById(99L)
        }
    }

    // ---------- updateEnrollmentStatus ----------

    @Test
    fun `updateEnrollmentStatus actualiza y retorna la inscripcion cuando existe`() {
        // Arrange
        val student = Student(id = 1L, name = "Ana", email = "ana@puce.edu")
        val professor = Professor(id = 1L, name = "Maria", email = "maria@puce.edu")
        val subject = Subject(id = 1L, name = "Matematicas", code = "MAT101", professor = professor)
        val enrollment = Enrollment(id = 1L, status = "INSCRITO", student = student, subject = subject)
        val request = EnrollmentStatusUpdateRequest(status = "APROBADO")
        `when`(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment))

        // Act
        val response = enrollmentService.updateEnrollmentStatus(1L, request)

        // Assert
        assertEquals("APROBADO", response.status)
    }

    @Test
    fun `updateEnrollmentStatus lanza EnrollmentNotFoundException cuando no existe`() {
        // Arrange
        val request = EnrollmentStatusUpdateRequest(status = "APROBADO")
        `when`(enrollmentRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(EnrollmentNotFoundException::class.java) {
            enrollmentService.updateEnrollmentStatus(99L, request)
        }
    }

    // ---------- deleteEnrollment ----------

    @Test
    fun `deleteEnrollment lanza EnrollmentNotFoundException cuando el id no existe`() {
        // Arrange
        `when`(enrollmentRepository.existsById(1L)).thenReturn(false)

        // Act & Assert
        assertThrows(EnrollmentNotFoundException::class.java) {
            enrollmentService.deleteEnrollment(1L)
        }
    }

    @Test
    fun `deleteEnrollment elimina la inscripcion cuando el id existe`() {
        // Arrange
        `when`(enrollmentRepository.existsById(1L)).thenReturn(true)

        // Act
        assertDoesNotThrow {
            enrollmentService.deleteEnrollment(1L)
        }

        // Assert
        verify(enrollmentRepository).deleteById(1L)
    }
}
