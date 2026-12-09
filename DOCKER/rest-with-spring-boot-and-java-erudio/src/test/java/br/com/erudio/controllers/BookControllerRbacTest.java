package br.com.erudio.controllers;

import br.com.erudio.data.dto.BookDTO;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.security.jwt.JwtTokenProvider;
import br.com.erudio.services.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for RBAC (Role-Based Access Control) enforcement on BookController.
 * Tests @PreAuthorize annotations to verify role-based endpoint access restrictions.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("BookController RBAC Tests")
public class BookControllerRbacTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private PasswordEncoder passwordEncoder;

    private BookDTO testBookDTO;

    @BeforeEach
    void setUp() {
        testBookDTO = new BookDTO();
        testBookDTO.setId(1L);
        testBookDTO.setTitle("Clean Code");
        testBookDTO.setAuthor("Robert C. Martin");
        testBookDTO.setPrice(49.99);
        testBookDTO.setLaunchDate(LocalDate.of(2008, 8, 1));
    }

    @Test
    @DisplayName("GET /api/book - ADMIN can access")
    @WithMockUser(authorities = "ADMIN")
    void testFindAllWithAdminRole() throws Exception {
        when(bookService.findAll(org.mockito.ArgumentMatchers.any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(org.springframework.hateoas.PagedModel.empty());

        mockMvc.perform(get("/api/book")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/book - MANAGER can access")
    @WithMockUser(authorities = "MANAGER")
    void testFindAllWithManagerRole() throws Exception {
        when(bookService.findAll(org.mockito.ArgumentMatchers.any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(org.springframework.hateoas.PagedModel.empty());

        mockMvc.perform(get("/api/book")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/book - COMMON_USER can access")
    @WithMockUser(authorities = "COMMON_USER")
    void testFindAllWithCommonUserRole() throws Exception {
        when(bookService.findAll(org.mockito.ArgumentMatchers.any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(org.springframework.hateoas.PagedModel.empty());

        mockMvc.perform(get("/api/book")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/book - Unauthenticated user denied (401)")
    void testFindAllUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/book")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/book - ADMIN can create")
    @WithMockUser(authorities = "ADMIN")
    void testCreateWithAdminRole() throws Exception {
        when(bookService.create(org.mockito.ArgumentMatchers.any(BookDTO.class)))
                .thenReturn(testBookDTO);

        mockMvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookDTO)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/book - MANAGER can create")
    @WithMockUser(authorities = "MANAGER")
    void testCreateWithManagerRole() throws Exception {
        when(bookService.create(org.mockito.ArgumentMatchers.any(BookDTO.class)))
                .thenReturn(testBookDTO);

        mockMvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookDTO)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/book - COMMON_USER cannot create (403)")
    @WithMockUser(authorities = "COMMON_USER")
    void testCreateWithCommonUserRole() throws Exception {
        mockMvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/book - Unauthenticated user denied (401)")
    void testCreateUnauthenticated() throws Exception {
        mockMvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PUT /api/book - ADMIN can update")
    @WithMockUser(authorities = "ADMIN")
    void testUpdateWithAdminRole() throws Exception {
        when(bookService.update(org.mockito.ArgumentMatchers.any(BookDTO.class)))
                .thenReturn(testBookDTO);

        mockMvc.perform(put("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookDTO)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /api/book - MANAGER can update")
    @WithMockUser(authorities = "MANAGER")
    void testUpdateWithManagerRole() throws Exception {
        when(bookService.update(org.mockito.ArgumentMatchers.any(BookDTO.class)))
                .thenReturn(testBookDTO);

        mockMvc.perform(put("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookDTO)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /api/book - COMMON_USER cannot update (403)")
    @WithMockUser(authorities = "COMMON_USER")
    void testUpdateWithCommonUserRole() throws Exception {
        mockMvc.perform(put("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBookDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/book/{id} - ADMIN can delete")
    @WithMockUser(authorities = "ADMIN")
    void testDeleteWithAdminRole() throws Exception {
        mockMvc.perform(delete("/api/book/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/book/{id} - MANAGER can delete")
    @WithMockUser(authorities = "MANAGER")
    void testDeleteWithManagerRole() throws Exception {
        mockMvc.perform(delete("/api/book/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/book/{id} - COMMON_USER cannot delete (403)")
    @WithMockUser(authorities = "COMMON_USER")
    void testDeleteWithCommonUserRole() throws Exception {
        mockMvc.perform(delete("/api/book/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/book/{id} - Unauthenticated user denied (401)")
    void testDeleteUnauthenticated() throws Exception {
        mockMvc.perform(delete("/api/book/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/book/{id} - All authenticated users can read")
    @WithMockUser(authorities = "COMMON_USER")
    void testFindByIdWithCommonUserRole() throws Exception {
        when(bookService.findById(1L))
                .thenReturn(testBookDTO);

        mockMvc.perform(get("/api/book/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/book/count - All authenticated users can access")
    @WithMockUser(authorities = "COMMON_USER")
    void testCountWithCommonUserRole() throws Exception {
        when(bookService.count())
                .thenReturn(10L);

        mockMvc.perform(get("/api/book/count")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
