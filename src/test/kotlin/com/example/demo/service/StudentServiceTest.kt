package com.example.demo.service

import com.example.demo.dto.StudentRequest
import com.example.demo.entity.Student
import com.example.demo.exceptions.BlankMesaggeException
import com.example.demo.exceptions.StudentNotFoundException
import com.example.demo.repository.StudentRepository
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
class StudentServiceTest {

    @Mock
    private lateinit var studentRepository: StudentRepository

    @InjectMocks
    private lateinit var studentService: StudentService

    // ---------- createStudent ----------

    @Test
    fun `createStudent guarda y retorna el estudiante cuando el nombre es valido`() {
        // Arrange
        val request = StudentRequest(name = "Ana Lopez", email = "ana@puce.edu")
        val savedStudent = Student(id = 1L, name = "Ana Lopez", email = "ana@puce.edu")
        `when`(studentRepository.save(any(Student::class.java))).thenReturn(savedStudent)

        // Act
        val response = studentService.createStudent(request)

        // Assert
        assertEquals(1L, response.id)
        assertEquals("Ana Lopez", response.name)
        assertEquals("ana@puce.edu", response.email)
    }

    @Test
    fun `createStudent lanza BlankMesaggeException cuando el nombre esta vacio`() {
        // Arrange
        val request = StudentRequest(name = "", email = "vacio@puce.edu")

        // Act & Assert
        assertThrows(BlankMesaggeException::class.java) {
            studentService.createStudent(request)
        }
    }

    // ---------- getStudentById ----------

    @Test
    fun `getStudentById retorna el estudiante cuando existe`() {
        // Arrange
        val student = Student(id = 1L, name = "Carlos Ruiz", email = "carlos@puce.edu")
        `when`(studentRepository.findById(1L)).thenReturn(Optional.of(student))

        // Act
        val response = studentService.getStudentById(1L)

        // Assert
        assertEquals(1L, response.id)
        assertEquals("Carlos Ruiz", response.name)
    }

    @Test
    fun `getStudentById lanza StudentNotFoundException cuando no existe`() {
        // Arrange
        `when`(studentRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(StudentNotFoundException::class.java) {
            studentService.getStudentById(99L)
        }
    }

    // ---------- getAllStudents ----------

    @Test
    fun `getAllStudents retorna la lista de estudiantes`() {
        // Arrange
        val students = listOf(
            Student(id = 1L, name = "Ana", email = "ana@puce.edu"),
            Student(id = 2L, name = "Luis", email = "luis@puce.edu")
        )
        `when`(studentRepository.findAll()).thenReturn(students)

        // Act
        val response = studentService.getAllStudents()

        // Assert
        assertEquals(2, response.size)
        assertEquals("Ana", response[0].name)
        assertEquals("Luis", response[1].name)
    }

    // ---------- updateStudent ----------

    @Test
    fun `updateStudent lanza BlankMesaggeException cuando el nombre esta vacio`() {
        // Arrange
        val request = StudentRequest(name = "", email = "vacio@puce.edu")

        // Act & Assert
        assertThrows(BlankMesaggeException::class.java) {
            studentService.updateStudent(1L, request)
        }
    }

    @Test
    fun `updateStudent lanza StudentNotFoundException cuando el id no existe`() {
        // Arrange
        val request = StudentRequest(name = "Nuevo Nombre", email = "nuevo@puce.edu")
        `when`(studentRepository.findById(1L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(StudentNotFoundException::class.java) {
            studentService.updateStudent(1L, request)
        }
    }

    @Test
    fun `updateStudent actualiza y retorna el estudiante cuando el id existe`() {
        // Arrange
        val request = StudentRequest(name = "Nuevo Nombre", email = "nuevo@puce.edu")
        val existingStudent = Student(id = 1L, name = "Viejo Nombre", email = "viejo@puce.edu")
        `when`(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent))

        // Act
        val response = studentService.updateStudent(1L, request)

        // Assert
        assertEquals("Nuevo Nombre", response.name)
        assertEquals("nuevo@puce.edu", response.email)
    }

    // ---------- deleteStudent ----------

    @Test
    fun `deleteStudent lanza StudentNotFoundException cuando el id no existe`() {
        // Arrange
        `when`(studentRepository.existsById(1L)).thenReturn(false)

        // Act & Assert
        assertThrows(StudentNotFoundException::class.java) {
            studentService.deleteStudent(1L)
        }
    }

    @Test
    fun `deleteStudent elimina el estudiante cuando el id existe`() {
        // Arrange
        `when`(studentRepository.existsById(1L)).thenReturn(true)

        // Act
        assertDoesNotThrow {
            studentService.deleteStudent(1L)
        }

        // Assert
        verify(studentRepository).deleteById(1L)
    }
}
