package com.example.demo.service

import com.example.demo.dto.ProfessorRequest
import com.example.demo.entity.Professor
import com.example.demo.exceptions.BlankMesaggeException
import com.example.demo.exceptions.ProfessorNotFoundException
import com.example.demo.repository.ProfessorRepository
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
class ProfessorServiceTest {

    @Mock
    private lateinit var professorRepository: ProfessorRepository

    @InjectMocks
    private lateinit var professorService: ProfessorService

    // ---------- createProfessor ----------

    @Test
    fun `createProfessor guarda y retorna el profesor cuando el nombre es valido`() {
        // Arrange
        val request = ProfessorRequest(name = "Maria Perez", email = "maria@puce.edu")
        val savedProfessor = Professor(id = 1L, name = "Maria Perez", email = "maria@puce.edu")
        `when`(professorRepository.save(any(Professor::class.java))).thenReturn(savedProfessor)

        // Act
        val response = professorService.createProfessor(request)

        // Assert
        assertEquals(1L, response.id)
        assertEquals("Maria Perez", response.name)
    }

    @Test
    fun `createProfessor lanza BlankMesaggeException cuando el nombre esta vacio`() {
        // Arrange
        val request = ProfessorRequest(name = "", email = "vacio@puce.edu")

        // Act & Assert
        assertThrows(BlankMesaggeException::class.java) {
            professorService.createProfessor(request)
        }
    }

    // ---------- getAllProfessors ----------

    @Test
    fun `getAllProfessors retorna la lista de profesores`() {
        // Arrange
        val professors = listOf(
            Professor(id = 1L, name = "Maria", email = "maria@puce.edu"),
            Professor(id = 2L, name = "Jorge", email = "jorge@puce.edu")
        )
        `when`(professorRepository.findAll()).thenReturn(professors)

        // Act
        val response = professorService.getAllProfessors()

        // Assert
        assertEquals(2, response.size)
        assertEquals("Jorge", response[1].name)
    }

    // ---------- getProfessorById ----------

    @Test
    fun `getProfessorById retorna el profesor cuando existe`() {
        // Arrange
        val professor = Professor(id = 1L, name = "Maria Perez", email = "maria@puce.edu")
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(professor))

        // Act
        val response = professorService.getProfessorById(1L)

        // Assert
        assertEquals("Maria Perez", response.name)
    }

    @Test
    fun `getProfessorById lanza ProfessorNotFoundException cuando no existe`() {
        // Arrange
        `when`(professorRepository.findById(99L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(ProfessorNotFoundException::class.java) {
            professorService.getProfessorById(99L)
        }
    }

    // ---------- updateProfessor ----------

    @Test
    fun `updateProfessor lanza BlankMesaggeException cuando el nombre esta vacio`() {
        // Arrange
        val request = ProfessorRequest(name = "", email = "vacio@puce.edu")

        // Act & Assert
        assertThrows(BlankMesaggeException::class.java) {
            professorService.updateProfessor(1L, request)
        }
    }

    @Test
    fun `updateProfessor lanza ProfessorNotFoundException cuando el id no existe`() {
        // Arrange
        val request = ProfessorRequest(name = "Nuevo Nombre", email = "nuevo@puce.edu")
        `when`(professorRepository.findById(1L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(ProfessorNotFoundException::class.java) {
            professorService.updateProfessor(1L, request)
        }
    }

    @Test
    fun `updateProfessor actualiza y retorna el profesor cuando el id existe`() {
        // Arrange
        val request = ProfessorRequest(name = "Nuevo Nombre", email = "nuevo@puce.edu")
        val existingProfessor = Professor(id = 1L, name = "Viejo Nombre", email = "viejo@puce.edu")
        `when`(professorRepository.findById(1L)).thenReturn(Optional.of(existingProfessor))

        // Act
        val response = professorService.updateProfessor(1L, request)

        // Assert
        assertEquals("Nuevo Nombre", response.name)
        assertEquals("nuevo@puce.edu", response.email)
    }

    // ---------- deleteProfessor ----------

    @Test
    fun `deleteProfessor lanza ProfessorNotFoundException cuando el id no existe`() {
        // Arrange
        `when`(professorRepository.existsById(1L)).thenReturn(false)

        // Act & Assert
        assertThrows(ProfessorNotFoundException::class.java) {
            professorService.deleteProfessor(1L)
        }
    }

    @Test
    fun `deleteProfessor elimina el profesor cuando el id existe`() {
        // Arrange
        `when`(professorRepository.existsById(1L)).thenReturn(true)

        // Act
        assertDoesNotThrow {
            professorService.deleteProfessor(1L)
        }

        // Assert
        verify(professorRepository).deleteById(1L)
    }
}
