package com.example.rfid_backend.interfaces;

import java.util.List;

import com.example.rfid_backend.dto.ContactRequestDto;
import com.example.rfid_backend.dto.ContactResponseDto;

public interface ContactService {

    ContactResponseDto createContact(Integer userId, ContactRequestDto requestDto);

    ContactResponseDto getContactById(Integer id);

    List<ContactResponseDto> getContactsByUserId(Integer userId);

    ContactResponseDto updateContact(Integer id, ContactRequestDto requestDto);

    void deleteContact(Integer id);
}