package com.example.rfid_backend.interfaces;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.rfid_backend.dto.RfidKeyRequestDto;
import com.example.rfid_backend.dto.RfidKeyResponseDto;

public interface RfidKeyService {

    RfidKeyResponseDto createRfidKey(RfidKeyRequestDto requestDto);

    RfidKeyResponseDto getRfidKeyById(Integer id);

    List<RfidKeyResponseDto> getAllRfidKeys();

    List<RfidKeyResponseDto> getRfidKeysByUserId(Integer userId);

    RfidKeyResponseDto updateRfidKey(Integer id, RfidKeyRequestDto requestDto);

    void deleteRfidKey(Integer id);

    Page<RfidKeyResponseDto> searchRfidKeys(String q, Integer userId, Boolean isActive,
                                           LocalDateTime assignedBefore, LocalDateTime assignedAfter,
                                           Pageable pageable);
}