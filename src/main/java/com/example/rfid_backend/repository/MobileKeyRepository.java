package com.example.rfid_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.example.rfid_backend.model.MobileKey;

public interface MobileKeyRepository extends JpaRepository<MobileKey, Integer>, JpaSpecificationExecutor<MobileKey> {
    Optional<MobileKey> findByPublicKey(String publicKey);
    List<MobileKey> findByUserId(Integer userId);
    
    // Найти активный ключ пользователя (для логики "один активный ключ")
    // Используем List, чтобы потом отфильтровать или погасить старые, если вдруг их > 1
    List<MobileKey> findByUserIdAndIsActiveTrue(Integer userId);
    List<MobileKey> findByIsActiveTrue();
    Optional<MobileKey> findFirstByUserIdOrderByIdDesc(Integer userId);
}
