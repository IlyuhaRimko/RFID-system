package com.example.rfid_backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper; 
import org.springframework.stereotype.Service;

import com.example.rfid_backend.dto.RoleRequestDto;
import com.example.rfid_backend.dto.RoleResponseDto;
import com.example.rfid_backend.exception.RoleAlreadyExistsException;
import com.example.rfid_backend.exception.RoleNotFoundException;
import com.example.rfid_backend.interfaces.RoleService;
import com.example.rfid_backend.model.Role;
import com.example.rfid_backend.repository.RoleRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor; 

@Service
@RequiredArgsConstructor 
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final ModelMapper modelMapper; 

    @Transactional
    @Override
    public RoleResponseDto createRole(RoleRequestDto requestDto) {
        if (roleRepository.findByRoleName(requestDto.getRoleName()).isPresent()) {
            throw new RoleAlreadyExistsException(requestDto.getRoleName());
        }
        Role role = modelMapper.map(requestDto, Role.class);
        
        Role savedRole = roleRepository.save(role);
        return convertToRoleResponseDto(savedRole);
    }

    @Override
    public RoleResponseDto getRoleById(Integer id) {
        Role role = roleRepository.findById(id)
            .orElseThrow(() -> new RoleNotFoundException(id));
        return convertToRoleResponseDto(role);
    }

    @Override
    public List<RoleResponseDto> getAllRoles() {
        return roleRepository.findAll().stream()
                             .map(this::convertToRoleResponseDto)
                             .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public RoleResponseDto updateRole(Integer id, RoleRequestDto requestDto) {
        Role existingRole = roleRepository.findById(id)
            .orElseThrow(() -> new RoleNotFoundException(id));

        if (!existingRole.getRoleName().equals(requestDto.getRoleName()) &&
            roleRepository.findByRoleName(requestDto.getRoleName()).isPresent()) {
            throw new RoleAlreadyExistsException(requestDto.getRoleName());
        }

        modelMapper.map(requestDto, existingRole);

        Role updatedRole = roleRepository.save(existingRole);
        return convertToRoleResponseDto(updatedRole);
    }

    @Transactional
    @Override
    public void deleteRole(Integer id) {
        if (!roleRepository.existsById(id)) {
            throw new RoleNotFoundException(id);
        }
        roleRepository.deleteById(id);
    }

    private RoleResponseDto convertToRoleResponseDto(Role role) {
        return modelMapper.map(role, RoleResponseDto.class);
    }
}
