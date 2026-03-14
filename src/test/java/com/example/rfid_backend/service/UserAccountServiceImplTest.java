package com.example.rfid_backend.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.example.rfid_backend.dto.UserAccountRequestDto;
import com.example.rfid_backend.dto.UserAccountResponseDto;
import com.example.rfid_backend.exception.EmailAlreadyInUseException;
import com.example.rfid_backend.exception.ErrorMessage;
import com.example.rfid_backend.exception.UserAccountNotFoundException;
import com.example.rfid_backend.exception.UsernameAlreadyTakenException; 
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.model.UserAccount;
import com.example.rfid_backend.repository.UserAccountRepository;
import com.example.rfid_backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserAccountServiceImplTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private UserAccountServiceImpl userAccountService;

    private User user;
    private UserAccount userAccount;
    private UserAccountRequestDto requestDto;
    private UserAccountResponseDto userAccountResponseDto;

    @BeforeEach
    void setUp() {
        userAccount = UserAccount.builder()
                .id(1)
                .username("testuser")
                .email("test@example.com")
                .password("hashedpassword")
                .build();

        user = User.builder()
                .id(1)
                .firstName("Test")
                .lastName("User")
                .userAccount(userAccount)
                .build();

        userAccount.setUser(user);

        requestDto = UserAccountRequestDto.builder()
                .username("updateduser")
                .email("updated@example.com")
                .password("newhashedpassword")
                .build();

        userAccountResponseDto = UserAccountResponseDto.builder()
                .id(userAccount.getId())
                .username(userAccount.getUsername())
                .email(userAccount.getEmail())
                .build();
    }

    @Test
    void getUserAccountByUserId_Success() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(modelMapper.map(any(UserAccount.class), eq(UserAccountResponseDto.class))).thenReturn(userAccountResponseDto);

        UserAccountResponseDto result = userAccountService.getUserAccountByUserId(user.getId());

        assertNotNull(result);
        assertEquals(userAccountResponseDto.getUsername(), result.getUsername());
        assertEquals(userAccountResponseDto.getEmail(), result.getEmail());

        verify(userRepository, times(1)).findById(user.getId());
        verify(modelMapper, times(1)).map(any(UserAccount.class), eq(UserAccountResponseDto.class));
    }

    @Test
    void getUserAccountByUserId_NotFound() {
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        UserAccountNotFoundException exception = assertThrows(UserAccountNotFoundException.class,
                () -> userAccountService.getUserAccountByUserId(999));

        assertEquals(ErrorMessage.ACCOUNT_NOT_FOUND_BY_USER_ID.format(999), exception.getMessage());
    }

    @Test
    void updateUserAccount_Success() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userAccountRepository.findByUsername(requestDto.getUsername())).thenReturn(Optional.empty());
        when(userAccountRepository.findByEmail(requestDto.getEmail())).thenReturn(Optional.empty());
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        doAnswer(invocation -> {
            UserAccountRequestDto source = invocation.getArgument(0);
            UserAccount destination = invocation.getArgument(1);
            destination.setUsername(source.getUsername());
            destination.setEmail(source.getEmail());
            destination.setPassword(source.getPassword());
            return null;
        }).when(modelMapper).map(any(UserAccountRequestDto.class), eq(userAccount));

        UserAccountResponseDto updatedUserAccountResponseDto = UserAccountResponseDto.builder()
                .id(userAccount.getId())
                .username(requestDto.getUsername())
                .email(requestDto.getEmail())
                .build();
        when(modelMapper.map(any(UserAccount.class), eq(UserAccountResponseDto.class))).thenReturn(updatedUserAccountResponseDto);

        UserAccountResponseDto result = userAccountService.updateUserAccount(user.getId(), requestDto);

        assertNotNull(result);
        assertEquals(requestDto.getUsername(), result.getUsername());
        assertEquals(requestDto.getEmail(), result.getEmail());

        verify(userRepository, times(1)).findById(user.getId());
        verify(userAccountRepository, times(1)).findByUsername(requestDto.getUsername());
        verify(userAccountRepository, times(1)).findByEmail(requestDto.getEmail());
        verify(userAccountRepository, times(1)).save(any(UserAccount.class));
        verify(modelMapper, times(1)).map(any(UserAccountRequestDto.class), eq(userAccount));
        verify(modelMapper, times(1)).map(any(UserAccount.class), eq(UserAccountResponseDto.class));
    }

    @Test
    void updateUserAccount_UsernameConflict() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        UserAccount anotherUserAccount = UserAccount.builder().id(2).username("updateduser").email("another@example.com").password("pwd").build();
        when(userAccountRepository.findByUsername(requestDto.getUsername())).thenReturn(Optional.of(anotherUserAccount));

        UsernameAlreadyTakenException exception = assertThrows(UsernameAlreadyTakenException.class,
                () -> userAccountService.updateUserAccount(user.getId(), requestDto));

        assertEquals(ErrorMessage.USERNAME_ALREADY_TAKEN.format(requestDto.getUsername()), exception.getMessage());
    }

    @Test
    void updateUserAccount_EmailConflict() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userAccountRepository.findByUsername(requestDto.getUsername())).thenReturn(Optional.empty()); 
        UserAccount anotherUserAccount = UserAccount.builder().id(2).username("anotheruser").email("updated@example.com").password("pwd").build();
        when(userAccountRepository.findByEmail(requestDto.getEmail())).thenReturn(Optional.of(anotherUserAccount));

        EmailAlreadyInUseException exception = assertThrows(EmailAlreadyInUseException.class,
                () -> userAccountService.updateUserAccount(user.getId(), requestDto));

        assertEquals(ErrorMessage.EMAIL_ALREADY_IN_USE.format(requestDto.getEmail()), exception.getMessage());
    }
}
