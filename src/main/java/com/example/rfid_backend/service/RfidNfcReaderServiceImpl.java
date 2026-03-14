package com.example.rfid_backend.service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.rfid_backend.dto.EventLogRequestDto;
import com.example.rfid_backend.dto.EventLogResponseDto;
import com.example.rfid_backend.dto.RfidNfcReaderRequestDto;
import com.example.rfid_backend.dto.RfidNfcReaderResponseDto;
import com.example.rfid_backend.dto.UnmappedKeyMessageDto;
import com.example.rfid_backend.interfaces.EventLogService;
import com.example.rfid_backend.interfaces.RfidNfcReaderService;
import com.example.rfid_backend.model.RfidKey;
import com.example.rfid_backend.model.RfidNfcReader;
import com.example.rfid_backend.repository.RfidKeyRepository;
import com.example.rfid_backend.repository.RfidNfcReaderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RfidNfcReaderServiceImpl implements RfidNfcReaderService {

    private final RfidNfcReaderRepository repository;
    private final RfidKeyRepository rfidKeyRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final EventLogService eventLogService;

    // Кэш для дебаунса: uid -> lastSentEpochSeconds
    private final Map<String, Long> sentCache = new ConcurrentHashMap<>();
    private static final long DEBOUNCE_SECONDS = 60L;

    @Override
    @Transactional
    public RfidNfcReaderResponseDto saveRfidNfcReaderLog(RfidNfcReaderRequestDto requestDto) {
        // Валидация
        if (requestDto == null) {
            return RfidNfcReaderResponseDto.builder()
                    .success(false)
                    .message("Request is empty")
                    .build();
        }
        if (isBlank(requestDto.getDeviceId()) || isBlank(requestDto.getModule()) || isBlank(requestDto.getUid())) {
            return RfidNfcReaderResponseDto.builder()
                    .success(false)
                    .message("deviceId, module and uid are required")
                    .build();
        }

        try {
            Long ts = requestDto.getTs();
            if (ts == null) {
                ts = Instant.now().getEpochSecond();
            }

            RfidNfcReader entity = RfidNfcReader.builder()
                    .deviceId(requestDto.getDeviceId())
                    .module(requestDto.getModule())
                    .uid(requestDto.getUid())
                    .ts(ts)
                    .receivedAt(Instant.now())
                    .build();

            repository.save(entity);

            Optional<RfidKey> keyOpt = rfidKeyRepository.findByRfidUid(requestDto.getUid());

            if (keyOpt.isEmpty()) {
                // НЕИЗВЕСТНАЯ КАРТА → как сейчас
                long now = Instant.now().getEpochSecond();
                Long lastSent = sentCache.get(requestDto.getUid());
                if (lastSent == null || (now - lastSent) >= DEBOUNCE_SECONDS) {
                    UnmappedKeyMessageDto msg = UnmappedKeyMessageDto.builder()
                        .uid(requestDto.getUid())
                        .build();
                    messagingTemplate.convertAndSend("/topic/unmapped-keys", msg);
                    sentCache.put(requestDto.getUid(), now);
                }
            } else {
                RfidKey rfidKey = keyOpt.get();
                
                String eventType = normalizeEventType(requestDto.getModule());
                if (eventType == null) {
                    return RfidNfcReaderResponseDto.builder()
                        .success(false)
                        .message("Invalid module (expected I or O)")
                        .build();
                }
                
                // Статус по активности ключа
                String eventStatus;
                if (!rfidKey.getIsActive()) {
                    eventStatus = "ACCESS_DENIED"; // Ключ заблокирован
                } else if (rfidKey.getUser() == null) {
                    eventStatus = "ACCESS_DENIED"; // Ключ не привязан к пользователю
                } else {
                    eventStatus = "ACCESS_GRANTED"; // Ключ активен и привязан
                }
                
                Integer userId = rfidKey.getUser() != null ? rfidKey.getUser().getId() : null;

                EventLogRequestDto logDto = EventLogRequestDto.builder()
                    .type(eventType)
                    .eventStatus(eventStatus)
                    .rfidKeyId(rfidKey.getId())
                    .userId(userId)
                    .build();

                EventLogResponseDto savedLog = eventLogService.createEventLog(logDto);

                // Пушим лог в фронт по WebSocket
                messagingTemplate.convertAndSend("/topic/event-logs", savedLog);
            }

            return RfidNfcReaderResponseDto.builder()
                .success(true)
                .message("Saved")
                .build();
        } catch (MessagingException ex) { // расширили catch
            return RfidNfcReaderResponseDto.builder()
                .success(false)
                .message("Error saving record: " + ex.getMessage())
                .build();
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String normalizeEventType(String module) {
        if (module == null) return null;
        String m = module.trim().toUpperCase();

        // В твоём текущем протоколе ESP32 шлёт ровно "I" или "O"
        if ("I".equals(m) || "O".equals(m)) return m;

        // Если позже захочешь слать "IN"/"OUT" или "MODULE1"/"MODULE2" — расширишь тут.
        return null;
    }
}
