package com.example.rfid_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.rfid_backend.dto.UserAccountRequestDto;
import com.example.rfid_backend.dto.UserAccountResponseDto;
import com.example.rfid_backend.interfaces.UserAccountService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userId}/account")
public class UserAccountController {

    private final UserAccountService userAccountService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public UserAccountResponseDto getUserAccountByUserId(@PathVariable Integer userId) {
        return userAccountService.getUserAccountByUserId(userId);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public UserAccountResponseDto updateUserAccount(@PathVariable Integer userId,
                                                    @Valid @RequestBody UserAccountRequestDto requestDto) {
        return userAccountService.updateUserAccount(userId, requestDto);
    }
}
