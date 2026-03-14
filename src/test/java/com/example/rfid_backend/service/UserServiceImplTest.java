package com.example.rfid_backend.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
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
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing; // Импортируем doAnswer
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.example.rfid_backend.config.AppRoles;
import com.example.rfid_backend.dto.ContactRequestDto;
import com.example.rfid_backend.dto.ContactResponseDto;
import com.example.rfid_backend.dto.RegisterRequestDto;
import com.example.rfid_backend.dto.RoleResponseDto;
import com.example.rfid_backend.dto.UserRequestDto;
import com.example.rfid_backend.dto.UserResponseDto;
import com.example.rfid_backend.exception.EmailAlreadyInUseException;
import com.example.rfid_backend.exception.RolesNotFoundException;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.exception.UsernameAlreadyTakenException;
import com.example.rfid_backend.model.Contact;
import com.example.rfid_backend.model.Role;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.model.UserAccount;
import com.example.rfid_backend.repository.RoleRepository;
import com.example.rfid_backend.repository.UserAccountRepository;
import com.example.rfid_backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private ModelMapper modelMapper; 

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserAccount userAccount;
    private Role userRole;
    private Contact contact;
    private RegisterRequestDto registerRequestDto;
    private UserRequestDto userRequestDto;
    private UserResponseDto userResponseDto;

    @BeforeEach
    void setUp() {
        userRole = Role.builder().id(1).roleName(AppRoles.USER.name()).description("Standard user role").build();

        user = User.builder()
                .id(1)
                .firstName("John")
                .lastName("Doe")
                .surname("Middle")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .roles(new HashSet<>(Collections.singletonList(userRole)))
                .build();

        userAccount = UserAccount.builder()
                .id(1)
                .username("johndoe")
                .email("john.doe@example.com")
                .password("hashedpassword")
                .user(user)
                .build();
        user.setUserAccount(userAccount);

        contact = Contact.builder()
                .id(1)
                .type("EMAIL")
                .value("john.doe@example.com")
                .user(user)
                .build();
        user.setContacts(new HashSet<>(Collections.singletonList(contact)));

        registerRequestDto = RegisterRequestDto.builder()
                .firstName("Jane")
                .lastName("Smith")
                .surname("Ann")
                .username("janesmith")
                .email("jane.smith@example.com")
                .password("securepass")
                .contacts(new HashSet<>(Collections.singletonList(ContactRequestDto.builder().type("PHONE").value("1234567890").build())))
                .roleIds(null)
                .build();

        userRequestDto = UserRequestDto.builder()
                .firstName("John Updated")
                .lastName("Doe Updated")
                .surname("Middle Updated")
                .isActive(false)
                .roleIds(new HashSet<>(Collections.singletonList(userRole.getId())))
                .build();

        userResponseDto = UserResponseDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .surname(user.getSurname())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .roles(new HashSet<>(Collections.singletonList(new RoleResponseDto()))) 
                .contacts(new HashSet<>(Collections.singletonList(new ContactResponseDto()))) 
                .build();
    }

    @Test
    void createUser_Success_DefaultUserRole() {
        when(userAccountRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userAccountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(roleRepository.findByRoleName(AppRoles.USER.name())).thenReturn(Optional.of(userRole));

        when(modelMapper.map(any(RegisterRequestDto.class), eq(User.class))).thenReturn(user);
        when(modelMapper.map(any(RegisterRequestDto.class), eq(UserAccount.class))).thenReturn(userAccount);
        when(modelMapper.map(any(ContactRequestDto.class), eq(Contact.class))).thenReturn(contact);
        when(modelMapper.map(any(User.class), eq(UserResponseDto.class))).thenReturn(userResponseDto);

        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponseDto result = userService.createUser(registerRequestDto);

        assertNotNull(result);
        assertEquals(userResponseDto.getFirstName(), result.getFirstName());
        assertEquals(userResponseDto.getId(), result.getId());

        verify(userRepository, times(1)).save(any(User.class));
        verify(userAccountRepository, never()).save(any(UserAccount.class));
        verify(roleRepository, times(1)).findByRoleName(AppRoles.USER.name());
    }

    @Test
    void createUser_Success_SpecificRoles() {
        registerRequestDto.setRoleIds(new HashSet<>(Collections.singletonList(userRole.getId())));
        when(userAccountRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userAccountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(roleRepository.findAllById(anyIterable())).thenReturn(Collections.singletonList(userRole));
        when(userRepository.save(any(User.class))).thenReturn(user);

        when(modelMapper.map(any(RegisterRequestDto.class), eq(User.class))).thenReturn(user);
        when(modelMapper.map(any(RegisterRequestDto.class), eq(UserAccount.class))).thenReturn(userAccount);
        when(modelMapper.map(any(ContactRequestDto.class), eq(Contact.class))).thenReturn(contact);
        when(modelMapper.map(any(User.class), eq(UserResponseDto.class))).thenReturn(userResponseDto);

        UserResponseDto result = userService.createUser(registerRequestDto);

        assertNotNull(result);
        assertEquals(userResponseDto.getId(), result.getId());
        verify(roleRepository, times(1)).findAllById(anyIterable());
        verify(roleRepository, never()).findByRoleName(anyString());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_UsernameAlreadyExists_ThrowsException() {
        when(userAccountRepository.findByUsername(registerRequestDto.getUsername())).thenReturn(Optional.of(userAccount));

        assertThrows(UsernameAlreadyTakenException.class, () -> userService.createUser(registerRequestDto));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_EmailAlreadyExists_ThrowsException() {
        when(userAccountRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userAccountRepository.findByEmail(registerRequestDto.getEmail())).thenReturn(Optional.of(userAccount));

        assertThrows(EmailAlreadyInUseException.class, () -> userService.createUser(registerRequestDto));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_RoleNotFound_ThrowsException() {
        registerRequestDto.setRoleIds(new HashSet<>(Collections.singletonList(999)));
        when(userAccountRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userAccountRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(roleRepository.findAllById(anyIterable())).thenReturn(Collections.emptyList());

        when(modelMapper.map(any(RegisterRequestDto.class), eq(User.class))).thenReturn(new User());
        when(modelMapper.map(any(RegisterRequestDto.class), eq(UserAccount.class))).thenReturn(new UserAccount());

        assertThrows(RolesNotFoundException.class, () -> userService.createUser(registerRequestDto));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUserById_Success() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(modelMapper.map(user, UserResponseDto.class)).thenReturn(userResponseDto);

        UserResponseDto result = userService.getUserById(user.getId());

        assertNotNull(result);
        assertEquals(userResponseDto.getId(), result.getId());
        verify(userRepository, times(1)).findById(user.getId());
    }

    @Test
    void getUserById_NotFound_ThrowsException() {
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(999));
    }

    @Test
    void getAllUsers_Success() {
        when(userRepository.findAll()).thenReturn(Collections.singletonList(user));
        when(modelMapper.map(user, UserResponseDto.class)).thenReturn(userResponseDto);

        List<UserResponseDto> result = userService.getAllUsers();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(userResponseDto.getId(), result.get(0).getId());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void updateUser_Success() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(roleRepository.findAllById(anyIterable())).thenReturn(Collections.singletonList(userRole));

        doAnswer(invocation -> {
            UserRequestDto source = invocation.getArgument(0);
            User destination = invocation.getArgument(1);
            destination.setFirstName(source.getFirstName());
            destination.setLastName(source.getLastName());
            destination.setSurname(source.getSurname());
            destination.setIsActive(source.getIsActive());
            destination.setUpdatedAt(LocalDateTime.now());
            return null;
        }).when(modelMapper).map(any(UserRequestDto.class), eq(user)); 

        when(userRepository.save(any(User.class))).thenReturn(user);
        when(modelMapper.map(user, UserResponseDto.class)).thenReturn(userResponseDto);

        UserResponseDto result = userService.updateUser(user.getId(), userRequestDto);

        assertNotNull(result);
        verify(modelMapper, times(1)).map(userRequestDto, user);
        verify(userRepository, times(1)).findById(user.getId());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void updateUser_NotFound_ThrowsException() {
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.updateUser(999, userRequestDto));
    }

    @Test
    void updateUser_RoleNotFound_ThrowsException() {
        userRequestDto.setRoleIds(new HashSet<>(Collections.singletonList(999)));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(roleRepository.findAllById(anyIterable())).thenReturn(Collections.emptyList());

        assertThrows(RolesNotFoundException.class, () -> userService.updateUser(user.getId(), userRequestDto));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUser_Success() {
        when(userRepository.existsById(user.getId())).thenReturn(true);
        doNothing().when(userRepository).deleteById(user.getId());

        userService.deleteUser(user.getId());

        verify(userRepository, times(1)).existsById(user.getId());
        verify(userRepository, times(1)).deleteById(user.getId());
    }

    @Test
    void deleteUser_NotFound_ThrowsException() {
        when(userRepository.existsById(anyInt())).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(999));
        verify(userRepository, never()).deleteById(anyInt());
    }
}
