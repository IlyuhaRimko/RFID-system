package com.example.rfid_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.rfid_backend.model.EventLog;

public interface EventLogRepository extends JpaRepository<EventLog, Integer>{
    List<EventLog> findByRfidKeyId(Integer rfidKeyId);
    List<EventLog> findByUserId(Integer userId);
}
