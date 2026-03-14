package com.example.rfid_backend.service;

import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Base64;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.example.rfid_backend.dto.MobileKeyRequestDto;
import com.example.rfid_backend.dto.MobileKeyResponseDto;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.interfaces.MobileKeyService;
import com.example.rfid_backend.model.MobileKey;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.MobileKeyRepository;
import com.example.rfid_backend.repository.UserRepository;

import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;



@Service
@RequiredArgsConstructor
public class MobileKeyServiceImpl implements MobileKeyService {

    private final MobileKeyRepository mobileKeyRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Transactional
    @Override
    public MobileKeyResponseDto createMobileKey(MobileKeyRequestDto requestDto) {
        // Проверка дублей не так критична, как у UID, но можно проверить:
        // if (mobileKeyRepository.findByPublicKey(requestDto.getPublicKey()).isPresent()) ...

        MobileKey mobileKey = modelMapper.map(requestDto, MobileKey.class);
        mobileKey.setId(null);

        // Генерация Fingerprint
        mobileKey.setKeyFingerprint(generateFingerprint(requestDto.getPublicKey()));

        if (requestDto.getUserId() != null) {
            User user = userRepository.findById(requestDto.getUserId())
                    .orElseThrow(() -> new UserNotFoundException(requestDto.getUserId()));
            
            java.util.Optional<MobileKey> latestKeyOpt = mobileKeyRepository.findFirstByUserIdOrderByIdDesc(user.getId());
            if (latestKeyOpt.isPresent() && !latestKeyOpt.get().getIsActive()) {
                throw new RuntimeException("Доступ заблокирован администратором. Выпуск новых ключей запрещен.");
            }
            
            // --- ЛОГИКА "ОДНО УСТРОЙСТВО" ---
            // Если создаем активный ключ, то гасим старые активные ключи этого юзера
            if (Boolean.TRUE.equals(requestDto.getIsActive())) {
                 List<MobileKey> oldKeys = mobileKeyRepository.findByUserIdAndIsActiveTrue(user.getId());
                 for (MobileKey oldKey : oldKeys) {
                     oldKey.setIsActive(false);
                     mobileKeyRepository.save(oldKey);
                 }
            }
            // ---------------------------------

            mobileKey.setUser(user);
            mobileKey.setAssignedAt(LocalDateTime.now());
        } else {
            mobileKey.setUser(null);
            mobileKey.setAssignedAt(null);
        }

        MobileKey savedKey = mobileKeyRepository.save(mobileKey);
        return convertToDto(savedKey);
    }

    @Override
    public MobileKeyResponseDto getMobileKeyById(Integer id) {
        MobileKey key = mobileKeyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MobileKey not found with id: " + id));
        return convertToDto(key);
    }
    
    @Override
    public MobileKeyResponseDto getMyCurrentKey(Integer userId) {
        // Ищем последний выпущенный ключ пользователя (независимо от статуса)
        return mobileKeyRepository.findFirstByUserIdOrderByIdDesc(userId)
                .map(this::convertToDto)
                .orElse(null);
    }

    @Override
    public List<MobileKeyResponseDto> getAllMobileKeys() {
        return mobileKeyRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<MobileKeyResponseDto> getMobileKeysByUserId(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return mobileKeyRepository.findByUserId(userId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public MobileKeyResponseDto updateMobileKey(Integer id, MobileKeyRequestDto requestDto) {
        MobileKey existingKey = mobileKeyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MobileKey not found with id: " + id));

        // Обновляем поля, если они переданы
        if (requestDto.getPublicKey() != null && !requestDto.getPublicKey().equals(existingKey.getPublicKey())) {
            existingKey.setPublicKey(requestDto.getPublicKey());
            existingKey.setKeyFingerprint(generateFingerprint(requestDto.getPublicKey()));
        }
        if (requestDto.getDeviceName() != null) {
            existingKey.setDeviceName(requestDto.getDeviceName());
        }

        // Логика смены юзера (как в RfidKey)
        Integer incomingUserId = requestDto.getUserId();
        Integer currentUserId = existingKey.getUser() != null ? existingKey.getUser().getId() : null;
        
        if ((currentUserId == null && incomingUserId != null) ||
            (currentUserId != null && !currentUserId.equals(incomingUserId))) {

            if (incomingUserId == null) {
                existingKey.setUser(null);
                existingKey.setAssignedAt(null);
            } else {
                User newUser = userRepository.findById(incomingUserId)
                        .orElseThrow(() -> new UserNotFoundException(incomingUserId));
                
                // Если ключ активируется при смене владельца -> можно тоже гасить старые ключи нового владельца
                // (пока пропустим для упрощения, но имей в виду)
                
                existingKey.setUser(newUser);
                existingKey.setAssignedAt(LocalDateTime.now());
            }
        }

        existingKey.setIsActive(requestDto.getIsActive());

        MobileKey updatedKey = mobileKeyRepository.save(existingKey);
        return convertToDto(updatedKey);
    }

    @Transactional
    @Override
    public void deleteMobileKey(Integer id) {
        if (!mobileKeyRepository.existsById(id)) {
            throw new RuntimeException("MobileKey not found with id: " + id);
        }
        mobileKeyRepository.deleteById(id);
    }

    @Override
    public Page<MobileKeyResponseDto> searchMobileKeys(String q, Integer userId, Boolean isActive,
                                                    LocalDateTime assignedBefore, LocalDateTime assignedAfter,
                                                    Pageable pageable) {
        @SuppressWarnings("CollectionsToArray")
        Specification<MobileKey> spec = (root, query, cb) -> {
            var predicates = new java.util.ArrayList<Predicate>();

            if (q != null && !q.isBlank()) {
                String searchStr = "%" + q.toLowerCase().trim() + "%";

                // 1. Поиск по полям ключа (Устройство, Fingerprint) - как и было
                Predicate deviceNameLike = cb.like(cb.lower(root.get("deviceName")), searchStr);
                Predicate fingerprintLike = cb.like(cb.lower(root.get("keyFingerprint")), searchStr);

                // 2. Умный поиск по ФИО (Фамилия + Имя + Отчество)
                // Создаем выражение: lower(lastName + ' ' + firstName + ' ' + surname)
                // ВАЖНО: нужно обрабатывать null, иначе concat с null даст null
                
                var userJoin = root.join("user", jakarta.persistence.criteria.JoinType.LEFT);
                
                // Используем coalesce, чтобы заменить NULL на пустую строку для безопасности
                var space = cb.literal(" ");
                var lastName = cb.lower(cb.coalesce(userJoin.get("lastName"), ""));
                var firstName = cb.lower(cb.coalesce(userJoin.get("firstName"), ""));
                var surname = cb.lower(cb.coalesce(userJoin.get("surname"), ""));

                // Вариант 1: "Фамилия Имя Отчество"
                var fullName1 = cb.concat(cb.concat(lastName, space), cb.concat(firstName, space)); // Фамилия Имя 
                var fullNameComplete1 = cb.concat(fullName1, surname); // Фамилия Имя Отчество

                // Вариант 2: "Имя Фамилия" (если кто-то ищет "Иван Иванов")
                var fullName2 = cb.concat(cb.concat(firstName, space), lastName);

                Predicate fullNameLike1 = cb.like(fullNameComplete1, searchStr);
                Predicate fullNameLike2 = cb.like(fullName2, searchStr);

                // Объединяем всё через OR
                predicates.add(cb.or(
                    deviceNameLike, 
                    fingerprintLike,
                    fullNameLike1,
                    fullNameLike2
                ));
            }

            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            }

            if (isActive != null) {
                predicates.add(cb.equal(root.get("isActive"), isActive));
            }

            if (assignedBefore != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("assignedAt"), assignedBefore));
            }

            if (assignedAfter != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("assignedAt"), assignedAfter));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<MobileKey> page = mobileKeyRepository.findAll(spec, pageable);
        return page.map(this::convertToDto);
    }

    @Override
    public MobileKeyResponseDto verifyAccess(String signatureHex, String challengeHex) {
        // 1. Парсим HEX (или Base64, смотря что шлет ESP32)
        // Убедись, что ESP32 шлет именно HEX. Если Base64 - используй Base64.getDecoder().decode(...)
        byte[] signatureBytes;
        byte[] challengeBytes;
        try {
            signatureBytes = HexFormat.of().parseHex(signatureHex);
            challengeBytes = HexFormat.of().parseHex(challengeHex);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid HEX format: " + e.getMessage());
            return null;
        }

        // 2. Ищем ВСЕ активные ключи (пока их мало - это ок)
        // Теперь метод findByIsActiveTrue() есть в репозитории
        List<MobileKey> activeKeys = mobileKeyRepository.findByIsActiveTrue();

        // 3. Перебираем и проверяем подпись
        for (MobileKey key : activeKeys) {
            if (isValidSignature(key.getPublicKey(), challengeBytes, signatureBytes)) {
                return convertToDto(key); // НАШЛИ!
            }
        }
        return null; // Пусто
    }

    @SuppressWarnings("UseSpecificCatch")
    private boolean isValidSignature(String publicKeyBase64, byte[] data, byte[] signature) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(publicKeyBase64);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("EC"); // или "RSA", смотря что генерит Android
            PublicKey pubKey = kf.generatePublic(spec);

            Signature sig = Signature.getInstance("SHA256withECDSA");
            sig.initVerify(pubKey);
            sig.update(data);
            return sig.verify(signature);
        } catch (Exception e) {
            return false;
        }
    }

    private MobileKeyResponseDto convertToDto(MobileKey key) {
        return modelMapper.map(key, MobileKeyResponseDto.class);
    }

    // Хелпер для генерации хеша
    @SuppressWarnings("UseSpecificCatch")
    private String generateFingerprint(String publicKeyBase64) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(publicKeyBase64.getBytes());
            return HexFormat.of().formatHex(hash).substring(0, 16).toUpperCase();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}
