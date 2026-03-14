package com.example.rfid_backend.controller;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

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

import com.example.rfid_backend.config.AppRoles;
import com.example.rfid_backend.dto.ContactRequestDto;
import com.example.rfid_backend.dto.RegisterRequestDto;
import com.example.rfid_backend.dto.UserRequestDto;
import com.example.rfid_backend.model.Role;
import com.example.rfid_backend.repository.RoleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional 
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoleRepository roleRepository; 

    private Role userRole;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        userRole = roleRepository.findByRoleName(AppRoles.USER.name())
                .orElseGet(() -> roleRepository.save(Role.builder().roleName(AppRoles.USER.name()).description("Standard User").build()));
        adminRole = roleRepository.findByRoleName(AppRoles.ADMIN.name())
                .orElseGet(() -> roleRepository.save(Role.builder().roleName(AppRoles.ADMIN.name()).description("Administrator").build()));
    }

    @Test
    void createUser_Success_WithDefaultRole() throws Exception {
        RegisterRequestDto requestDto = RegisterRequestDto.builder()
                .firstName("Test")
                .lastName("User")
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .contacts(new HashSet<>(Collections.singletonList(ContactRequestDto.builder().type("PHONE").value("1112223344").build())))
                .build(); 

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName", is("Test")))
                .andExpect(jsonPath("$.lastName", is("User")))
                .andExpect(jsonPath("$.contacts", hasSize(1)))
                .andExpect(jsonPath("$.roles", hasSize(1)))
                .andExpect(jsonPath("$.roles[0].roleName", is(AppRoles.USER.name())));
    }

    @Test
    void createUser_Success_WithSpecificRole() throws Exception {
        Set<Integer> roleIds = new HashSet<>(Collections.singletonList(adminRole.getId()));
        RegisterRequestDto requestDto = RegisterRequestDto.builder()
                .firstName("Admin")
                .lastName("User")
                .username("adminuser")
                .email("admin@example.com")
                .password("password123")
                .roleIds(roleIds)
                .build();

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName", is("Admin")))
                .andExpect(jsonPath("$.roles", hasSize(1)))
                .andExpect(jsonPath("$.roles[0].roleName", is(AppRoles.ADMIN.name())));
    }

    @Test
    void createUser_UsernameExists_ReturnsConflict() throws Exception {
        RegisterRequestDto existingUserDto = RegisterRequestDto.builder()
                .firstName("Existing")
                .lastName("User")
                .username("existinguser")
                .email("existing@example.com")
                .password("password123")
                .build();
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(existingUserDto)))
                .andExpect(status().isCreated());

        RegisterRequestDto duplicateUserDto = RegisterRequestDto.builder()
                .firstName("Another")
                .lastName("User")
                .username("existinguser") 
                .email("another@example.com")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateUserDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));
    }

    @Test
    void getUserById_Success() throws Exception {
        RegisterRequestDto requestDto = RegisterRequestDto.builder()
                .firstName("Single")
                .lastName("User")
                .username("singleuser")
                .email("single@example.com")
                .password("password123")
                .build();
        String responseContent = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Integer userId = objectMapper.readTree(responseContent).get("id").asInt();

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(userId)))
                .andExpect(jsonPath("$.firstName", is("Single")));
    }

    @Test
    void getUserById_NotFound() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getAllUsers_Success() throws Exception {
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(RegisterRequestDto.builder().firstName("User1").lastName("L1").username("u1").email("u1@e.com").password("p").build())))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(RegisterRequestDto.builder().firstName("User2").lastName("L2").username("u2").email("u2@e.com").password("p").build())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2))); 
    }

    @Test
    void updateUser_Success() throws Exception {
        RegisterRequestDto createDto = RegisterRequestDto.builder()
                .firstName("Original")
                .lastName("Name")
                .username("original")
                .email("original@example.com")
                .password("password")
                .build();
        String responseContent = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer userId = objectMapper.readTree(responseContent).get("id").asInt();

        UserRequestDto updateDto = UserRequestDto.builder()
                .firstName("Updated")
                .lastName("Name")
                .surname("NewSurname")
                .isActive(false)
                .roleIds(new HashSet<>(Collections.singletonList(adminRole.getId()))) 
                .build();

        mockMvc.perform(put("/api/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Updated")))
                .andExpect(jsonPath("$.lastName", is("Name")))
                .andExpect(jsonPath("$.surname", is("NewSurname")))
                .andExpect(jsonPath("$.isActive", is(false)))
                .andExpect(jsonPath("$.roles", hasSize(1)))
                .andExpect(jsonPath("$.roles[0].roleName", is(AppRoles.ADMIN.name())));
    }

    @Test
    void updateUser_NotFound() throws Exception {
        UserRequestDto updateDto = UserRequestDto.builder()
                .firstName("Updated")
                .lastName("Name")
                .isActive(true)
                .build();

        mockMvc.perform(put("/api/users/{id}", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void deleteUser_Success() throws Exception {
        RegisterRequestDto createDto = RegisterRequestDto.builder()
                .firstName("Delete")
                .lastName("Me")
                .username("deleteme")
                .email("delete@example.com")
                .password("password")
                .build();
        String responseContent = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer userId = objectMapper.readTree(responseContent).get("id").asInt();

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_NotFound() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }
}