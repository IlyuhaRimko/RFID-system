package com.example.rfid_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.rfid_backend.model.Contact;

public interface ContactRepository extends JpaRepository<Contact, Integer> {
    
}
