package com.example.rfid_backend.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.rfid_backend.dto.RfidKeyRequestDto;
import com.example.rfid_backend.dto.RfidKeyResponseDto;
import com.example.rfid_backend.interfaces.RfidKeyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rfid-keys")
public class RfidKeyController {

    private final RfidKeyService rfidKeyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) 
    public RfidKeyResponseDto createRfidKey(@Valid @RequestBody RfidKeyRequestDto requestDto) {
        return rfidKeyService.createRfidKey(requestDto);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK) 
    public RfidKeyResponseDto getRfidKeyById(@PathVariable Integer id) {
        return rfidKeyService.getRfidKeyById(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK) 
    public List<RfidKeyResponseDto> getAllRfidKeys() {
        return rfidKeyService.getAllRfidKeys();
    }

    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK) 
    public List<RfidKeyResponseDto> getRfidKeysByUserId(@PathVariable Integer userId) {
        return rfidKeyService.getRfidKeysByUserId(userId);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK) 
    public RfidKeyResponseDto updateRfidKey(@PathVariable Integer id, @Valid @RequestBody RfidKeyRequestDto requestDto) {
        return rfidKeyService.updateRfidKey(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteRfidKey(@PathVariable Integer id) {
        rfidKeyService.deleteRfidKey(id);
    }

    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public Page<RfidKeyResponseDto> searchRfidKeys(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String assignedBefore,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String assignedAfter,
            Pageable pageable) {

        LocalDateTime before = null;
        LocalDateTime after = null;

        try {
            if (assignedBefore != null && !assignedBefore.isBlank()) {
                before = LocalDateTime.parse(assignedBefore);
            }
            if (assignedAfter != null && !assignedAfter.isBlank()) {
                after = LocalDateTime.parse(assignedAfter);
            }
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date-time format for assignedBefore/assignedAfter. Use ISO_LOCAL_DATE_TIME, e.g. 2025-01-01T12:00:00");
        }

        return rfidKeyService.searchRfidKeys(q, userId, isActive, before, after, pageable);
    }
}
