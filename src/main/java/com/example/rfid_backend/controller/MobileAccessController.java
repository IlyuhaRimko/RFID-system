package com.example.rfid_backend.controller;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.rfid_backend.dto.EventLogRequestDto;
import com.example.rfid_backend.dto.EventLogResponseDto;
import com.example.rfid_backend.dto.MobileAccessRequestDto;
import com.example.rfid_backend.dto.MobileKeyResponseDto;
import com.example.rfid_backend.interfaces.EventLogService;
import com.example.rfid_backend.interfaces.MobileKeyService;
import com.example.rfid_backend.model.RfidNfcReader;
import com.example.rfid_backend.repository.RfidNfcReaderRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/verify-mobile")
@RequiredArgsConstructor
public class MobileAccessController {

    private final MobileKeyService mobileKeyService;
    private final EventLogService eventLogService;
    private final SimpMessagingTemplate messagingTemplate;
    private final RfidNfcReaderRepository rawLogRepository; 

    @PostMapping
    public ResponseEntity<?> verify(@RequestBody MobileAccessRequestDto request) {

        saveRawReaderLog(request);
        
        // 1. Проверяем криптографию
        MobileKeyResponseDto key = mobileKeyService.verifyAccess(request.getSignature(), request.getChallenge());

        if (key != null) {
            // 2. Ура, доступ разрешен! Логируем
            createAccessLog(key, request.getModule(), "ACCESS_GRANTED");
            return ResponseEntity.ok().body("{\"status\": \"OPEN\"}");
        } else {
            // 3. Подпись не подошла
            // Можно логировать попытку взлома
            return ResponseEntity.status(403).body("{\"status\": \"DENIED\"}");
        }
    }

    private void saveRawReaderLog(MobileAccessRequestDto request) {
        try {
            RfidNfcReader log = RfidNfcReader.builder()
                .deviceId(request.getDeviceId())
                .module(request.getModule())
                // У телефона нет UID в привычном понимании, пишем маркер или хэш подписи
                .uid("MOBILE_HCE") 
                .ts(Instant.now().getEpochSecond()) // Текущее время
                .receivedAt(Instant.now())
                .build();
            
            rawLogRepository.save(log);
        } catch (Exception e) {
            // Логируем ошибку, но не прерываем проверку доступа
            System.err.println("Error saving raw mobile log: " + e.getMessage());
        }
    }


    private void createAccessLog(MobileKeyResponseDto key, String module, String status) {
        EventLogRequestDto log = EventLogRequestDto.builder()
            .type(module)
            .eventStatus(status)
            .userId(key.getUser() != null ? key.getUser().getId() : null)
            .mobileKeyId(key.getId()) // <-- Передаем ID ключа!
            .rfidKeyId(null)          // RFID нет
            .build();
            
        EventLogResponseDto saved = eventLogService.createEventLog(log);
        messagingTemplate.convertAndSend("/topic/event-logs", saved);
    }
}

