package com.example.demo.controller

import com.example.demo.dto.EnrollmentRequest
import com.example.demo.dto.EnrollmentStatusUpdateRequest
import com.example.demo.entity.Enrollment
import com.example.demo.entity.Professor
import com.example.demo.entity.Student
import com.example.demo.entity.Subject
import com.example.demo.repository.EnrollmentRepository
import com.example.demo.repository.ProfessorRepository
import com.example.demo.repository.StudentRepository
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
class EnrollmentControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var enrollmentRepository: EnrollmentRepository

    @Autowired
    private lateinit var studentRepository: StudentRepository

    @Autowired
    private lateinit var subjectRepository: SubjectRepository

    @Autowired
    private lateinit var professorRepository: ProfessorRepository

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var student: Student
    private lateinit var professor: Professor
    private lateinit var subject: Subject
    private lateinit var enrollment: Enrollment

    @BeforeEach
    fun setUp() {
        enrollmentRepository.deleteAll()
        subjectRepository.deleteAll()
        studentRepository.deleteAll()
        professorRepository.deleteAll()

        student = studentRepository.save(Student(name = "Grace Hopper", email = "grace@example.com"))
        professor = professorRepository.save(Professor(name = "Donald Knuth", email = "donald@example.com"))
        subject = subjectRepository.save(Subject(name = "The Art of Computer Programming", code = "AOCP", professor = professor))
        enrollment = enrollmentRepository.save(Enrollment(student = student, subject = subject))
    }

    @Test
    fun `should get all enrollments`() {
        mockMvc.perform(get("/api/enrollments"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].student.name").value("Grace Hopper"))
            .andExpect(jsonPath("$[0].subject.name").value("The Art of Computer Programming"))
    }

    @Test
    fun `should get enrollment by id`() {
        mockMvc.perform(get("/api/enrollments/${enrollment.id}"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.student.name").value("Grace Hopper"))
    }

    @Test
    fun `should create a new enrollment`() {
        val newStudent = studentRepository.save(Student(name = "New Student", email = "new@student.com"))
        val enrollmentRequest = EnrollmentRequest(studentId = newStudent.id!!, subjectId = subject.id!!)
        mockMvc.perform(post("/api/enrollments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(enrollmentRequest)))
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.student.name").value("New Student"))
            .andExpect(jsonPath("$.status").value("INSCRITO"))
    }

    @Test
    fun `should return 404 when creating enrollment with invalid student id`() {
        val enrollmentRequest = EnrollmentRequest(studentId = 999, subjectId = subject.id!!)
        mockMvc.perform(post("/api/enrollments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(enrollmentRequest)))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `should update an enrollment status`() {
        val enrollmentRequest = EnrollmentStatusUpdateRequest(status = "APROBADO")
        mockMvc.perform(put("/api/enrollments/${enrollment.id}")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(enrollmentRequest)))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.status").value("APROBADO"))
    }

    @Test
    fun `should delete an enrollment`() {
        mockMvc.perform(delete("/api/enrollments/${enrollment.id}"))
            .andExpect(status().isNoContent)
    }

    @Test
    fun `should return 404 when enrollment not found`() {
        mockMvc.perform(get("/api/enrollments/999"))
            .andExpect(status().isNotFound)
    }
}