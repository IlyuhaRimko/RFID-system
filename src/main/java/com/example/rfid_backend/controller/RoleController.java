package com.example.rfid_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.rfid_backend.dto.RoleRequestDto;
import com.example.rfid_backend.dto.RoleResponseDto;
import com.example.rfid_backend.interfaces.RoleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) 
    public RoleResponseDto createRole(@Valid @RequestBody RoleRequestDto requestDto) {
        return roleService.createRole(requestDto);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK) 
    public RoleResponseDto getRoleById(@PathVariable Integer id) {
        return roleService.getRoleById(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK) 
    public List<RoleResponseDto> getAllRoles() {
        return roleService.getAllRoles();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK) 
    public RoleResponseDto updateRole(@PathVariable Integer id, @Valid @RequestBody RoleRequestDto requestDto) {
        return roleService.updateRole(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteRole(@PathVariable Integer id) {
        roleService.deleteRole(id);
    }
}
