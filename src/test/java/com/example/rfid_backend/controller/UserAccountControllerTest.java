package com.example.rfid_backend.controller;

import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.example.rfid_backend.dto.RegisterRequestDto;
import com.example.rfid_backend.dto.UserAccountRequestDto;
import com.example.rfid_backend.model.Role;
import com.example.rfid_backend.repository.RoleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserAccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        roleRepository.findByRoleName("USER")
                .orElseGet(() -> roleRepository.save(Role.builder().roleName("USER").description("Standard User").build()));
    }

    private Integer createTestUserAndGetUserId() throws Exception {
        RegisterRequestDto requestDto = RegisterRequestDto.builder()
                .firstName("John")
                .lastName("Doe")
                .username("johndoe")
                .email("john.doe@example.com")
                .password("password123")
                .build();

        String responseContent = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(responseContent).get("id").asInt();
    }

    @Test
    void getUserAccountByUserId_Success() throws Exception {
        Integer userId = createTestUserAndGetUserId();

        mockMvc.perform(get("/api/users/{userId}/account", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("johndoe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")));
    }

    @Test
    void getUserAccountByUserId_NotFound() throws Exception {
        mockMvc.perform(get("/api/users/{userId}/account", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateUserAccount_Success() throws Exception {
        Integer userId = createTestUserAndGetUserId();

        UserAccountRequestDto updateDto = UserAccountRequestDto.builder()
                .username("updateduser")
                .email("updated@example.com")
                .password("newpassword123")
                .build();

        mockMvc.perform(put("/api/users/{userId}/account", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("updateduser")))
                .andExpect(jsonPath("$.email", is("updated@example.com")));

        mockMvc.perform(get("/api/users/{userId}/account", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("updateduser")));
    }

    @Test
    void updateUserAccount_Conflict() throws Exception {
        createTestUserAndGetUserId();
        RegisterRequestDto secondUserDto = RegisterRequestDto.builder()
                .firstName("Jane")
                .lastName("Smith")
                .username("janesmith")
                .email("jane.smith@example.com")
                .password("password123")
                .build();

        String secondUserResponse = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondUserDto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Integer secondUserId = objectMapper.readTree(secondUserResponse).get("id").asInt();

        UserAccountRequestDto updateDto = UserAccountRequestDto.builder()
                .username("johndoe") 
                .email("jane.smith.new@example.com")
                .password("newpassword")
                .build();

        mockMvc.perform(put("/api/users/{userId}/account", secondUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }
}
