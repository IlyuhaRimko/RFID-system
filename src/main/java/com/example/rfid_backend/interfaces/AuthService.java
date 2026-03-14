package com.example.rfid_backend.interfaces;

import com.example.rfid_backend.dto.LoginRequestDto;
import com.example.rfid_backend.dto.LoginResponseDto;
import com.example.rfid_backend.dto.TokenActivationRequestDto;
import com.example.rfid_backend.dto.UserStatusRequestDto;

public interface AuthService {
    LoginResponseDto login(LoginRequestDto request);
    LoginResponseDto mobileLogin(LoginRequestDto request);
    
    String activateByToken(TokenActivationRequestDto request);
    String resetPassword(TokenActivationRequestDto request);
    
    String requestActivationEmail(UserStatusRequestDto request);
    String requestPasswordReset(UserStatusRequestDto request);
}
