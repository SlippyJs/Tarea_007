package com.example.demo.controller

import com.example.demo.dto.StudentRequest
import com.example.demo.entity.Student
import com.example.demo.repository.StudentRepository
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
class StudentControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var studentRepository: StudentRepository

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var student: Student

    @BeforeEach
    fun setUp() {
        studentRepository.deleteAll()
        student = studentRepository.save(Student(name = "John Doe", email = "john.doe@example.com"))
    }

    @Test
    fun `should get all students`() {
        mockMvc.perform(get("/api/students"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].name").value("John Doe"))
    }

    @Test
    fun `should get student by id`() {
        mockMvc.perform(get("/api/students/${student.id}"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("John Doe"))
    }

    @Test
    fun `should create a new student`() {
        val studentRequest = StudentRequest(name = "Jane Doe", email = "jane.doe@example.com")
        mockMvc.perform(post("/api/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(studentRequest)))
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("Jane Doe"))
    }

    @Test
    fun `should update a student`() {
        val studentRequest = StudentRequest(name = "John Smith", email = "john.smith@example.com")
        mockMvc.perform(put("/api/students/${student.id}")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(studentRequest)))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name").value("John Smith"))
    }

    @Test
    fun `should delete a student`() {
        mockMvc.perform(delete("/api/students/${student.id}"))
            .andExpect(status().isNoContent)
    }

    @Test
    fun `should return 404 when student not found`() {
        mockMvc.perform(get("/api/students/999"))
            .andExpect(status().isNotFound)
    }
}