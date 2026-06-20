package com.example.demo.controller

import com.example.demo.dto.ProfessorRequest
import com.example.demo.entity.Professor
import com.example.demo.repository.ProfessorRepository
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
class ProfessorControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var professorRepository: ProfessorRepository

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var professor: Professor

    @BeforeEach
    fun setUp() {
        professorRepository.deleteAll()
        professor = professorRepository.save(Professor(name = "Alan Turing", email = "alan@example.com"))
    }

    @Test
    fun `should get all professors`() {
        mockMvc.perform(get("/api/professors"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].name").value("Alan Turing"))
    }

    @Test
    fun `should get professor by id`() {
        mockMvc.perform(get("/api/professors/${professor.id}"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("Alan Turing"))
    }

    @Test
    fun `should create a new professor`() {
        val professorRequest = ProfessorRequest(name = "Ada Lovelace", email = "ada@example.com")
        mockMvc.perform(post("/api/professors")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(professorRequest)))
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("Ada Lovelace"))
    }

    @Test
    fun `should update a professor`() {
        val professorRequest = ProfessorRequest(name = "Alan Mathison Turing", email = "alan@example.com")
        mockMvc.perform(put("/api/professors/${professor.id}")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(professorRequest)))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("Alan Mathison Turing"))
    }

    @Test
    fun `should delete a professor`() {
        mockMvc.perform(delete("/api/professors/${professor.id}"))
            .andExpect(status().isNoContent)
    }

    @Test
    fun `should return 404 when professor not found`() {
        mockMvc.perform(get("/api/professors/999"))
            .andExpect(status().isNotFound)
    }
}