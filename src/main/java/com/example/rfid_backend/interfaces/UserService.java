package com.example.rfid_backend.interfaces;

import java.util.List;

import com.example.rfid_backend.dto.RegisterRequestDto;
import com.example.rfid_backend.dto.UserRequestDto;
import com.example.rfid_backend.dto.UserResponseDto;

public interface UserService {

    UserResponseDto createUser(RegisterRequestDto requestDto);

    UserResponseDto getUserById(Integer id);

    List<UserResponseDto> getAllUsers();

    UserResponseDto getUserByUsername(String username);

    UserResponseDto updateUser(Integer id, UserRequestDto requestDto);

    void deleteUser(Integer id);

    UserResponseDto toggleBanStatus(Integer id);
}