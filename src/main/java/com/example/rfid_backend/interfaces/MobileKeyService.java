package com.example.rfid_backend.interfaces;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.rfid_backend.dto.MobileKeyRequestDto;
import com.example.rfid_backend.dto.MobileKeyResponseDto;

public interface MobileKeyService {

    MobileKeyResponseDto createMobileKey(MobileKeyRequestDto requestDto);

    MobileKeyResponseDto getMobileKeyById(Integer id);

    List<MobileKeyResponseDto> getAllMobileKeys();

    List<MobileKeyResponseDto> getMobileKeysByUserId(Integer userId);
    
    MobileKeyResponseDto getMyCurrentKey(Integer userId);

    MobileKeyResponseDto updateMobileKey(Integer id, MobileKeyRequestDto requestDto);

    MobileKeyResponseDto verifyAccess(String signatureHex, String challengeHex);

    void deleteMobileKey(Integer id);

    Page<MobileKeyResponseDto> searchMobileKeys(String q, Integer userId, Boolean isActive,
                                              LocalDateTime assignedBefore, LocalDateTime assignedAfter,
                                              Pageable pageable);
}
