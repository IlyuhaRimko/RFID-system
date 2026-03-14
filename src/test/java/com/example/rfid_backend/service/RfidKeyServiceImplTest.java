package com.example.rfid_backend.service;

import java.time.LocalDateTime;
import java.util.Arrays;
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
import static org.mockito.ArgumentMatchers.anyString;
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

import com.example.rfid_backend.dto.RfidKeyRequestDto;
import com.example.rfid_backend.dto.RfidKeyResponseDto;
import com.example.rfid_backend.dto.UserResponseDto; 
import com.example.rfid_backend.exception.RfidKeyNotFoundException;
import com.example.rfid_backend.exception.RfidUidAlreadyExistsException;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.model.RfidKey;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.RfidKeyRepository;
import com.example.rfid_backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class RfidKeyServiceImplTest {

    @Mock
    private RfidKeyRepository rfidKeyRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private RfidKeyServiceImpl rfidKeyService;

    private User user;
    private UserResponseDto userResponseDto; 
    private RfidKey rfidKey;
    private RfidKeyRequestDto rfidKeyRequestDto;
    private RfidKeyResponseDto rfidKeyResponseDto;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1)
                .firstName("John")
                .lastName("Doe")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        userResponseDto = UserResponseDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();

        rfidKey = RfidKey.builder()
                .id(10)
                .rfidUid("ABCDEF123456")
                .isActive(true)
                .assignedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .user(user)
                .build();

        rfidKeyRequestDto = RfidKeyRequestDto.builder()
                .rfidUid("NEWKEY7890")
                .isActive(true)
                .userId(user.getId())
                .build();

        rfidKeyResponseDto = RfidKeyResponseDto.builder()
                .id(10)
                .rfidUid("ABCDEF123456")
                .isActive(true)
                .assignedAt(rfidKey.getAssignedAt())
                .createdAt(rfidKey.getCreatedAt())
                .updatedAt(rfidKey.getUpdatedAt())
                .user(userResponseDto) 
                .build();
    }

    @Test
    void createRfidKey_Success() {
        when(rfidKeyRepository.findByRfidUid(anyString())).thenReturn(Optional.empty());
        when(userRepository.findById(anyInt())).thenReturn(Optional.of(user));
        when(modelMapper.map(any(RfidKeyRequestDto.class), eq(RfidKey.class))).thenReturn(rfidKey);
        when(rfidKeyRepository.save(any(RfidKey.class))).thenReturn(rfidKey);
        when(modelMapper.map(any(RfidKey.class), eq(RfidKeyResponseDto.class))).thenReturn(rfidKeyResponseDto);


        RfidKeyResponseDto result = rfidKeyService.createRfidKey(rfidKeyRequestDto);

        assertNotNull(result);
        assertEquals(rfidKeyResponseDto.getRfidUid(), result.getRfidUid());
        assertEquals(rfidKeyResponseDto.getUser().getId(), result.getUser().getId());
        verify(rfidKeyRepository, times(1)).findByRfidUid(anyString());
        verify(userRepository, times(1)).findById(anyInt());
        verify(modelMapper, times(1)).map(any(RfidKeyRequestDto.class), eq(RfidKey.class));
        verify(rfidKeyRepository, times(1)).save(any(RfidKey.class));
        verify(modelMapper, times(1)).map(any(RfidKey.class), eq(RfidKeyResponseDto.class));
    }

    @Test
    void createRfidKey_RfidUidAlreadyExists_ThrowsConflict() {
        when(rfidKeyRepository.findByRfidUid(anyString())).thenReturn(Optional.of(rfidKey));

        RfidUidAlreadyExistsException exception = assertThrows(RfidUidAlreadyExistsException.class,
                () -> rfidKeyService.createRfidKey(rfidKeyRequestDto));

        assertEquals("RFID UID уже существует: " + rfidKeyRequestDto.getRfidUid(), exception.getMessage());
        verify(rfidKeyRepository, never()).save(any(RfidKey.class));
        verify(modelMapper, never()).map(any(), any());
    }

    @Test
    void createRfidKey_UserNotFound_ThrowsNotFound() {
        when(rfidKeyRepository.findByRfidUid(anyString())).thenReturn(Optional.empty());
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> rfidKeyService.createRfidKey(rfidKeyRequestDto));

        assertEquals("Пользователь не найден с ID: " + rfidKeyRequestDto.getUserId(), exception.getMessage());
        verify(rfidKeyRepository, never()).save(any(RfidKey.class));
        verify(modelMapper, never()).map(any(), any());
    }

    @Test
    void getRfidKeyById_Success() {
        when(rfidKeyRepository.findById(rfidKey.getId())).thenReturn(Optional.of(rfidKey));
        when(modelMapper.map(any(RfidKey.class), eq(RfidKeyResponseDto.class))).thenReturn(rfidKeyResponseDto);

        RfidKeyResponseDto result = rfidKeyService.getRfidKeyById(rfidKey.getId());

        assertNotNull(result);
        assertEquals(rfidKeyResponseDto.getId(), result.getId());
        assertEquals(rfidKeyResponseDto.getRfidUid(), result.getRfidUid());
        verify(rfidKeyRepository, times(1)).findById(rfidKey.getId());
        verify(modelMapper, times(1)).map(any(RfidKey.class), eq(RfidKeyResponseDto.class));
    }

    @Test
    void getRfidKeyById_NotFound_ThrowsNotFound() {
        when(rfidKeyRepository.findById(anyInt())).thenReturn(Optional.empty());

        RfidKeyNotFoundException exception = assertThrows(RfidKeyNotFoundException.class,
                () -> rfidKeyService.getRfidKeyById(999));

        assertEquals("RFID-ключ не найден с ID: 999", exception.getMessage());
        verify(modelMapper, never()).map(any(), any());
    }

    @Test
    void getAllRfidKeys_Success() {
        List<RfidKey> rfidKeys = Arrays.asList(rfidKey);
        List<RfidKeyResponseDto> rfidKeyResponseDtos = Arrays.asList(rfidKeyResponseDto);

        when(rfidKeyRepository.findAll()).thenReturn(rfidKeys);
        when(modelMapper.map(rfidKey, RfidKeyResponseDto.class)).thenReturn(rfidKeyResponseDto);


        List<RfidKeyResponseDto> result = rfidKeyService.getAllRfidKeys();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(rfidKeyResponseDto.getId(), result.get(0).getId());
        verify(rfidKeyRepository, times(1)).findAll();
        verify(modelMapper, times(rfidKeys.size())).map(any(RfidKey.class), eq(RfidKeyResponseDto.class));
    }

    @Test
    void getRfidKeysByUserId_Success() {
        List<RfidKey> rfidKeys = Arrays.asList(rfidKey);
        List<RfidKeyResponseDto> rfidKeyResponseDtos = Arrays.asList(rfidKeyResponseDto);

        when(userRepository.existsById(user.getId())).thenReturn(true);
        when(rfidKeyRepository.findByUserId(user.getId())).thenReturn(rfidKeys);
        when(modelMapper.map(rfidKey, RfidKeyResponseDto.class)).thenReturn(rfidKeyResponseDto);


        List<RfidKeyResponseDto> result = rfidKeyService.getRfidKeysByUserId(user.getId());

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(rfidKeyResponseDto.getId(), result.get(0).getId());
        verify(userRepository, times(1)).existsById(user.getId());
        verify(rfidKeyRepository, times(1)).findByUserId(user.getId());
        verify(modelMapper, times(rfidKeys.size())).map(any(RfidKey.class), eq(RfidKeyResponseDto.class));
    }

    @Test
    void getRfidKeysByUserId_UserNotFound_ThrowsNotFound() {
        when(userRepository.existsById(anyInt())).thenReturn(false);

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> rfidKeyService.getRfidKeysByUserId(999));

        assertEquals("Пользователь не найден с ID: 999", exception.getMessage());
        verify(rfidKeyRepository, never()).findByUserId(anyInt());
        verify(modelMapper, never()).map(any(), any());
    }

    @Test
    void updateRfidKey_Success_SameUser() {
        RfidKeyRequestDto updateRequest = RfidKeyRequestDto.builder()
                .rfidUid("UPDATED_UID")
                .isActive(false)
                .userId(user.getId())
                .build();

        RfidKey updatedRfidKey = RfidKey.builder()
                .id(rfidKey.getId())
                .rfidUid("UPDATED_UID")
                .isActive(false)
                .assignedAt(rfidKey.getAssignedAt())
                .createdAt(rfidKey.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .user(user)
                .build();

        RfidKeyResponseDto updatedResponseDto = RfidKeyResponseDto.builder()
                .id(rfidKey.getId())
                .rfidUid("UPDATED_UID")
                .isActive(false)
                .assignedAt(rfidKey.getAssignedAt())
                .createdAt(rfidKey.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .user(userResponseDto)
                .build();

        when(rfidKeyRepository.findById(rfidKey.getId())).thenReturn(Optional.of(rfidKey));
        when(rfidKeyRepository.findByRfidUid("UPDATED_UID")).thenReturn(Optional.empty());
        doAnswer(invocation -> {
            RfidKeyRequestDto source = invocation.getArgument(0);
            RfidKey destination = invocation.getArgument(1);
            destination.setRfidUid(source.getRfidUid());
            destination.setIsActive(source.getIsActive());
            return null;
        }).when(modelMapper).map(eq(updateRequest), any(RfidKey.class));

        when(rfidKeyRepository.save(any(RfidKey.class))).thenReturn(updatedRfidKey);
        when(modelMapper.map(any(RfidKey.class), eq(RfidKeyResponseDto.class))).thenReturn(updatedResponseDto);

        RfidKeyResponseDto result = rfidKeyService.updateRfidKey(rfidKey.getId(), updateRequest);

        assertNotNull(result);
        assertEquals(updateRequest.getRfidUid(), result.getRfidUid());
        assertEquals(updateRequest.getIsActive(), result.getIsActive());
        assertEquals(updateRequest.getUserId(), result.getUser().getId());
        verify(rfidKeyRepository, times(1)).findById(rfidKey.getId());
        verify(rfidKeyRepository, times(1)).findByRfidUid("UPDATED_UID");
        verify(userRepository, never()).findById(anyInt());
        verify(modelMapper, times(1)).map(eq(updateRequest), any(RfidKey.class));
        verify(rfidKeyRepository, times(1)).save(any(RfidKey.class));
        verify(modelMapper, times(1)).map(any(RfidKey.class), eq(RfidKeyResponseDto.class));
    }

    @Test
    void updateRfidKey_Success_ChangeUser() {
        User newUser = User.builder().id(2).firstName("Jane").lastName("Smith").build();
        UserResponseDto newUserResponseDto = UserResponseDto.builder() 
                .id(newUser.getId())
                .firstName(newUser.getFirstName())
                .lastName(newUser.getLastName())
                .build();

        RfidKeyRequestDto updateRequest = RfidKeyRequestDto.builder()
                .rfidUid(rfidKey.getRfidUid())
                .isActive(true)
                .userId(newUser.getId())
                .build();

        RfidKey updatedRfidKey = RfidKey.builder()
                .id(rfidKey.getId())
                .rfidUid(rfidKey.getRfidUid())
                .isActive(true)
                .assignedAt(rfidKey.getAssignedAt())
                .createdAt(rfidKey.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .user(newUser)
                .build();

        RfidKeyResponseDto updatedResponseDto = RfidKeyResponseDto.builder()
                .id(rfidKey.getId())
                .rfidUid(rfidKey.getRfidUid())
                .isActive(true)
                .assignedAt(rfidKey.getAssignedAt())
                .createdAt(rfidKey.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .user(newUserResponseDto) 
                .build();

        when(rfidKeyRepository.findById(rfidKey.getId())).thenReturn(Optional.of(rfidKey));
        when(userRepository.findById(newUser.getId())).thenReturn(Optional.of(newUser));
        doAnswer(invocation -> {
            RfidKeyRequestDto source = invocation.getArgument(0);
            RfidKey destination = invocation.getArgument(1);
            destination.setRfidUid(source.getRfidUid());
            destination.setIsActive(source.getIsActive());
            return null;
        }).when(modelMapper).map(eq(updateRequest), any(RfidKey.class));

        when(rfidKeyRepository.save(any(RfidKey.class))).thenReturn(updatedRfidKey);
        when(modelMapper.map(any(RfidKey.class), eq(RfidKeyResponseDto.class))).thenReturn(updatedResponseDto);

        RfidKeyResponseDto result = rfidKeyService.updateRfidKey(rfidKey.getId(), updateRequest);

        assertNotNull(result);
        assertEquals(updateRequest.getUserId(), result.getUser().getId());
        verify(rfidKeyRepository, times(1)).findById(rfidKey.getId());
        verify(userRepository, times(1)).findById(newUser.getId());
        verify(modelMapper, times(1)).map(eq(updateRequest), any(RfidKey.class));
        verify(rfidKeyRepository, times(1)).save(any(RfidKey.class));
        verify(modelMapper, times(1)).map(any(RfidKey.class), eq(RfidKeyResponseDto.class));
    }

    @Test
    void updateRfidKey_NotFound_ThrowsNotFound() {
        when(rfidKeyRepository.findById(anyInt())).thenReturn(Optional.empty());

        RfidKeyNotFoundException exception = assertThrows(RfidKeyNotFoundException.class,
                () -> rfidKeyService.updateRfidKey(999, rfidKeyRequestDto));

        assertEquals("RFID-ключ не найден с ID: 999", exception.getMessage());
        verify(modelMapper, never()).map(any(), any());
        verify(userRepository, never()).findById(anyInt());
        verify(rfidKeyRepository, never()).findByRfidUid(anyString());
        verify(rfidKeyRepository, never()).save(any(RfidKey.class));
    }

    @Test
    void updateRfidKey_NewRfidUidAlreadyExists_ThrowsConflict() {
        RfidKey existingOtherKey = RfidKey.builder().id(11).rfidUid("NEWKEY7890").user(user).build();
        RfidKeyRequestDto updateRequest = RfidKeyRequestDto.builder()
                .rfidUid("NEWKEY7890")
                .isActive(true)
                .userId(user.getId())
                .build();

        when(rfidKeyRepository.findById(rfidKey.getId())).thenReturn(Optional.of(rfidKey));
        when(rfidKeyRepository.findByRfidUid("NEWKEY7890")).thenReturn(Optional.of(existingOtherKey));

        RfidUidAlreadyExistsException exception = assertThrows(RfidUidAlreadyExistsException.class,
                () -> rfidKeyService.updateRfidKey(rfidKey.getId(), updateRequest));

        assertEquals("Новый RFID UID уже существует: NEWKEY7890", exception.getMessage());
        verify(rfidKeyRepository, never()).save(any(RfidKey.class));
        verify(modelMapper, never()).map(any(), any());
    }

    @Test
    void updateRfidKey_NewUserNotFound_ThrowsNotFound() {
        RfidKeyRequestDto updateRequest = RfidKeyRequestDto.builder()
                .rfidUid(rfidKey.getRfidUid())
                .isActive(true)
                .userId(999)
                .build();

        when(rfidKeyRepository.findById(rfidKey.getId())).thenReturn(Optional.of(rfidKey));
        when(userRepository.findById(999)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> rfidKeyService.updateRfidKey(rfidKey.getId(), updateRequest));

        assertEquals("Пользователь не найден с ID: 999", exception.getMessage());
        verify(rfidKeyRepository, never()).save(any(RfidKey.class));
        verify(modelMapper, never()).map(any(), any());
    }

    @Test
    void deleteRfidKey_Success() {
        when(rfidKeyRepository.existsById(rfidKey.getId())).thenReturn(true);
        doNothing().when(rfidKeyRepository).deleteById(rfidKey.getId());

        rfidKeyService.deleteRfidKey(rfidKey.getId());

        verify(rfidKeyRepository, times(1)).existsById(rfidKey.getId());
        verify(rfidKeyRepository, times(1)).deleteById(rfidKey.getId());
    }

    @Test
    void deleteRfidKey_NotFound_ThrowsNotFound() {
        when(rfidKeyRepository.existsById(anyInt())).thenReturn(false);

        RfidKeyNotFoundException exception = assertThrows(RfidKeyNotFoundException.class,
                () -> rfidKeyService.deleteRfidKey(999));

        assertEquals("RFID-ключ не найден с ID: 999", exception.getMessage());
        verify(rfidKeyRepository, never()).delete(any(RfidKey.class));
    }
}
