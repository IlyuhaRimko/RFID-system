package com.example.rfid_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.example.rfid_backend.dto.RfidKeyRequestDto;
import com.example.rfid_backend.dto.RfidKeyResponseDto;
import com.example.rfid_backend.exception.RfidKeyNotFoundException;
import com.example.rfid_backend.exception.RfidUidAlreadyExistsException;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.interfaces.RfidKeyService;
import com.example.rfid_backend.model.RfidKey;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.repository.RfidKeyRepository;
import com.example.rfid_backend.repository.UserRepository;

import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RfidKeyServiceImpl implements RfidKeyService {

    private final RfidKeyRepository rfidKeyRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Transactional
    @Override
    public RfidKeyResponseDto createRfidKey(RfidKeyRequestDto requestDto) {
        // Проверка существования UID
        if (rfidKeyRepository.findByRfidUid(requestDto.getRfidUid()).isPresent()) {
            throw new RfidUidAlreadyExistsException(requestDto.getRfidUid());
        }

        // Создаем ключ
        RfidKey rfidKey = modelMapper.map(requestDto, RfidKey.class);
        rfidKey.setId(null);

        // ← ИСПРАВЛЕНО: userId может быть null (необязательный)
        if (requestDto.getUserId() != null) {
            User user = userRepository.findById(requestDto.getUserId())
                    .orElseThrow(() -> new UserNotFoundException(requestDto.getUserId()));
            rfidKey.setUser(user);
            rfidKey.setAssignedAt(LocalDateTime.now());
        } else {
            // Ключ без пользователя
            rfidKey.setUser(null);
            rfidKey.setAssignedAt(null);
        }

        RfidKey savedRfidKey = rfidKeyRepository.save(rfidKey);
        return convertToRfidKeyResponseDto(savedRfidKey);
    }

    @Override
    public RfidKeyResponseDto getRfidKeyById(Integer id) {
        RfidKey rfidKey = rfidKeyRepository.findById(id)
                .orElseThrow(() -> new RfidKeyNotFoundException(id));
        return convertToRfidKeyResponseDto(rfidKey);
    }

    @Override
    public List<RfidKeyResponseDto> getAllRfidKeys() {
        return rfidKeyRepository.findAll().stream()
                .map(this::convertToRfidKeyResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RfidKeyResponseDto> getRfidKeysByUserId(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return rfidKeyRepository.findByUserId(userId).stream()
                .map(this::convertToRfidKeyResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public RfidKeyResponseDto updateRfidKey(Integer id, RfidKeyRequestDto requestDto) {
        RfidKey existingRfidKey = rfidKeyRepository.findById(id)
                .orElseThrow(() -> new RfidKeyNotFoundException(id));

        if (!existingRfidKey.getRfidUid().equals(requestDto.getRfidUid())) {
            if (rfidKeyRepository.findByRfidUid(requestDto.getRfidUid()).isPresent()) {
                throw new RfidUidAlreadyExistsException(requestDto.getRfidUid(), "NEW_RFID_UID_EXISTS");
            }
            existingRfidKey.setRfidUid(requestDto.getRfidUid());
        }

        Integer incomingUserId = requestDto.getUserId();
        Integer currentUserId = existingRfidKey.getUser() != null ? existingRfidKey.getUser().getId() : null;
        if ((currentUserId == null && incomingUserId != null) ||
            (currentUserId != null && !currentUserId.equals(incomingUserId))) {

            if (incomingUserId == null) {
                existingRfidKey.setUser(null);
                existingRfidKey.setAssignedAt(null);
            } else {
                User newUser = userRepository.findById(incomingUserId)
                        .orElseThrow(() -> new UserNotFoundException(incomingUserId));
                existingRfidKey.setUser(newUser);
                existingRfidKey.setAssignedAt(LocalDateTime.now());
            }
        }

        existingRfidKey.setIsActive(requestDto.getIsActive());


        RfidKey updatedRfidKey = rfidKeyRepository.save(existingRfidKey);
        return convertToRfidKeyResponseDto(updatedRfidKey);
    }

    @Transactional
    @Override
    public void deleteRfidKey(Integer id) {
        if (!rfidKeyRepository.existsById(id)) {
            throw new RfidKeyNotFoundException(id);
        }
        rfidKeyRepository.deleteById(id);
    }

    @Override
    public Page<RfidKeyResponseDto> searchRfidKeys(String q, Integer userId, Boolean isActive,
                                                   LocalDateTime assignedBefore, LocalDateTime assignedAfter,
                                                   Pageable pageable) {

        Specification<RfidKey> spec = (root, query, cb) -> {
            var predicates = new java.util.ArrayList<Predicate>();

            if (q != null && !q.isBlank()) {
                // partial search по rfidUid (case-insensitive)
                predicates.add(cb.like(cb.lower(root.get("rfidUid")), "%" + q.toLowerCase() + "%"));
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

        Page<RfidKey> page = rfidKeyRepository.findAll(spec, pageable);
        return page.map(this::convertToRfidKeyResponseDto);
    }

    private RfidKeyResponseDto convertToRfidKeyResponseDto(RfidKey rfidKey) {
        return modelMapper.map(rfidKey, RfidKeyResponseDto.class);
    }
}
