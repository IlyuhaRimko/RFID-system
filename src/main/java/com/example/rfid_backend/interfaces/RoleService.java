package com.example.rfid_backend.interfaces;

import java.util.List;

import com.example.rfid_backend.dto.RoleRequestDto;
import com.example.rfid_backend.dto.RoleResponseDto;

public interface RoleService {

    RoleResponseDto createRole(RoleRequestDto requestDto);

    RoleResponseDto getRoleById(Integer id);

    List<RoleResponseDto> getAllRoles();

    RoleResponseDto updateRole(Integer id, RoleRequestDto requestDto);

    void deleteRole(Integer id);
}