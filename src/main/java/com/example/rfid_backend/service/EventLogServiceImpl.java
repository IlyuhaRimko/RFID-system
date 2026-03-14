package com.example.rfid_backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.rfid_backend.dto.EventLogRequestDto;
import com.example.rfid_backend.dto.EventLogResponseDto;
import com.example.rfid_backend.dto.MobileKeyResponseDto;
import com.example.rfid_backend.dto.RfidKeyResponseDto;
import com.example.rfid_backend.dto.UserResponseDto;
import com.example.rfid_backend.exception.EventLogNotFoundException;
import com.example.rfid_backend.exception.RfidKeyNotFoundException;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.interfaces.EventLogService;
import com.example.rfid_backend.model.EventLog;
import com.example.rfid_backend.model.MobileKey;
import com.example.rfid_backend.model.RfidKey;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.EventLogRepository;
import com.example.rfid_backend.repository.MobileKeyRepository;
import com.example.rfid_backend.repository.RfidKeyRepository;
import com.example.rfid_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventLogServiceImpl implements EventLogService {

    private final EventLogRepository eventLogRepository;
    private final RfidKeyRepository rfidKeyRepository;
    private final MobileKeyRepository mobileKeyRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public EventLogResponseDto createEventLog(EventLogRequestDto requestDto) {
        EventLog eventLog = modelMapper.map(requestDto, EventLog.class);
        eventLog.setId(null);

        // 1. Логика для RFID Key
        if (requestDto.getRfidKeyId() != null) {
            RfidKey rfidKey = rfidKeyRepository.findById(requestDto.getRfidKeyId())
                    .orElseThrow(() -> new RfidKeyNotFoundException(requestDto.getRfidKeyId()));
            eventLog.setRfidKey(rfidKey);
        } else {
            eventLog.setRfidKey(null);
        }

        // 2. Логика для Mobile Key (ДОБАВЛЕНО)
        if (requestDto.getMobileKeyId() != null) {
            MobileKey mobileKey = mobileKeyRepository.findById(requestDto.getMobileKeyId())
                    .orElseThrow(() -> new RuntimeException("MobileKey not found: " + requestDto.getMobileKeyId()));
            eventLog.setMobileKey(mobileKey);
        } else {
            eventLog.setMobileKey(null);
        }

        // 3. User
        if (requestDto.getUserId() != null) {
            User user = userRepository.findById(requestDto.getUserId())
                    .orElseThrow(() -> new UserNotFoundException(requestDto.getUserId()));
            eventLog.setUser(user);
        }

        EventLog savedEventLog = eventLogRepository.save(eventLog);
        return convertToEventLogResponseDto(savedEventLog);
    }

    @Override
    @Transactional(readOnly = true)
    public EventLogResponseDto getEventLogById(Integer id) {
        EventLog eventLog = eventLogRepository.findById(id)
                .orElseThrow(() -> new EventLogNotFoundException(id));
        return convertToEventLogResponseDto(eventLog);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventLogResponseDto> getAllEventLogs() {
        return eventLogRepository.findAll().stream()
                .map(this::convertToEventLogResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventLogResponseDto> getEventLogsByRfidKeyId(Integer rfidKeyId) {
        if (!rfidKeyRepository.existsById(rfidKeyId)) {
            throw new RfidKeyNotFoundException(rfidKeyId);
        }
        return eventLogRepository.findByRfidKeyId(rfidKeyId).stream()
                .map(this::convertToEventLogResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventLogResponseDto> getEventLogsByUserId(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return eventLogRepository.findByUserId(userId).stream()
                .map(this::convertToEventLogResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EventLogResponseDto updateEventLog(Integer id, EventLogRequestDto requestDto) {
        EventLog existingEventLog = eventLogRepository.findById(id)
                .orElseThrow(() -> new EventLogNotFoundException(id));

        RfidKey rfidKey = rfidKeyRepository.findById(requestDto.getRfidKeyId())
                .orElseThrow(() -> new RfidKeyNotFoundException(requestDto.getRfidKeyId()));

        User user = null;
        if (requestDto.getUserId() != null) {
            user = userRepository.findById(requestDto.getUserId())
                    .orElseThrow(() -> new UserNotFoundException(requestDto.getUserId()));
        }

        modelMapper.map(requestDto, existingEventLog);
        existingEventLog.setRfidKey(rfidKey);
        existingEventLog.setUser(user);

        EventLog updatedEventLog = eventLogRepository.save(existingEventLog);
        return convertToEventLogResponseDto(updatedEventLog);
    }

    @Override
    @Transactional
    public void deleteEventLog(Integer id) {
        if (!eventLogRepository.existsById(id)) {
            throw new EventLogNotFoundException(id);
        }
        eventLogRepository.deleteById(id);
    }

    private EventLogResponseDto convertToEventLogResponseDto(EventLog eventLog) {
        EventLogResponseDto dto = EventLogResponseDto.builder()
            .id(eventLog.getId())
            .type(eventLog.getType())
            .eventTime(eventLog.getEventTime())
            .eventStatus(eventLog.getEventStatus())
            .userId(eventLog.getUser() != null ? eventLog.getUser().getId() : null)
            .rfidKeyId(eventLog.getRfidKey() != null ? eventLog.getRfidKey().getId() : null)
            .mobileKeyId(eventLog.getMobileKey() != null ? eventLog.getMobileKey().getId() : null) // <--
            .build();
        
        if (eventLog.getRfidKey() != null) {
            dto.setRfidKey(modelMapper.map(eventLog.getRfidKey(), RfidKeyResponseDto.class));
        }
        if (eventLog.getUser() != null) {
            dto.setUser(modelMapper.map(eventLog.getUser(), UserResponseDto.class));
        }
        // Маппим Mobile Key
        if (eventLog.getMobileKey() != null) {
             dto.setMobileKey(modelMapper.map(eventLog.getMobileKey(), MobileKeyResponseDto.class));
        }
        
        return dto;
    }

}
