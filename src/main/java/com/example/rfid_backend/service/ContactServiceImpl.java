package com.example.rfid_backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper; 
import org.springframework.stereotype.Service;

import com.example.rfid_backend.dto.ContactRequestDto;
import com.example.rfid_backend.dto.ContactResponseDto;
import com.example.rfid_backend.exception.ContactNotFoundException;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.interfaces.ContactService;
import com.example.rfid_backend.model.Contact;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.ContactRepository;
import com.example.rfid_backend.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper; 

    @Override
    @Transactional
    public ContactResponseDto createContact(Integer userId, ContactRequestDto requestDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        Contact contact = modelMapper.map(requestDto, Contact.class);
        contact.setUser(user); 

        Contact saved = contactRepository.save(contact);
        return convertToContactResponseDto(saved);
    }

    @Override
    public ContactResponseDto getContactById(Integer id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));
        return convertToContactResponseDto(contact);
    }

    @Override
    public List<ContactResponseDto> getContactsByUserId(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        return user.getContacts().stream()
                .map(this::convertToContactResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ContactResponseDto updateContact(Integer id, ContactRequestDto requestDto) {
        Contact existing = contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));

        // Обновляем только разрешённые поля
        existing.setType(requestDto.getType());
        existing.setValue(requestDto.getValue());
        // добавьте сюда другие поля, которые можно менять, НИКОГДА не меняйте id и user

        Contact updated = contactRepository.save(existing);
        return convertToContactResponseDto(updated);
    }

    @Override
    @Transactional
    public void deleteContact(Integer id) {
        if (!contactRepository.existsById(id)) {
            throw new ContactNotFoundException(id);
        }
        contactRepository.deleteById(id);
    }

    private ContactResponseDto convertToContactResponseDto(Contact contact) {
        return modelMapper.map(contact, ContactResponseDto.class);
    }
}
