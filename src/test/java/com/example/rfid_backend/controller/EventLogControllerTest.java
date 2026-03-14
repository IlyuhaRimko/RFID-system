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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status; // Импорт для print()
import org.springframework.transaction.annotation.Transactional;

import com.example.rfid_backend.dto.EventLogRequestDto;
import com.example.rfid_backend.model.EventLog;
import com.example.rfid_backend.model.RfidKey;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.EventLogRepository;
import com.example.rfid_backend.repository.RfidKeyRepository;
import com.example.rfid_backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class EventLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RfidKeyRepository rfidKeyRepository;
    @Autowired
    private EventLogRepository eventLogRepository;

    private User testUser;
    private RfidKey testRfidKey;
    private User anotherUser;
    private RfidKey anotherRfidKey;

    @BeforeEach
    void setUp() {
        eventLogRepository.deleteAll();
        rfidKeyRepository.deleteAll();
        userRepository.deleteAll();

        testUser = User.builder().firstName("Test").lastName("User").isActive(true).build();
        testUser = userRepository.save(testUser);

        anotherUser = User.builder().firstName("Another").lastName("User").isActive(true).build();
        anotherUser = userRepository.save(anotherUser);

        testRfidKey = RfidKey.builder().rfidUid("KEY123").isActive(true).user(testUser).build();
        testRfidKey = rfidKeyRepository.save(testRfidKey);

        anotherRfidKey = RfidKey.builder().rfidUid("KEY456").isActive(true).user(anotherUser).build();
        anotherRfidKey = rfidKeyRepository.save(anotherRfidKey);
    }

    @Test
    void createEventLog_Success_WithUser() throws Exception {
        EventLogRequestDto requestDto = EventLogRequestDto.builder()
                .type("ACCESS_GRANTED")
                .eventStatus("SUCCESS")
                .rfidKeyId(testRfidKey.getId())
                .userId(testUser.getId())
                .build();

        mockMvc.perform(post("/api/event-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print()) 
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type", is("ACCESS_GRANTED")))
                .andExpect(jsonPath("$.eventStatus", is("SUCCESS")))
                .andExpect(jsonPath("$.rfidKeyId", is(testRfidKey.getId())))
                .andExpect(jsonPath("$.userId", is(testUser.getId())));
    }

    @Test
    void createEventLog_Success_WithoutUser() throws Exception {
        EventLogRequestDto requestDto = EventLogRequestDto.builder()
                .type("SYSTEM_ERROR")
                .eventStatus("INFO")
                .rfidKeyId(testRfidKey.getId())
                .userId(null)
                .build();

        mockMvc.perform(post("/api/event-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print()) 
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type", is("SYSTEM_ERROR")))
                .andExpect(jsonPath("$.eventStatus", is("INFO")))
                .andExpect(jsonPath("$.rfidKeyId", is(testRfidKey.getId())))
                .andExpect(jsonPath("$.userId").doesNotExist());
    }

    @Test
    void createEventLog_RfidKeyNotFound_ReturnsNotFound() throws Exception {
        EventLogRequestDto requestDto = EventLogRequestDto.builder()
                .type("ACCESS_DENIED")
                .eventStatus("FAILURE")
                .rfidKeyId(9999)
                .userId(testUser.getId())
                .build();

        mockMvc.perform(post("/api/event-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print()) 
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void createEventLog_UserNotFound_ReturnsNotFound() throws Exception {
        EventLogRequestDto requestDto = EventLogRequestDto.builder()
                .type("ACCESS_DENIED")
                .eventStatus("FAILURE")
                .rfidKeyId(testRfidKey.getId())
                .userId(9999)
                .build();

        mockMvc.perform(post("/api/event-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print()) 
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getEventLogById_Success() throws Exception {
        EventLog eventLog = EventLog.builder().type("TEST").eventStatus("INFO").rfidKey(testRfidKey).user(testUser).build();
        eventLog = eventLogRepository.save(eventLog);

        mockMvc.perform(get("/api/event-logs/{id}", eventLog.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(eventLog.getId())))
                .andExpect(jsonPath("$.type", is("TEST")))
                .andExpect(jsonPath("$.rfidKeyId", is(testRfidKey.getId())))
                .andExpect(jsonPath("$.userId", is(testUser.getId())));
    }

    @Test
    void getEventLogById_NotFound() throws Exception {
        mockMvc.perform(get("/api/event-logs/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getAllEventLogs_Success() throws Exception {
        eventLogRepository.save(EventLog.builder().type("LOG1").eventStatus("SUCCESS").rfidKey(testRfidKey).user(testUser).build());
        eventLogRepository.save(EventLog.builder().type("LOG2").eventStatus("FAILURE").rfidKey(anotherRfidKey).user(anotherUser).build());

        mockMvc.perform(get("/api/event-logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type", is("LOG1")))
                .andExpect(jsonPath("$[1].type", is("LOG2")));
    }

    @Test
    void getEventLogsByRfidKeyId_Success() throws Exception {
        eventLogRepository.save(EventLog.builder().type("KEY_LOG1").eventStatus("SUCCESS").rfidKey(testRfidKey).user(testUser).build());
        eventLogRepository.save(EventLog.builder().type("KEY_LOG2").eventStatus("FAILURE").rfidKey(testRfidKey).user(testUser).build());
        eventLogRepository.save(EventLog.builder().type("OTHER_KEY_LOG").eventStatus("INFO").rfidKey(anotherRfidKey).user(anotherUser).build());

        mockMvc.perform(get("/api/event-logs/rfid-key/{rfidKeyId}", testRfidKey.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type", is("KEY_LOG1")))
                .andExpect(jsonPath("$[1].type", is("KEY_LOG2")));
    }

    @Test
    void getEventLogsByRfidKeyId_RfidKeyNotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/event-logs/rfid-key/{rfidKeyId}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getEventLogsByUserId_Success() throws Exception {
        eventLogRepository.save(EventLog.builder().type("USER_LOG1").eventStatus("SUCCESS").rfidKey(testRfidKey).user(testUser).build());
        eventLogRepository.save(EventLog.builder().type("USER_LOG2").eventStatus("FAILURE").rfidKey(testRfidKey).user(testUser).build());
        eventLogRepository.save(EventLog.builder().type("OTHER_USER_LOG").eventStatus("INFO").rfidKey(anotherRfidKey).user(anotherUser).build());

        mockMvc.perform(get("/api/event-logs/user/{userId}", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type", is("USER_LOG1")))
                .andExpect(jsonPath("$[1].type", is("USER_LOG2")));
    }

    @Test
    void getEventLogsByUserId_UserNotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/event-logs/user/{userId}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateEventLog_Success() throws Exception {
        EventLog eventLog = EventLog.builder().type("OLD_TYPE").eventStatus("OLD_STATUS").rfidKey(testRfidKey).user(testUser).build();
        eventLog = eventLogRepository.save(eventLog);

        EventLogRequestDto updateDto = EventLogRequestDto.builder()
                .type("UPDATED_TYPE")
                .eventStatus("UPDATED_STATUS")
                .rfidKeyId(anotherRfidKey.getId())
                .userId(anotherUser.getId())
                .build();

        mockMvc.perform(put("/api/event-logs/{id}", eventLog.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type", is("UPDATED_TYPE")))
                .andExpect(jsonPath("$.eventStatus", is("UPDATED_STATUS")))
                .andExpect(jsonPath("$.rfidKeyId", is(anotherRfidKey.getId())))
                .andExpect(jsonPath("$.userId", is(anotherUser.getId())));
    }

    @Test
    void updateEventLog_NotFound() throws Exception {
        EventLogRequestDto updateDto = EventLogRequestDto.builder()
                .type("NON_EXISTENT")
                .eventStatus("INFO")
                .rfidKeyId(testRfidKey.getId())
                .userId(testUser.getId())
                .build();

        mockMvc.perform(put("/api/event-logs/{id}", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateEventLog_RfidKeyNotFound_ReturnsNotFound() throws Exception {
        EventLog eventLog = EventLog.builder().type("TEST").eventStatus("INFO").rfidKey(testRfidKey).user(testUser).build();
        eventLog = eventLogRepository.save(eventLog);

        EventLogRequestDto updateDto = EventLogRequestDto.builder()
                .type("UPDATED")
                .eventStatus("SUCCESS")
                .rfidKeyId(9999)
                .userId(testUser.getId())
                .build();

        mockMvc.perform(put("/api/event-logs/{id}", eventLog.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateEventLog_UserNotFound_ReturnsNotFound() throws Exception {
        EventLog eventLog = EventLog.builder().type("TEST").eventStatus("INFO").rfidKey(testRfidKey).user(testUser).build();
        eventLog = eventLogRepository.save(eventLog);

        EventLogRequestDto updateDto = EventLogRequestDto.builder()
                .type("UPDATED")
                .eventStatus("SUCCESS")
                .rfidKeyId(testRfidKey.getId())
                .userId(9999)
                .build();

        mockMvc.perform(put("/api/event-logs/{id}", eventLog.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void deleteEventLog_Success() throws Exception {
        EventLog eventLog = EventLog.builder().type("DELETE_ME").eventStatus("INFO").rfidKey(testRfidKey).user(testUser).build();
        eventLog = eventLogRepository.save(eventLog);

        mockMvc.perform(delete("/api/event-logs/{id}", eventLog.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/event-logs/{id}", eventLog.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEventLog_NotFound() throws Exception {
        mockMvc.perform(delete("/api/event-logs/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }
}
