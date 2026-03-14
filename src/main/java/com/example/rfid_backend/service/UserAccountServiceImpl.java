package com.example.rfid_backend.service;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.rfid_backend.dto.UserAccountRequestDto;
import com.example.rfid_backend.dto.UserAccountResponseDto;
import com.example.rfid_backend.exception.EmailAlreadyInUseException;
import com.example.rfid_backend.exception.UserAccountNotFoundException;
import com.example.rfid_backend.exception.UsernameAlreadyTakenException;
import com.example.rfid_backend.interfaces.UserAccountService;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.model.UserAccount;
import com.example.rfid_backend.repository.UserAccountRepository;
import com.example.rfid_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserAccountServiceImpl implements UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    

    @Override
    public UserAccountResponseDto getUserAccountByUserId(Integer userId) {
        UserAccount userAccount = userRepository.findById(userId)
            .map(User::getUserAccount)
            .orElseThrow(() -> new UserAccountNotFoundException(userId)); 

        return convertToUserAccountResponseDto(userAccount);
    }

    @Override
    @Transactional 
    public UserAccountResponseDto updateUserAccount(Integer userId, UserAccountRequestDto requestDto) {
        UserAccount existingUserAccount = userRepository.findById(userId)
            .map(User::getUserAccount)
            .orElseThrow(() -> new UserAccountNotFoundException(userId)); 

        userAccountRepository.findByUsername(requestDto.getUsername())
            .map(UserAccount::getId)
            .filter(id -> !id.equals(existingUserAccount.getId())) 
            .ifPresent(id -> {
                throw new UsernameAlreadyTakenException(requestDto.getUsername()); 
            });

        userAccountRepository.findByEmail(requestDto.getEmail())
            .map(UserAccount::getId)
            .filter(id -> !id.equals(existingUserAccount.getId())) 
            .ifPresent(id -> {
                throw new EmailAlreadyInUseException(requestDto.getEmail()); 
            });

        String oldPassword = existingUserAccount.getPassword();
        modelMapper.map(requestDto, existingUserAccount);
        
        if (requestDto.getPassword() != null && !requestDto.getPassword().isBlank()) {
            existingUserAccount.setPassword(passwordEncoder.encode(requestDto.getPassword()));
        } else {
            existingUserAccount.setPassword(oldPassword);
        }

        UserAccount updated = userAccountRepository.save(existingUserAccount);
        return convertToUserAccountResponseDto(updated);
    }

    private UserAccountResponseDto convertToUserAccountResponseDto(UserAccount userAccount) {
        return modelMapper.map(userAccount, UserAccountResponseDto.class);
    }
}
