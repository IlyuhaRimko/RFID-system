package com.example.rfid_backend.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.example.rfid_backend.dto.RoleRequestDto;
import com.example.rfid_backend.model.Role;
import com.example.rfid_backend.repository.RoleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoleRepository roleRepository; 
    @BeforeEach
    void setUp() {
        roleRepository.deleteAll();
    }

    @Test
    void createRole_Success() throws Exception {
        RoleRequestDto requestDto = RoleRequestDto.builder()
                .roleName("NEW_ROLE")
                .description("A newly created role")
                .build();

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roleName", is("NEW_ROLE")))
                .andExpect(jsonPath("$.description", is("A newly created role")));
    }

    @Test
    void createRole_RoleNameAlreadyExists_ReturnsConflict() throws Exception {
        roleRepository.save(Role.builder().roleName("EXISTING_ROLE").description("Existing role").build());

        RoleRequestDto requestDto = RoleRequestDto.builder()
                .roleName("EXISTING_ROLE")
                .description("Another role with same name")
                .build();

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));
    }

    @Test
    void getRoleById_Success() throws Exception {
        Role role = roleRepository.save(Role.builder().roleName("FETCH_ROLE").description("Role to fetch").build());

        mockMvc.perform(get("/api/roles/{id}", role.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(role.getId())))
                .andExpect(jsonPath("$.roleName", is("FETCH_ROLE")));
    }

    @Test
    void getRoleById_NotFound() throws Exception {
        mockMvc.perform(get("/api/roles/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getAllRoles_Success() throws Exception {
        roleRepository.save(Role.builder().roleName("ROLE_A").description("Desc A").build());
        roleRepository.save(Role.builder().roleName("ROLE_B").description("Desc B").build());

        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].roleName", is("ROLE_A"))) 
                .andExpect(jsonPath("$[1].roleName", is("ROLE_B")));
    }

    @Test
    void updateRole_Success() throws Exception {
        Role role = roleRepository.save(Role.builder().roleName("OLD_NAME").description("Old description").build());

        RoleRequestDto updateDto = RoleRequestDto.builder()
                .roleName("UPDATED_NAME")
                .description("Updated description")
                .build();

        mockMvc.perform(put("/api/roles/{id}", role.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleName", is("UPDATED_NAME")))
                .andExpect(jsonPath("$.description", is("Updated description")));
    }

    @Test
    void updateRole_NotFound() throws Exception {
        RoleRequestDto updateDto = RoleRequestDto.builder()
                .roleName("NON_EXISTENT")
                .description("Non existent")
                .build();

        mockMvc.perform(put("/api/roles/{id}", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateRole_NewRoleNameAlreadyExists_ReturnsConflict() throws Exception {
        roleRepository.save(Role.builder().roleName("ROLE_1").description("Desc 1").build());
        Role roleToUpdate = roleRepository.save(Role.builder().roleName("ROLE_2").description("Desc 2").build());

        RoleRequestDto updateDto = RoleRequestDto.builder()
                .roleName("ROLE_1")
                .description("Updated description")
                .build();

        mockMvc.perform(put("/api/roles/{id}", roleToUpdate.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));
    }

    @Test
    void deleteRole_Success() throws Exception {
        Role role = roleRepository.save(Role.builder().roleName("DELETE_ME").description("Role to delete").build());

        mockMvc.perform(delete("/api/roles/{id}", role.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/roles/{id}", role.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteRole_NotFound() throws Exception {
        mockMvc.perform(delete("/api/roles/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }
}


