package com.example.rfid_backend.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody; // Импортируем UserAccount
import org.springframework.web.bind.annotation.RequestMapping; // Импортируем UserAccountRepository
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.rfid_backend.dto.MobileKeyRequestDto;
import com.example.rfid_backend.dto.MobileKeyResponseDto;
import com.example.rfid_backend.interfaces.MobileKeyService;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.model.UserAccount;
import com.example.rfid_backend.repository.UserAccountRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile-keys")
public class MobileKeyController {

    private final MobileKeyService mobileKeyService;
    private final UserAccountRepository userAccountRepository; // <-- Используем правильный репозиторий

    // --- Методы для МОБИЛЬНОГО ПРИЛОЖЕНИЯ (User Context) ---

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MobileKeyResponseDto registerMyKey(
            @AuthenticationPrincipal String username,
            @Valid @RequestBody MobileKeyRequestDto requestDto
    ) {
        // 1. Ищем UserAccount по username из токена
        UserAccount account = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User account not found"));
        
        // 2. Получаем связанного User
        User user = account.getUser();
        if (user == null) {
             throw new RuntimeException("User profile not linked to account");
        }
        
        // 3. Используем ID юзера
        requestDto.setUserId(user.getId());
        requestDto.setIsActive(true); 
        
        return mobileKeyService.createMobileKey(requestDto);
    }

    @GetMapping("/my-status")
    public ResponseEntity<MobileKeyResponseDto> getMyKeyStatus(
            @AuthenticationPrincipal String username
    ) {
        // Аналогичная логика поиска через UserAccount
        UserAccount account = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User account not found"));
        
        User user = account.getUser();
        if (user == null) {
             return ResponseEntity.notFound().build();
        }
        
        // Тут была опечатка с MobileKeyDto, исправляем на MobileKeyResponseDto
        MobileKeyResponseDto key = mobileKeyService.getMyCurrentKey(user.getId());
        if (key == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(key);
    }


    // --- Методы для АДМИНКИ (Admin Context, CRUD) ---
    // ... (без изменений, так как админка передает userId явно в pathVariable или requestBody) ...

    @GetMapping
    public List<MobileKeyResponseDto> getAllMobileKeys() {
        return mobileKeyService.getAllMobileKeys();
    }

    @GetMapping("/{id}")
    public MobileKeyResponseDto getMobileKeyById(@PathVariable Integer id) {
        return mobileKeyService.getMobileKeyById(id);
    }

    @GetMapping("/user/{userId}")
    public List<MobileKeyResponseDto> getMobileKeysByUserId(@PathVariable Integer userId) {
        return mobileKeyService.getMobileKeysByUserId(userId);
    }
    
    @PutMapping("/{id}")
    public MobileKeyResponseDto updateMobileKey(@PathVariable Integer id, @Valid @RequestBody MobileKeyRequestDto requestDto) {
        return mobileKeyService.updateMobileKey(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMobileKey(@PathVariable Integer id) {
        mobileKeyService.deleteMobileKey(id);
    }

    @GetMapping("/search")
    public Page<MobileKeyResponseDto> searchMobileKeys(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String assignedBefore,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) String assignedAfter,
            Pageable pageable) {

        LocalDateTime before = null;
        LocalDateTime after = null;
        try {
            if (assignedBefore != null && !assignedBefore.isBlank()) before = LocalDateTime.parse(assignedBefore);
            if (assignedAfter != null && !assignedAfter.isBlank()) after = LocalDateTime.parse(assignedAfter);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format");
        }

        return mobileKeyService.searchMobileKeys(q, userId, isActive, before, after, pageable);
    }
}
