package com.example.rfid_backend.interfaces;

import com.example.rfid_backend.dto.UserAccountRequestDto;
import com.example.rfid_backend.dto.UserAccountResponseDto;

public interface UserAccountService {

    UserAccountResponseDto getUserAccountByUserId(Integer userId);

    UserAccountResponseDto updateUserAccount(Integer userId, UserAccountRequestDto requestDto);
}