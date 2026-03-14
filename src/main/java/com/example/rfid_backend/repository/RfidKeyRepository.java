package com.example.rfid_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.example.rfid_backend.model.RfidKey;

public interface RfidKeyRepository extends JpaRepository<RfidKey, Integer>, JpaSpecificationExecutor<RfidKey> {
    Optional<RfidKey> findByRfidUid(String rfidUid);
    List<RfidKey> findByUserId(Integer userId);
}
