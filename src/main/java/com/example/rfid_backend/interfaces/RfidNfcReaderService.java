package com.example.rfid_backend.interfaces;

import com.example.rfid_backend.dto.RfidNfcReaderRequestDto;
import com.example.rfid_backend.dto.RfidNfcReaderResponseDto;

public interface RfidNfcReaderService {
    RfidNfcReaderResponseDto saveRfidNfcReaderLog(RfidNfcReaderRequestDto requestDto);
}
