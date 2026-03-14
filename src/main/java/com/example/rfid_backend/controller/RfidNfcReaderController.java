package com.example.rfid_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.rfid_backend.dto.RfidNfcReaderRequestDto;
import com.example.rfid_backend.dto.RfidNfcReaderResponseDto;
import com.example.rfid_backend.interfaces.RfidNfcReaderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/rfid")
@RequiredArgsConstructor
public class RfidNfcReaderController {

    private final RfidNfcReaderService service;

    @PostMapping
    public ResponseEntity<RfidNfcReaderResponseDto> log(@Valid @RequestBody RfidNfcReaderRequestDto request) {
        RfidNfcReaderResponseDto resp = service.saveRfidNfcReaderLog(request);

        if (resp.isSuccess()) {
            return ResponseEntity.ok(resp);
        } else {
            return ResponseEntity.badRequest().body(resp);
        }
    }
}
