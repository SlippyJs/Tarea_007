package com.example.demo.service

import com.example.demo.dto.SubjectRequest
import com.example.demo.entity.Professor
import com.example.demo.entity.Subject
import com.example.demo.exceptions.BlankMesaggeException
import com.example.demo.exceptions.ProfessorNotFoundException
import com.example.demo.exceptions.SubjectNotFoundException
import com.example.demo.repository.ProfessorRepository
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
class SubjectServiceTest {

    @Mock
    private lateinit var subjectRepository: SubjectRepository

    @Mock
    private lateinit var professorRepository: ProfessorRepository

    @InjectMocks
    private lateinit var subjectService: SubjectService

    // ---------- createSubject ----------
    // request.name.isBlank() || request.code.isBlank()  -> dos operandos, se cubren ambos lados

    @Test
    fun `createSubject lanza BlankMesaggeException cuando el nombre esta vacio`() {
        // Arrange
        val request = SubjectRequest(name = "", code = "MAT101", professorId = 1L)

        // Act & Assert
        assertThrows(BlankMesaggeException::class.java) {
            subjectService.createSubject(request)
        }
    }

    @Test
    fun `createSubject lanza BlankMesaggeException cuando el codigo esta vacio`() {
        // Arrange
        val request = SubjectRequest(name = "Matematicas", code = "", professorId = 1L)

        // Act & Assert
        assertThrows(BlankMesaggeException::class.java) {
            subjectService.createSubject(request)
        }
    }

    @Test
    fun `createSubject lanza ProfessorNotFoundException cuando el profesor no existe`() {
        // Arrange
        val request = SubjectRequest(name = "Matematicas", code = "MAT101", professorId = 99L)
        `when`(professorRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(ProfessorNotFoundException::class.java) {
            subjectService.createSubject(request)
        }
    }

    @Test
    fun `createSubject guarda y retorna la materia cuando los datos son validos`() {
        // Arrange
        val request = SubjectRequest(name = "Matematicas", code = "MAT101", professorId = 1L)
        val professor = Professor(id = 1L, name = "Maria Perez", email = "maria@puce.edu")
        val savedSubject = Subject(id = 1L, name = "Matematicas", code = "MAT101", professor = professor)
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(professor))
        `when`(subjectRepository.save(any(Subject::class.java))).thenReturn(savedSubject)

        // Act
        val response = subjectService.createSubject(request)

        // Assert
        assertEquals("Matematicas", response.name)
        assertEquals("MAT101", response.code)
        assertEquals(1L, response.professor.id)
    }

    // ---------- getAllSubjects ----------

    @Test
    fun `getAllSubjects retorna la lista de materias`() {
        // Arrange
        val professor = Professor(id = 1L, name = "Maria", email = "maria@puce.edu")
        val subjects = listOf(
            Subject(id = 1L, name = "Matematicas", code = "MAT101", professor = professor),
            Subject(id = 2L, name = "Fisica", code = "FIS101", professor = professor)
        )
        `when`(subjectRepository.findAll()).thenReturn(subjects)

        // Act
        val response = subjectService.getAllSubjects()

        // Assert
        assertEquals(2, response.size)
        assertEquals("Fisica", response[1].name)
    }

    // ---------- getSubjectById ----------

    @Test
    fun `getSubjectById retorna la materia cuando existe`() {
        // Arrange
        val professor = Professor(id = 1L, name = "Maria", email = "maria@puce.edu")
        val subject = Subject(id = 1L, name = "Matematicas", code = "MAT101", professor = professor)
        `when`(subjectRepository.findById(1L)).thenReturn(Optional.of(subject))

        // Act
        val response = subjectService.getSubjectById(1L)

        // Assert
        assertEquals("Matematicas", response.name)
    }

    @Test
    fun `getSubjectById lanza SubjectNotFoundException cuando no existe`() {
        // Arrange
        `when`(subjectRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(SubjectNotFoundException::class.java) {
            subjectService.getSubjectById(99L)
        }
    }

    // ---------- updateSubject ----------

    @Test
    fun `updateSubject lanza BlankMesaggeException cuando el nombre esta vacio`() {
        // Arrange
        val request = SubjectRequest(name = "", code = "MAT101", professorId = 1L)

        // Act & Assert
        assertThrows(BlankMesaggeException::class.java) {
            subjectService.updateSubject(1L, request)
        }
    }

    @Test
    fun `updateSubject lanza BlankMesaggeException cuando el codigo esta vacio`() {
        // Arrange
        val request = SubjectRequest(name = "Matematicas", code = "", professorId = 1L)

        // Act & Assert
        assertThrows(BlankMesaggeException::class.java) {
            subjectService.updateSubject(1L, request)
        }
    }

    @Test
    fun `updateSubject lanza ProfessorNotFoundException cuando el profesor no existe`() {
        // Arrange
        val request = SubjectRequest(name = "Matematicas", code = "MAT101", professorId = 99L)
        `when`(professorRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(ProfessorNotFoundException::class.java) {
            subjectService.updateSubject(1L, request)
        }
    }

    @Test
    fun `updateSubject lanza SubjectNotFoundException cuando la materia no existe`() {
        // Arrange
        val request = SubjectRequest(name = "Matematicas", code = "MAT101", professorId = 1L)
        val professor = Professor(id = 1L, name = "Maria", email = "maria@puce.edu")
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(professor))
        `when`(subjectRepository.findById(1L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(SubjectNotFoundException::class.java) {
            subjectService.updateSubject(1L, request)
        }
    }

    @Test
    fun `updateSubject actualiza y retorna la materia cuando los datos son validos`() {
        // Arrange
        val request = SubjectRequest(name = "Calculo", code = "MAT102", professorId = 1L)
        val professor = Professor(id = 1L, name = "Maria", email = "maria@puce.edu")
        val existingSubject = Subject(id = 1L, name = "Matematicas", code = "MAT101", professor = professor)
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(professor))
        `when`(subjectRepository.findById(1L)).thenReturn(Optional.of(existingSubject))

        // Act
        val response = subjectService.updateSubject(1L, request)

        // Assert
        assertEquals("Calculo", response.name)
        assertEquals("MAT102", response.code)
    }

    // ---------- deleteSubject ----------

    @Test
    fun `deleteSubject lanza SubjectNotFoundException cuando el id no existe`() {
        // Arrange
        `when`(subjectRepository.existsById(1L)).thenReturn(false)

        // Act & Assert
        assertThrows(SubjectNotFoundException::class.java) {
            subjectService.deleteSubject(1L)
        }
    }

    @Test
    fun `deleteSubject elimina la materia cuando el id existe`() {
        // Arrange
        `when`(subjectRepository.existsById(1L)).thenReturn(true)

        // Act
        assertDoesNotThrow {
            subjectService.deleteSubject(1L)
        }

        // Assert
        verify(subjectRepository).deleteById(1L)
    }
}
