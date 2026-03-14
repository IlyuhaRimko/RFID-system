package com.example.rfid_backend.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventLogResponseDto {
    private Integer id;
    private String type;
    private LocalDateTime eventTime;
    private String eventStatus;
    private Integer rfidKeyId; 
    private Integer mobileKeyId;
    private Integer userId;
    
    private RfidKeyResponseDto rfidKey;
    private MobileKeyResponseDto mobileKey; 
    private UserResponseDto user;
}
