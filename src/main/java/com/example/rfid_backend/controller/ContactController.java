package com.example.rfid_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.rfid_backend.dto.ContactRequestDto;
import com.example.rfid_backend.dto.ContactResponseDto;
import com.example.rfid_backend.interfaces.ContactService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @PostMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.CREATED) 
    public ContactResponseDto createContactForUser(@PathVariable Integer userId, @Valid @RequestBody ContactRequestDto requestDto) {
        return contactService.createContact(userId, requestDto);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK) 
    public ContactResponseDto getContactById(@PathVariable Integer id) {
        return contactService.getContactById(id);
    }

    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public List<ContactResponseDto> getContactsByUserId(@PathVariable Integer userId) {
        return contactService.getContactsByUserId(userId);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ContactResponseDto updateContact(@PathVariable Integer id, @Valid @RequestBody ContactRequestDto requestDto) {
        return contactService.updateContact(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteContact(@PathVariable Integer id) {
        contactService.deleteContact(id);
    }
}
