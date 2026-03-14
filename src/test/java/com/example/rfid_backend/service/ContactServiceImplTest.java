package com.example.rfid_backend.service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper; 

import com.example.rfid_backend.dto.ContactRequestDto;
import com.example.rfid_backend.dto.ContactResponseDto;
import com.example.rfid_backend.exception.ContactNotFoundException;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.model.Contact;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.ContactRepository;
import com.example.rfid_backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class ContactServiceImplTest {

    @Mock
    private ContactRepository contactRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ContactServiceImpl contactService;

    private User user;
    private Contact contact;
    private ContactRequestDto contactRequestDto;
    private ContactResponseDto contactResponseDto; 

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1)
                .firstName("John")
                .lastName("Doe")
                .build();

        contact = Contact.builder()
                .id(101)
                .type("EMAIL")
                .value("john.doe@example.com")
                .user(user)
                .build();
        user.setContacts(new HashSet<>(Collections.singletonList(contact)));

        contactRequestDto = ContactRequestDto.builder()
                .type("PHONE")
                .value("123-456-7890")
                .build();

        contactResponseDto = ContactResponseDto.builder()
                .id(101)
                .type("EMAIL")
                .value("john.doe@example.com")
                .build();
    }

    @Test
    void createContact_Success() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(modelMapper.map(any(ContactRequestDto.class), eq(Contact.class))).thenReturn(contact);
        when(contactRepository.save(any(Contact.class))).thenReturn(contact);
        when(modelMapper.map(any(Contact.class), eq(ContactResponseDto.class))).thenReturn(contactResponseDto);


        ContactResponseDto result = contactService.createContact(user.getId(), contactRequestDto);

        assertNotNull(result);
        assertEquals(contactResponseDto.getType(), result.getType());
        assertEquals(contactResponseDto.getValue(), result.getValue());
        verify(userRepository, times(1)).findById(user.getId());
        verify(modelMapper, times(1)).map(any(ContactRequestDto.class), eq(Contact.class));
        verify(contactRepository, times(1)).save(any(Contact.class));
        verify(modelMapper, times(1)).map(any(Contact.class), eq(ContactResponseDto.class));
    }

    @Test
    void createContact_UserNotFound_ThrowsNotFound() {
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> contactService.createContact(999, contactRequestDto));

        assertEquals("Пользователь не найден с ID: 999", exception.getMessage());
        verify(contactRepository, never()).save(any(Contact.class));
    }

    @Test
    void getContactById_Success() {
        when(contactRepository.findById(contact.getId())).thenReturn(Optional.of(contact));
        when(modelMapper.map(any(Contact.class), eq(ContactResponseDto.class))).thenReturn(contactResponseDto);

        ContactResponseDto result = contactService.getContactById(contact.getId());

        assertNotNull(result);
        assertEquals(contactResponseDto.getId(), result.getId());
        assertEquals(contactResponseDto.getType(), result.getType());
        verify(contactRepository, times(1)).findById(contact.getId());
        verify(modelMapper, times(1)).map(any(Contact.class), eq(ContactResponseDto.class));
    }

    @Test
    void getContactById_NotFound_ThrowsNotFound() {
        when(contactRepository.findById(anyInt())).thenReturn(Optional.empty());

        ContactNotFoundException exception = assertThrows(ContactNotFoundException.class,
                () -> contactService.getContactById(999));

        assertEquals("Контакт не найден с ID: 999", exception.getMessage());
    }

    @Test
    void getContactsByUserId_Success() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(modelMapper.map(any(Contact.class), eq(ContactResponseDto.class))).thenReturn(contactResponseDto);

        List<ContactResponseDto> result = contactService.getContactsByUserId(user.getId());

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(contactResponseDto.getId(), result.get(0).getId());
        verify(userRepository, times(1)).findById(user.getId());
        verify(modelMapper, times(user.getContacts().size())).map(any(Contact.class), eq(ContactResponseDto.class));
    }

    @Test
    void getContactsByUserId_UserNotFound_ThrowsNotFound() {
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> contactService.getContactsByUserId(999));

        assertEquals("Пользователь не найден с ID: 999", exception.getMessage());
    }

    @Test
    void updateContact_Success() {
        ContactRequestDto updateRequest = ContactRequestDto.builder().type("ADDRESS").value("123 Main St").build();
        Contact updatedContact = Contact.builder().id(contact.getId()).type("ADDRESS").value("123 Main St").user(user).build();
        ContactResponseDto updatedResponseDto = ContactResponseDto.builder().id(contact.getId()).type("ADDRESS").value("123 Main St").build();

        when(contactRepository.findById(contact.getId())).thenReturn(Optional.of(contact));
        doAnswer(invocation -> {
            ContactRequestDto source = invocation.getArgument(0);
            Contact destination = invocation.getArgument(1);
            destination.setType(source.getType());
            destination.setValue(source.getValue());
            return null; 
        }).when(modelMapper).map(eq(updateRequest), any(Contact.class));

        when(contactRepository.save(any(Contact.class))).thenReturn(updatedContact);
        when(modelMapper.map(any(Contact.class), eq(ContactResponseDto.class))).thenReturn(updatedResponseDto);

        ContactResponseDto result = contactService.updateContact(contact.getId(), updateRequest);

        assertNotNull(result);
        assertEquals(updateRequest.getType(), result.getType());
        assertEquals(updateRequest.getValue(), result.getValue());
        verify(contactRepository, times(1)).findById(contact.getId());
        verify(modelMapper, times(1)).map(eq(updateRequest), any(Contact.class));
        verify(contactRepository, times(1)).save(any(Contact.class));
        verify(modelMapper, times(1)).map(any(Contact.class), eq(ContactResponseDto.class));
    }

    @Test
    void updateContact_NotFound_ThrowsNotFound() {
        when(contactRepository.findById(anyInt())).thenReturn(Optional.empty());

        ContactNotFoundException exception = assertThrows(ContactNotFoundException.class,
                () -> contactService.updateContact(999, contactRequestDto));

        assertEquals("Контакт не найден с ID: 999", exception.getMessage());
    }

    @Test
    void deleteContact_Success() {
        when(contactRepository.existsById(contact.getId())).thenReturn(true);
        doNothing().when(contactRepository).deleteById(contact.getId());

        contactService.deleteContact(contact.getId());

        verify(contactRepository, times(1)).existsById(contact.getId());
        verify(contactRepository, times(1)).deleteById(contact.getId());
    }

    @Test
    void deleteContact_NotFound_ThrowsNotFound() {
        when(contactRepository.existsById(anyInt())).thenReturn(false);

        ContactNotFoundException exception = assertThrows(ContactNotFoundException.class,
                () -> contactService.deleteContact(999));

        assertEquals("Контакт не найден с ID: 999", exception.getMessage());
        verify(contactRepository, never()).delete(any(Contact.class)); 
    }
}
