package com.example.rfid_backend.interfaces;

import java.util.List;

import com.example.rfid_backend.dto.EventLogRequestDto;
import com.example.rfid_backend.dto.EventLogResponseDto;

public interface EventLogService {

    EventLogResponseDto createEventLog(EventLogRequestDto requestDto);

    EventLogResponseDto getEventLogById(Integer id);

    List<EventLogResponseDto> getAllEventLogs();

    List<EventLogResponseDto> getEventLogsByRfidKeyId(Integer rfidKeyId);

    List<EventLogResponseDto> getEventLogsByUserId(Integer userId);

    EventLogResponseDto updateEventLog(Integer id, EventLogRequestDto requestDto);

    void deleteEventLog(Integer id);
}