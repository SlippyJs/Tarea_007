package com.example.demo.controller

import com.example.demo.dto.SubjectRequest
import com.example.demo.entity.Professor
import com.example.demo.entity.Subject
import com.example.demo.repository.ProfessorRepository
import com.example.demo.repository.SubjectRepository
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
class SubjectControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var subjectRepository: SubjectRepository

    @Autowired
    private lateinit var professorRepository: ProfessorRepository

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var professor: Professor
    private lateinit var subject: Subject

    @BeforeEach
    fun setUp() {
        subjectRepository.deleteAll()
        professorRepository.deleteAll()
        professor = professorRepository.save(Professor(name = "Linus Torvalds", email = "linus@example.com"))
        subject = subjectRepository.save(Subject(name = "Operating Systems", code = "OS101", professor = professor))
    }

    @Test
    fun `should get all subjects`() {
        mockMvc.perform(get("/api/subjects"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].name").value("Operating Systems"))
    }

    @Test
    fun `should get subject by id`() {
        mockMvc.perform(get("/api/subjects/${subject.id}"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("Operating Systems"))
    }

    @Test
    fun `should create a new subject`() {
        val subjectRequest = SubjectRequest(name = "Data Structures", code = "DS101", professorId = professor.id!!)
        mockMvc.perform(post("/api/subjects")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(subjectRequest)))
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("Data Structures"))
    }

    @Test
    fun `should return 404 when creating subject with invalid professor id`() {
        val subjectRequest = SubjectRequest(name = "Data Structures", code = "DS101", professorId = 999)
        mockMvc.perform(post("/api/subjects")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(subjectRequest)))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `should update a subject`() {
        val subjectRequest = SubjectRequest(name = "Advanced Operating Systems", code = "OS201", professorId = professor.id!!)
        mockMvc.perform(put("/api/subjects/${subject.id}")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(subjectRequest)))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("Advanced Operating Systems"))
    }

    @Test
    fun `should delete a subject`() {
        mockMvc.perform(delete("/api/subjects/${subject.id}"))
            .andExpect(status().isNoContent)
    }

    @Test
    fun `should return 404 when subject not found`() {
        mockMvc.perform(get("/api/subjects/999"))
            .andExpect(status().isNotFound)
    }
}