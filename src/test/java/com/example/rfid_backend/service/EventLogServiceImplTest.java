package com.example.rfid_backend.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import com.example.rfid_backend.dto.EventLogRequestDto;
import com.example.rfid_backend.dto.EventLogResponseDto;
import com.example.rfid_backend.exception.EventLogNotFoundException;
import com.example.rfid_backend.exception.RfidKeyNotFoundException;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.model.EventLog;
import com.example.rfid_backend.model.RfidKey;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.EventLogRepository;
import com.example.rfid_backend.repository.RfidKeyRepository;
import com.example.rfid_backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class EventLogServiceImplTest {

    @Mock
    private EventLogRepository eventLogRepository;
    @Mock
    private RfidKeyRepository rfidKeyRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private EventLogServiceImpl eventLogService;

    private User user;
    private RfidKey rfidKey;
    private EventLog eventLog;
    private EventLogRequestDto eventLogRequestDto;
    private EventLogResponseDto eventLogResponseDto;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1)
                .firstName("John")
                .lastName("Doe")
                .build();

        rfidKey = RfidKey.builder()
                .id(10)
                .rfidUid("ABCDEF123456")
                .user(user)
                .build();

        // EventLog and EventLogResponseDto should reflect valid types and statuses
        eventLog = EventLog.builder()
                .id(100)
                .type("I") // Changed from "ACCESS_GRANTED" to "I"
                .eventTime(LocalDateTime.now())
                .eventStatus("ACCESS_GRANTED") // Changed from "SUCCESS" to "ACCESS_GRANTED"
                .rfidKey(rfidKey)
                .user(user)
                .build();

        // EventLogRequestDto should reflect valid types and statuses
        eventLogRequestDto = EventLogRequestDto.builder()
                .type("I") // Changed from "ACCESS_DENIED" to "I"
                .eventStatus("ACCESS_DENIED") // Changed from "FAILURE" to "ACCESS_DENIED"
                .rfidKeyId(rfidKey.getId())
                .userId(user.getId())
                .build();

        // EventLogResponseDto should reflect valid types and statuses
        eventLogResponseDto = EventLogResponseDto.builder()
                .id(100)
                .type("I") // Changed from "ACCESS_GRANTED" to "I"
                .eventTime(eventLog.getEventTime())
                .eventStatus("ACCESS_GRANTED") // Changed from "SUCCESS" to "ACCESS_GRANTED"
                .rfidKeyId(rfidKey.getId())
                .userId(user.getId())
                .build();
    }

    @Test
    void createEventLog_Success_WithUser() {
        when(rfidKeyRepository.findById(anyInt())).thenReturn(Optional.of(rfidKey));
        when(userRepository.findById(anyInt())).thenReturn(Optional.of(user));
        when(modelMapper.map(any(EventLogRequestDto.class), eq(EventLog.class))).thenReturn(eventLog);
        when(eventLogRepository.save(any(EventLog.class))).thenReturn(eventLog);
        when(modelMapper.map(any(EventLog.class), eq(EventLogResponseDto.class))).thenReturn(eventLogResponseDto);

        EventLogResponseDto result = eventLogService.createEventLog(eventLogRequestDto);

        assertNotNull(result);
        assertEquals(eventLogResponseDto, result);
        verify(rfidKeyRepository, times(1)).findById(anyInt());
        verify(userRepository, times(1)).findById(anyInt());
        verify(modelMapper, times(1)).map(any(EventLogRequestDto.class), eq(EventLog.class));
        verify(eventLogRepository, times(1)).save(any(EventLog.class));
        verify(modelMapper, times(1)).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void createEventLog_Success_WithoutUser() {
        eventLogRequestDto.setUserId(null);
        EventLog eventLogWithoutUser = EventLog.builder()
                .id(101)
                .type("O") // Changed from "KEY_ASSIGNED" to "O"
                .eventTime(LocalDateTime.now())
                .eventStatus("KEY_ASSIGNED") // Changed from "INFO" to "KEY_ASSIGNED"
                .rfidKey(rfidKey)
                .user(null)
                .build();
        EventLogResponseDto eventLogResponseDtoWithoutUser = EventLogResponseDto.builder()
                .id(101)
                .type("O") // Changed from "KEY_ASSIGNED" to "O"
                .eventTime(eventLogWithoutUser.getEventTime())
                .eventStatus("KEY_ASSIGNED") // Changed from "INFO" to "KEY_ASSIGNED"
                .rfidKeyId(rfidKey.getId())
                .userId(null)
                .build();

        when(rfidKeyRepository.findById(anyInt())).thenReturn(Optional.of(rfidKey));
        when(modelMapper.map(any(EventLogRequestDto.class), eq(EventLog.class))).thenReturn(eventLogWithoutUser);
        when(eventLogRepository.save(any(EventLog.class))).thenReturn(eventLogWithoutUser);
        when(modelMapper.map(any(EventLog.class), eq(EventLogResponseDto.class))).thenReturn(eventLogResponseDtoWithoutUser);

        EventLogResponseDto result = eventLogService.createEventLog(eventLogRequestDto);

        assertNotNull(result);
        assertNull(result.getUserId());
        assertEquals(eventLogResponseDtoWithoutUser.getType(), result.getType()); 
        assertEquals(eventLogResponseDtoWithoutUser, result); 
        verify(rfidKeyRepository, times(1)).findById(anyInt());
        verify(userRepository, never()).findById(anyInt());
        verify(modelMapper, times(1)).map(any(EventLogRequestDto.class), eq(EventLog.class));
        verify(eventLogRepository, times(1)).save(any(EventLog.class));
        verify(modelMapper, times(1)).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void createEventLog_RfidKeyNotFound_ThrowsNotFound() {
        when(rfidKeyRepository.findById(anyInt())).thenReturn(Optional.empty());

        RfidKeyNotFoundException exception = assertThrows(RfidKeyNotFoundException.class,
                () -> eventLogService.createEventLog(eventLogRequestDto));

        assertEquals("RFID-ключ не найден с ID: " + eventLogRequestDto.getRfidKeyId(), exception.getMessage());
        verify(eventLogRepository, never()).save(any(EventLog.class));
        verify(modelMapper, never()).map(any(EventLogRequestDto.class), eq(EventLog.class));
    }

    @Test
    void createEventLog_UserNotFound_ThrowsNotFound() {
        when(rfidKeyRepository.findById(anyInt())).thenReturn(Optional.of(rfidKey));
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> eventLogService.createEventLog(eventLogRequestDto));

        assertEquals("Пользователь не найден с ID: " + eventLogRequestDto.getUserId(), exception.getMessage());
        verify(eventLogRepository, never()).save(any(EventLog.class));
        verify(modelMapper, never()).map(any(EventLogRequestDto.class), eq(EventLog.class));
    }

    @Test
    void getEventLogById_Success() {
        when(eventLogRepository.findById(eventLog.getId())).thenReturn(Optional.of(eventLog));
        when(modelMapper.map(any(EventLog.class), eq(EventLogResponseDto.class))).thenReturn(eventLogResponseDto);

        EventLogResponseDto result = eventLogService.getEventLogById(eventLog.getId());

        assertNotNull(result);
        assertEquals(eventLogResponseDto, result); 
        verify(eventLogRepository, times(1)).findById(eventLog.getId());
        verify(modelMapper, times(1)).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void getEventLogById_NotFound_ThrowsNotFound() {
        when(eventLogRepository.findById(anyInt())).thenReturn(Optional.empty());

        EventLogNotFoundException exception = assertThrows(EventLogNotFoundException.class,
                () -> eventLogService.getEventLogById(999));

        assertEquals("Запись журнала событий не найдена с ID: 999", exception.getMessage());
        verify(modelMapper, never()).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void getAllEventLogs_Success() {
        List<EventLog> eventLogs = Arrays.asList(eventLog);

        when(eventLogRepository.findAll()).thenReturn(eventLogs);
        when(modelMapper.map(eventLog, EventLogResponseDto.class)).thenReturn(eventLogResponseDto);

        List<EventLogResponseDto> result = eventLogService.getAllEventLogs();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(eventLogResponseDto, result.get(0)); 
        verify(eventLogRepository, times(1)).findAll();
        verify(modelMapper, times(eventLogs.size())).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void getEventLogsByRfidKeyId_Success() {
        List<EventLog> eventLogs = Arrays.asList(eventLog);

        when(rfidKeyRepository.existsById(rfidKey.getId())).thenReturn(true);
        when(eventLogRepository.findByRfidKeyId(rfidKey.getId())).thenReturn(eventLogs);
        when(modelMapper.map(eventLog, EventLogResponseDto.class)).thenReturn(eventLogResponseDto);

        List<EventLogResponseDto> result = eventLogService.getEventLogsByRfidKeyId(rfidKey.getId());

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(eventLogResponseDto, result.get(0));
        verify(rfidKeyRepository, times(1)).existsById(rfidKey.getId());
        verify(eventLogRepository, times(1)).findByRfidKeyId(rfidKey.getId());
        verify(modelMapper, times(eventLogs.size())).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void getEventLogsByRfidKeyId_RfidKeyNotFound_ThrowsNotFound() {
        when(rfidKeyRepository.existsById(anyInt())).thenReturn(false);

        RfidKeyNotFoundException exception = assertThrows(RfidKeyNotFoundException.class,
                () -> eventLogService.getEventLogsByRfidKeyId(999));

        assertEquals("RFID-ключ не найден с ID: 999", exception.getMessage());
        verify(eventLogRepository, never()).findByRfidKeyId(anyInt());
        verify(modelMapper, never()).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void getEventLogsByUserId_Success() {
        List<EventLog> eventLogs = Arrays.asList(eventLog);

        when(userRepository.existsById(user.getId())).thenReturn(true);
        when(eventLogRepository.findByUserId(user.getId())).thenReturn(eventLogs);
        when(modelMapper.map(eventLog, EventLogResponseDto.class)).thenReturn(eventLogResponseDto);

        List<EventLogResponseDto> result = eventLogService.getEventLogsByUserId(user.getId());

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(eventLogResponseDto, result.get(0)); 
        verify(userRepository, times(1)).existsById(user.getId());
        verify(eventLogRepository, times(1)).findByUserId(user.getId());
        verify(modelMapper, times(eventLogs.size())).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void getEventLogsByUserId_UserNotFound_ThrowsNotFound() {
        when(userRepository.existsById(anyInt())).thenReturn(false);

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> eventLogService.getEventLogsByUserId(999));

        assertEquals("Пользователь не найден с ID: 999", exception.getMessage());
        verify(eventLogRepository, never()).findByUserId(anyInt());
        verify(modelMapper, never()).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void updateEventLog_Success() {
        RfidKey newRfidKey = RfidKey.builder().id(11).rfidUid("NEWUID").user(user).build();
        User newUser = User.builder().id(2).firstName("Jane").lastName("Smith").build();
        EventLogRequestDto updateRequest = EventLogRequestDto.builder()
                .type("O") // Changed from "SYSTEM_ERROR" to "O"
                .eventStatus("SYSTEM_ERROR") // Changed from "FAILURE" to "SYSTEM_ERROR"
                .rfidKeyId(newRfidKey.getId())
                .userId(newUser.getId())
                .build();
        EventLog updatedEventLog = EventLog.builder()
                .id(eventLog.getId())
                .type("O") // Changed from "SYSTEM_ERROR" to "O"
                .eventStatus("SYSTEM_ERROR") // Changed from "FAILURE" to "SYSTEM_ERROR"
                .eventTime(eventLog.getEventTime())
                .rfidKey(newRfidKey)
                .user(newUser)
                .build();
        EventLogResponseDto updatedResponseDto = EventLogResponseDto.builder()
                .id(eventLog.getId())
                .type("O") // Changed from "SYSTEM_ERROR" to "O"
                .eventStatus("SYSTEM_ERROR") // Changed from "FAILURE" to "SYSTEM_ERROR"
                .eventTime(eventLog.getEventTime())
                .rfidKeyId(newRfidKey.getId())
                .userId(newUser.getId())
                .build();

        when(eventLogRepository.findById(eventLog.getId())).thenReturn(Optional.of(eventLog));
        when(rfidKeyRepository.findById(newRfidKey.getId())).thenReturn(Optional.of(newRfidKey));
        when(userRepository.findById(newUser.getId())).thenReturn(Optional.of(newUser));
        doAnswer(invocation -> {
            EventLogRequestDto source = invocation.getArgument(0);
            EventLog destination = invocation.getArgument(1);
            destination.setType(source.getType());
            destination.setEventStatus(source.getEventStatus());
            return null;
        }).when(modelMapper).map(eq(updateRequest), any(EventLog.class));

        when(eventLogRepository.save(any(EventLog.class))).thenReturn(updatedEventLog);
        when(modelMapper.map(any(EventLog.class), eq(EventLogResponseDto.class))).thenReturn(updatedResponseDto);

        EventLogResponseDto result = eventLogService.updateEventLog(eventLog.getId(), updateRequest);

        assertNotNull(result);
        assertEquals(updatedResponseDto, result); 
        verify(eventLogRepository, times(1)).findById(eventLog.getId());
        verify(rfidKeyRepository, times(1)).findById(newRfidKey.getId());
        verify(userRepository, times(1)).findById(newUser.getId());
        verify(modelMapper, times(1)).map(eq(updateRequest), any(EventLog.class));
        verify(eventLogRepository, times(1)).save(any(EventLog.class));
        verify(modelMapper, times(1)).map(any(EventLog.class), eq(EventLogResponseDto.class));
    }

    @Test
    void updateEventLog_NotFound_ThrowsNotFound() {
        when(eventLogRepository.findById(anyInt())).thenReturn(Optional.empty());

        EventLogNotFoundException exception = assertThrows(EventLogNotFoundException.class,
                () -> eventLogService.updateEventLog(999, eventLogRequestDto));

        assertEquals("Запись журнала событий не найдена с ID: 999", exception.getMessage());
        verify(modelMapper, never()).map(any(EventLogRequestDto.class), any(EventLog.class));
        verify(rfidKeyRepository, never()).findById(anyInt());
        verify(userRepository, never()).findById(anyInt());
        verify(eventLogRepository, never()).save(any(EventLog.class));
    }

    @Test
    void updateEventLog_RfidKeyNotFound_ThrowsNotFound() {
        when(eventLogRepository.findById(eventLog.getId())).thenReturn(Optional.of(eventLog));
        when(rfidKeyRepository.findById(anyInt())).thenReturn(Optional.empty());

        RfidKeyNotFoundException exception = assertThrows(RfidKeyNotFoundException.class,
                () -> eventLogService.updateEventLog(eventLog.getId(), eventLogRequestDto));

        assertEquals("RFID-ключ не найден с ID: " + eventLogRequestDto.getRfidKeyId(), exception.getMessage());
        verify(eventLogRepository, never()).save(any(EventLog.class));
        verify(userRepository, never()).findById(anyInt());
        verify(modelMapper, never()).map(any(EventLogRequestDto.class), any(EventLog.class));
    }

    @Test
    void updateEventLog_UserNotFound_ThrowsNotFound() {
        eventLogRequestDto.setUserId(999);
        when(eventLogRepository.findById(eventLog.getId())).thenReturn(Optional.of(eventLog));
        when(rfidKeyRepository.findById(anyInt())).thenReturn(Optional.of(rfidKey));
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> eventLogService.updateEventLog(eventLog.getId(), eventLogRequestDto));

        assertEquals("Пользователь не найден с ID: " + eventLogRequestDto.getUserId(), exception.getMessage());
        verify(eventLogRepository, never()).save(any(EventLog.class));
        verify(modelMapper, never()).map(any(EventLogRequestDto.class), any(EventLog.class));
    }

    @Test
    void deleteEventLog_Success() {
        when(eventLogRepository.existsById(eventLog.getId())).thenReturn(true);
        doNothing().when(eventLogRepository).deleteById(eventLog.getId());

        eventLogService.deleteEventLog(eventLog.getId());

        verify(eventLogRepository, times(1)).existsById(eventLog.getId());
        verify(eventLogRepository, times(1)).deleteById(eventLog.getId());
    }

    @Test
    void deleteEventLog_NotFound_ThrowsNotFound() {
        when(eventLogRepository.existsById(anyInt())).thenReturn(false);

        EventLogNotFoundException exception = assertThrows(EventLogNotFoundException.class,
                () -> eventLogService.deleteEventLog(999));

        assertEquals("Запись журнала событий не найдена с ID: 999", exception.getMessage());
        verify(eventLogRepository, never()).delete(any(EventLog.class));
    }
}
