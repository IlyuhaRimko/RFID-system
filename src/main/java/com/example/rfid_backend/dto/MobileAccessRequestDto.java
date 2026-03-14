package com.example.rfid_backend.dto;

import lombok.Data;

@Data
public class MobileAccessRequestDto {
    private String deviceId;    // "esp32-001"
    private String module;      // "I" или "O"
    private String signature;   // HEX строка
    private String challenge;   // Base64 или HEX (как решишь в скетче)
    // private Long ts;         // (опционально, если добавлял)
}