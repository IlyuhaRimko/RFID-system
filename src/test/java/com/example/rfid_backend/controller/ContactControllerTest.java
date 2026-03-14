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

import com.example.rfid_backend.dto.ContactRequestDto;
import com.example.rfid_backend.model.Contact;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.ContactRepository;
import com.example.rfid_backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityManager; 
import jakarta.persistence.PersistenceContext; 

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository; 
    @Autowired 
    private ContactRepository contactRepository; 

    @PersistenceContext 
    private EntityManager entityManager; 

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .firstName("Contact")
                .lastName("Test")
                .isActive(true)
                .build();
        testUser = userRepository.save(testUser);
        testUser = userRepository.findById(testUser.getId()).orElseThrow();
    }

    @Test
    void createContactForUser_Success() throws Exception {
        ContactRequestDto requestDto = ContactRequestDto.builder()
                .type("EMAIL")
                .value("contact@example.com")
                .build();

        mockMvc.perform(post("/api/contacts/user/{userId}", testUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type", is("EMAIL")))
                .andExpect(jsonPath("$.value", is("contact@example.com")));
    }

    @Test
    void createContactForUser_UserNotFound_ReturnsNotFound() throws Exception {
        ContactRequestDto requestDto = ContactRequestDto.builder()
                .type("PHONE")
                .value("12345")
                .build();

        mockMvc.perform(post("/api/contacts/user/{userId}", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getContactById_Success() throws Exception {
        Contact contact = Contact.builder()
                .type("ADDRESS")
                .value("123 Test St")
                .user(testUser)
                .build();
        contact = contactRepository.save(contact);

        mockMvc.perform(get("/api/contacts/{id}", contact.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(contact.getId())))
                .andExpect(jsonPath("$.type", is("ADDRESS")));
    }

    @Test
    void getContactById_NotFound() throws Exception {
        mockMvc.perform(get("/api/contacts/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void getContactsByUserId_Success() throws Exception {
        contactRepository.save(Contact.builder().type("PHONE").value("111").user(testUser).build());
        contactRepository.save(Contact.builder().type("EMAIL").value("222").user(testUser).build());

        entityManager.flush();
        entityManager.clear();

        testUser = userRepository.findById(testUser.getId()).orElseThrow();


        mockMvc.perform(get("/api/contacts/user/{userId}", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getContactsByUserId_UserNotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/contacts/user/{userId}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void updateContact_Success() throws Exception {
        Contact contact = Contact.builder()
                .type("OLD_TYPE")
                .value("OLD_VALUE")
                .user(testUser)
                .build();
        contact = contactRepository.save(contact);

        ContactRequestDto updateDto = ContactRequestDto.builder()
                .type("NEW_TYPE")
                .value("NEW_VALUE")
                .build();

        mockMvc.perform(put("/api/contacts/{id}", contact.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type", is("NEW_TYPE")))
                .andExpect(jsonPath("$.value", is("NEW_VALUE")));
    }

    @Test
    void updateContact_NotFound() throws Exception {
        ContactRequestDto updateDto = ContactRequestDto.builder()
                .type("NON_EXISTENT")
                .value("NON_EXISTENT")
                .build();

        mockMvc.perform(put("/api/contacts/{id}", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void deleteContact_Success() throws Exception {
        Contact contact = Contact.builder()
                .type("DELETE_ME")
                .value("TO_BE_DELETED")
                .user(testUser)
                .build();
        contact = contactRepository.save(contact);

        mockMvc.perform(delete("/api/contacts/{id}", contact.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/contacts/{id}", contact.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteContact_NotFound() throws Exception {
        mockMvc.perform(delete("/api/contacts/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }
}
