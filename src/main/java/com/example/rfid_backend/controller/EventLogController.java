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

import com.example.rfid_backend.dto.EventLogRequestDto;
import com.example.rfid_backend.dto.EventLogResponseDto;
import com.example.rfid_backend.interfaces.EventLogService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/event-logs")
public class EventLogController {

    private final EventLogService eventLogService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) 
    public EventLogResponseDto createEventLog(@Valid @RequestBody EventLogRequestDto requestDto) {
        return eventLogService.createEventLog(requestDto);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK) 
    public EventLogResponseDto getEventLogById(@PathVariable Integer id) {
        return eventLogService.getEventLogById(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK) 
    public List<EventLogResponseDto> getAllEventLogs() {
        return eventLogService.getAllEventLogs();
    }

    @GetMapping("/rfid-key/{rfidKeyId}")
    @ResponseStatus(HttpStatus.OK) 
    public List<EventLogResponseDto> getEventLogsByRfidKeyId(@PathVariable Integer rfidKeyId) {
        return eventLogService.getEventLogsByRfidKeyId(rfidKeyId);
    }

    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK) 
    public List<EventLogResponseDto> getEventLogsByUserId(@PathVariable Integer userId) {
        return eventLogService.getEventLogsByUserId(userId);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK) 
    public EventLogResponseDto updateEventLog(@PathVariable Integer id, @Valid @RequestBody EventLogRequestDto requestDto) {
        return eventLogService.updateEventLog(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteEventLog(@PathVariable Integer id) {
        eventLogService.deleteEventLog(id);
    }
}
