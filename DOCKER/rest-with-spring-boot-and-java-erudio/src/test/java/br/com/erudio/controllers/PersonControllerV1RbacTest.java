package br.com.erudio.controllers;

import br.com.erudio.data.dto.v1.PersonDTOV1;
import br.com.erudio.integrationtests.testcontainers.AbstractIntegrationTest;
import br.com.erudio.security.jwt.JwtTokenProvider;
import br.com.erudio.services.PersonServiceV1;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for RBAC (Role-Based Access Control) enforcement on PersonControllerV1.
 * Tests @PreAuthorize annotations to verify role-based endpoint access restrictions.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("PersonControllerV1 RBAC Tests")
public class PersonControllerV1RbacTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PersonServiceV1 personService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private PasswordEncoder passwordEncoder;

    private PersonDTOV1 testPersonDTO;

    @BeforeEach
    void setUp() {
        testPersonDTO = new PersonDTOV1();
        testPersonDTO.setId(1L);
        testPersonDTO.setFirstName("John");
        testPersonDTO.setLastName("Doe");
        testPersonDTO.setAddress("123 Main St");
        testPersonDTO.setGender("M");
        testPersonDTO.setEnabled(true);
    }

    @Test
    @DisplayName("GET /api/v1/person - ADMIN can access")
    @WithMockUser(authorities = "ADMIN")
    void testFindAllWithAdminRole() throws Exception {
        when(personService.findAll(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(org.springframework.hateoas.PagedModel.empty());

        mockMvc.perform(get("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/person - MANAGER can access")
    @WithMockUser(authorities = "MANAGER")
    void testFindAllWithManagerRole() throws Exception {
        when(personService.findAll(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(org.springframework.hateoas.PagedModel.empty());

        mockMvc.perform(get("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/person - COMMON_USER can access")
    @WithMockUser(authorities = "COMMON_USER")
    void testFindAllWithCommonUserRole() throws Exception {
        when(personService.findAll(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(org.springframework.hateoas.PagedModel.empty());

        mockMvc.perform(get("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/person - Unauthenticated user denied (401)")
    void testFindAllUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/v1/person - ADMIN can create")
    @WithMockUser(authorities = "ADMIN")
    void testCreateWithAdminRole() throws Exception {
        when(personService.create(org.mockito.ArgumentMatchers.any(PersonDTOV1.class)))
                .thenReturn(testPersonDTO);

        mockMvc.perform(post("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPersonDTO)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/v1/person - MANAGER can create")
    @WithMockUser(authorities = "MANAGER")
    void testCreateWithManagerRole() throws Exception {
        when(personService.create(org.mockito.ArgumentMatchers.any(PersonDTOV1.class)))
                .thenReturn(testPersonDTO);

        mockMvc.perform(post("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPersonDTO)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/v1/person - COMMON_USER cannot create (403)")
    @WithMockUser(authorities = "COMMON_USER")
    void testCreateWithCommonUserRole() throws Exception {
        mockMvc.perform(post("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPersonDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/v1/person - Unauthenticated user denied (401)")
    void testCreateUnauthenticated() throws Exception {
        mockMvc.perform(post("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPersonDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PUT /api/v1/person - ADMIN can update")
    @WithMockUser(authorities = "ADMIN")
    void testUpdateWithAdminRole() throws Exception {
        when(personService.update(org.mockito.ArgumentMatchers.any(PersonDTOV1.class)))
                .thenReturn(testPersonDTO);

        mockMvc.perform(put("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPersonDTO)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /api/v1/person - MANAGER can update")
    @WithMockUser(authorities = "MANAGER")
    void testUpdateWithManagerRole() throws Exception {
        when(personService.update(org.mockito.ArgumentMatchers.any(PersonDTOV1.class)))
                .thenReturn(testPersonDTO);

        mockMvc.perform(put("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPersonDTO)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /api/v1/person - COMMON_USER cannot update (403)")
    @WithMockUser(authorities = "COMMON_USER")
    void testUpdateWithCommonUserRole() throws Exception {
        mockMvc.perform(put("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPersonDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/v1/person/{id} - ADMIN can delete")
    @WithMockUser(authorities = "ADMIN")
    void testDeleteWithAdminRole() throws Exception {
        mockMvc.perform(delete("/api/v1/person/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/v1/person/{id} - MANAGER can delete")
    @WithMockUser(authorities = "MANAGER")
    void testDeleteWithManagerRole() throws Exception {
        mockMvc.perform(delete("/api/v1/person/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/v1/person/{id} - COMMON_USER cannot delete (403)")
    @WithMockUser(authorities = "COMMON_USER")
    void testDeleteWithCommonUserRole() throws Exception {
        mockMvc.perform(delete("/api/v1/person/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/v1/person/{id} - Unauthenticated user denied (401)")
    void testDeleteUnauthenticated() throws Exception {
        mockMvc.perform(delete("/api/v1/person/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/v1/person/{id} - All authenticated users can read")
    @WithMockUser(authorities = "COMMON_USER")
    void testFindByIdWithCommonUserRole() throws Exception {
        when(personService.findById(1L))
                .thenReturn(testPersonDTO);

        mockMvc.perform(get("/api/v1/person/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/person/count - All authenticated users can access")
    @WithMockUser(authorities = "COMMON_USER")
    void testCountWithCommonUserRole() throws Exception {
        when(personService.count())
                .thenReturn(5L);

        mockMvc.perform(get("/api/v1/person/count")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
