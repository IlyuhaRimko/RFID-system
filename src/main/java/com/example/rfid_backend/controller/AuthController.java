package com.example.rfid_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.rfid_backend.dto.LoginRequestDto;
import com.example.rfid_backend.dto.LoginResponseDto;
import com.example.rfid_backend.dto.TokenActivationRequestDto;
import com.example.rfid_backend.dto.UserStatusRequestDto;
import com.example.rfid_backend.interfaces.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/mobile-login")
    public ResponseEntity<LoginResponseDto> mobileLogin(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.mobileLogin(request));
    }

    @PostMapping("/activate-by-token")
    public ResponseEntity<String> activateByToken(@Valid @RequestBody TokenActivationRequestDto request) {
        return ResponseEntity.ok(authService.activateByToken(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody TokenActivationRequestDto request) {
        return ResponseEntity.ok(authService.resetPassword(request));
    }

    @PostMapping("/request-activation")
    public ResponseEntity<String> requestActivationEmail(@Valid @RequestBody UserStatusRequestDto request) {
        return ResponseEntity.ok(authService.requestActivationEmail(request));
    }

    @PostMapping("/request-password-reset")
    public ResponseEntity<String> requestPasswordReset(@Valid @RequestBody UserStatusRequestDto request) {
        return ResponseEntity.ok(authService.requestPasswordReset(request));
    }
}
