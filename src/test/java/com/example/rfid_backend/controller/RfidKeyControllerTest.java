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
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.example.rfid_backend.dto.RfidKeyRequestDto;
import com.example.rfid_backend.model.RfidKey;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.RfidKeyRepository;
import com.example.rfid_backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class RfidKeyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RfidKeyRepository rfidKeyRepository;

    private User testUser;
    private User anotherUser;

    @BeforeEach
    void setUp() {
        rfidKeyRepository.deleteAll();
        userRepository.deleteAll();

        testUser = User.builder().firstName("Test").lastName("User").isActive(true).build();
        testUser = userRepository.save(testUser);

        anotherUser = User.builder().firstName("Another").lastName("User").isActive(true).build();
        anotherUser = userRepository.save(anotherUser);
    }

    @Test
    void createRfidKey_Success() throws Exception {
        RfidKeyRequestDto requestDto = RfidKeyRequestDto.builder()
                .rfidUid("TEST_UID_123")
                .isActive(true)
                .userId(testUser.getId())
                .build();

        mockMvc.perform(post("/api/rfid-keys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print()) 
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rfidUid", is("TEST_UID_123")))
                .andExpect(jsonPath("$.isActive", is(true)))
                .andExpect(jsonPath("$.user.id", is(testUser.getId())));
    }

    @Test
    void createRfidKey_RfidUidAlreadyExists_ReturnsConflict() throws Exception {
        rfidKeyRepository.save(RfidKey.builder().rfidUid("EXISTING_UID").isActive(true).user(testUser).build());

        RfidKeyRequestDto requestDto = RfidKeyRequestDto.builder()
                .rfidUid("EXISTING_UID")
                .isActive(true)
                .userId(testUser.getId())
                .build();

        mockMvc.perform(post("/api/rfid-keys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));
    }

    @Test
    void createRfidKey_UserNotFound_ReturnsNotFound() throws Exception {
        RfidKeyRequestDto requestDto = RfidKeyRequestDto.builder()
                .rfidUid("NON_EXISTENT_USER_KEY")
                .isActive(true)
                .userId(9999)
                .build();

        mockMvc.perform(post("/api/rfid-keys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getRfidKeyById_Success() throws Exception {
        RfidKey rfidKey = RfidKey.builder().rfidUid("GET_UID").isActive(true).user(testUser).build();
        rfidKey = rfidKeyRepository.save(rfidKey);

        mockMvc.perform(get("/api/rfid-keys/{id}", rfidKey.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(rfidKey.getId())))
                .andExpect(jsonPath("$.rfidUid", is("GET_UID")))
                .andExpect(jsonPath("$.user.id", is(testUser.getId())));
    }

    @Test
    void getRfidKeyById_NotFound() throws Exception {
        mockMvc.perform(get("/api/rfid-keys/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getAllRfidKeys_Success() throws Exception {
        rfidKeyRepository.save(RfidKey.builder().rfidUid("UID1").isActive(true).user(testUser).build());
        rfidKeyRepository.save(RfidKey.builder().rfidUid("UID2").isActive(false).user(anotherUser).build());

        mockMvc.perform(get("/api/rfid-keys"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].rfidUid", is("UID1")))
                .andExpect(jsonPath("$[1].rfidUid", is("UID2")));
    }

    @Test
    void getRfidKeysByUserId_Success() throws Exception {
        rfidKeyRepository.save(RfidKey.builder().rfidUid("USER_KEY_1").isActive(true).user(testUser).build());
        rfidKeyRepository.save(RfidKey.builder().rfidUid("USER_KEY_2").isActive(false).user(testUser).build());
        rfidKeyRepository.save(RfidKey.builder().rfidUid("ANOTHER_USER_KEY").isActive(true).user(anotherUser).build());

        mockMvc.perform(get("/api/rfid-keys/user/{userId}", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].rfidUid", is("USER_KEY_1")))
                .andExpect(jsonPath("$[1].rfidUid", is("USER_KEY_2")));
    }

    @Test
    void getRfidKeysByUserId_UserNotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/rfid-keys/user/{userId}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateRfidKey_Success() throws Exception {
        RfidKey rfidKey = RfidKey.builder().rfidUid("OLD_UID").isActive(true).user(testUser).build();
        rfidKey = rfidKeyRepository.save(rfidKey);

        RfidKeyRequestDto updateDto = RfidKeyRequestDto.builder()
                .rfidUid("UPDATED_UID")
                .isActive(false)
                .userId(anotherUser.getId())
                .build();

        mockMvc.perform(put("/api/rfid-keys/{id}", rfidKey.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rfidUid", is("UPDATED_UID")))
                .andExpect(jsonPath("$.isActive", is(false)))
                .andExpect(jsonPath("$.user.id", is(anotherUser.getId())));
    }

    @Test
    void updateRfidKey_NotFound() throws Exception {
        RfidKeyRequestDto updateDto = RfidKeyRequestDto.builder()
                .rfidUid("NON_EXISTENT_UPDATE")
                .isActive(true)
                .userId(testUser.getId())
                .build();

        mockMvc.perform(put("/api/rfid-keys/{id}", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateRfidKey_NewRfidUidAlreadyExists_ReturnsConflict() throws Exception {
        rfidKeyRepository.save(RfidKey.builder().rfidUid("UID_A").isActive(true).user(testUser).build());
        RfidKey rfidKeyToUpdate = RfidKey.builder().rfidUid("UID_B").isActive(true).user(testUser).build();
        rfidKeyToUpdate = rfidKeyRepository.save(rfidKeyToUpdate);

        RfidKeyRequestDto updateDto = RfidKeyRequestDto.builder()
                .rfidUid("UID_A")
                .isActive(true)
                .userId(testUser.getId())
                .build();

        mockMvc.perform(put("/api/rfid-keys/{id}", rfidKeyToUpdate.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));
    }

    @Test
    void updateRfidKey_NewUserNotFound_ReturnsNotFound() throws Exception {
        RfidKey rfidKey = RfidKey.builder().rfidUid("VALID_UID").isActive(true).user(testUser).build();
        rfidKey = rfidKeyRepository.save(rfidKey);

        RfidKeyRequestDto updateDto = RfidKeyRequestDto.builder()
                .rfidUid("VALID_UID")
                .isActive(true)
                .userId(9999)
                .build();

        mockMvc.perform(put("/api/rfid-keys/{id}", rfidKey.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void deleteRfidKey_Success() throws Exception {
        RfidKey rfidKey = RfidKey.builder().rfidUid("DELETE_ME_KEY").isActive(true).user(testUser).build();
        rfidKey = rfidKeyRepository.save(rfidKey);

        mockMvc.perform(delete("/api/rfid-keys/{id}", rfidKey.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/rfid-keys/{id}", rfidKey.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteRfidKey_NotFound() throws Exception {
        mockMvc.perform(delete("/api/rfid-keys/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }
}
