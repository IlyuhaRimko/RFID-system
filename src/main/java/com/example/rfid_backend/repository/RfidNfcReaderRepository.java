package com.example.rfid_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.rfid_backend.model.RfidNfcReader;

public interface RfidNfcReaderRepository extends JpaRepository<RfidNfcReader, Integer> {
    
}
