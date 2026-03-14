package com.example.rfid_backend.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals; 
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks; 
import org.mockito.Mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never; 
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.example.rfid_backend.dto.RoleRequestDto; 
import com.example.rfid_backend.dto.RoleResponseDto;
import com.example.rfid_backend.exception.RoleAlreadyExistsException;
import com.example.rfid_backend.exception.RoleNotFoundException;
import com.example.rfid_backend.model.Role; 
import com.example.rfid_backend.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
public class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;
    @Mock 
    private ModelMapper modelMapper;

    @InjectMocks
    private RoleServiceImpl roleService; 

    private Role role;
    private RoleRequestDto roleRequestDto;
    private RoleResponseDto roleResponseDto;

    @BeforeEach
    void setUp() {
        role = Role.builder()
                .id(1)
                .roleName("TEST_ROLE")
                .description("A test role")
                .build();

        roleRequestDto = RoleRequestDto.builder()
                .roleName("NEW_TEST_ROLE")
                .description("A new test role")
                .build();

        roleResponseDto = RoleResponseDto.builder()
                .id(role.getId())
                .roleName(role.getRoleName())
                .description(role.getDescription())
                .build();
    }

    @Test
    void createRole_Success() {
        when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
        when(modelMapper.map(any(RoleRequestDto.class), eq(Role.class))).thenReturn(role);
        when(roleRepository.save(any(Role.class))).thenReturn(role);
        when(modelMapper.map(any(Role.class), eq(RoleResponseDto.class))).thenReturn(roleResponseDto);

        RoleResponseDto result = roleService.createRole(roleRequestDto);

        assertNotNull(result);
        assertEquals(roleResponseDto.getRoleName(), result.getRoleName());
        assertEquals(roleResponseDto.getDescription(), result.getDescription());
        assertEquals(roleResponseDto.getId(), result.getId());
        verify(roleRepository, times(1)).findByRoleName(anyString());
        verify(modelMapper, times(1)).map(any(RoleRequestDto.class), eq(Role.class));
        verify(roleRepository, times(1)).save(any(Role.class));
        verify(modelMapper, times(1)).map(any(Role.class), eq(RoleResponseDto.class));
    }

    @Test
    void createRole_RoleNameAlreadyExists_ThrowsConflict() {
        when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.of(role));

        RoleAlreadyExistsException exception = assertThrows(RoleAlreadyExistsException.class,
                () -> roleService.createRole(roleRequestDto));

        assertEquals("Роль с таким именем уже существует: " + roleRequestDto.getRoleName(), exception.getMessage());
        verify(roleRepository, never()).save(any(Role.class));
        verify(modelMapper, never()).map(any(), any()); 
    }

    @Test
    void getRoleById_Success() {
        when(roleRepository.findById(role.getId())).thenReturn(Optional.of(role));
        when(modelMapper.map(any(Role.class), eq(RoleResponseDto.class))).thenReturn(roleResponseDto);

        RoleResponseDto result = roleService.getRoleById(role.getId());

        assertNotNull(result);
        assertEquals(roleResponseDto.getId(), result.getId());
        assertEquals(roleResponseDto.getRoleName(), result.getRoleName());
        assertEquals(roleResponseDto.getDescription(), result.getDescription());
        verify(roleRepository, times(1)).findById(role.getId());
        verify(modelMapper, times(1)).map(any(Role.class), eq(RoleResponseDto.class));
    }

    @Test
    void getRoleById_NotFound_ThrowsNotFound() {
        when(roleRepository.findById(anyInt())).thenReturn(Optional.empty());

        RoleNotFoundException exception = assertThrows(RoleNotFoundException.class,
                () -> roleService.getRoleById(999));

        assertEquals("Роль не найдена с ID: 999", exception.getMessage());
        verify(modelMapper, never()).map(any(), any()); 
    }

    @Test
    void getAllRoles_Success() {
        List<Role> roles = Arrays.asList(role);
        List<RoleResponseDto> roleResponseDtos = Arrays.asList(roleResponseDto);

        when(roleRepository.findAll()).thenReturn(roles);
        when(modelMapper.map(role, RoleResponseDto.class)).thenReturn(roleResponseDto);


        List<RoleResponseDto> result = roleService.getAllRoles();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(roleResponseDto.getId(), result.get(0).getId());
        verify(roleRepository, times(1)).findAll();
        verify(modelMapper, times(roles.size())).map(any(Role.class), eq(RoleResponseDto.class));
    }

    @Test
    void updateRole_Success() {
        Role updatedRole = Role.builder().id(role.getId()).roleName("UPDATED_ROLE").description("Updated description").build();
        RoleRequestDto updateRequest = RoleRequestDto.builder().roleName("UPDATED_ROLE").description("Updated description").build();
        RoleResponseDto updatedRoleResponseDto = RoleResponseDto.builder().id(role.getId()).roleName("UPDATED_ROLE").description("Updated description").build();

        when(roleRepository.findById(role.getId())).thenReturn(Optional.of(role));
        when(roleRepository.findByRoleName("UPDATED_ROLE")).thenReturn(Optional.empty());
        doAnswer(invocation -> {
            RoleRequestDto source = invocation.getArgument(0);
            Role destination = invocation.getArgument(1);
            destination.setRoleName(source.getRoleName());
            destination.setDescription(source.getDescription());
            return null;
        }).when(modelMapper).map(eq(updateRequest), any(Role.class));

        when(roleRepository.save(any(Role.class))).thenReturn(updatedRole);
        when(modelMapper.map(any(Role.class), eq(RoleResponseDto.class))).thenReturn(updatedRoleResponseDto);

        RoleResponseDto result = roleService.updateRole(role.getId(), updateRequest);

        assertNotNull(result);
        assertEquals(updatedRoleResponseDto.getRoleName(), result.getRoleName());
        assertEquals(updatedRoleResponseDto.getDescription(), result.getDescription());
        assertEquals(updatedRoleResponseDto.getId(), result.getId());
        verify(roleRepository, times(1)).findById(role.getId());
        verify(roleRepository, times(1)).findByRoleName("UPDATED_ROLE");
        verify(modelMapper, times(1)).map(eq(updateRequest), any(Role.class));
        verify(roleRepository, times(1)).save(any(Role.class));
        verify(modelMapper, times(1)).map(any(Role.class), eq(RoleResponseDto.class));
    }

    @Test
    void updateRole_NotFound_ThrowsNotFound() {
        when(roleRepository.findById(anyInt())).thenReturn(Optional.empty());

        RoleNotFoundException exception = assertThrows(RoleNotFoundException.class,
                () -> roleService.updateRole(999, roleRequestDto));

        assertEquals("Роль не найдена с ID: 999", exception.getMessage());
        verify(modelMapper, never()).map(any(), any()); 
        verify(roleRepository, never()).findByRoleName(anyString()); 
        verify(roleRepository, never()).save(any(Role.class)); 
    }

    @Test
    void updateRole_NewRoleNameAlreadyExists_ThrowsConflict() {
        Role existingRoleWithNewName = Role.builder().id(2).roleName("NEW_TEST_ROLE").build();
        when(roleRepository.findById(role.getId())).thenReturn(Optional.of(role));
        when(roleRepository.findByRoleName("NEW_TEST_ROLE")).thenReturn(Optional.of(existingRoleWithNewName));

        RoleAlreadyExistsException exception = assertThrows(RoleAlreadyExistsException.class,
                () -> roleService.updateRole(role.getId(), roleRequestDto));

        assertEquals("Роль с таким именем уже существует: " + roleRequestDto.getRoleName(), exception.getMessage());
        verify(roleRepository, never()).save(any(Role.class));
        verify(modelMapper, never()).map(any(), any());
    }

    @Test
    void deleteRole_Success() {
        when(roleRepository.existsById(role.getId())).thenReturn(true);
        doNothing().when(roleRepository).deleteById(role.getId());

        roleService.deleteRole(role.getId());

        verify(roleRepository, times(1)).existsById(role.getId());
        verify(roleRepository, times(1)).deleteById(role.getId());
    }

    @Test
    void deleteRole_NotFound_ThrowsNotFound() {
        when(roleRepository.existsById(anyInt())).thenReturn(false);

        RoleNotFoundException exception = assertThrows(RoleNotFoundException.class,
                () -> roleService.deleteRole(999));

        assertEquals("Роль не найдена с ID: 999", exception.getMessage());
        verify(roleRepository, never()).delete(any(Role.class));
    }
}
