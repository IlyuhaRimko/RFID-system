package com.example.rfid_backend.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.rfid_backend.config.AppRoles;
import com.example.rfid_backend.dto.RegisterRequestDto;
import com.example.rfid_backend.dto.UserRequestDto;
import com.example.rfid_backend.dto.UserResponseDto;
import com.example.rfid_backend.exception.DefaultRoleNotFoundException;
import com.example.rfid_backend.exception.EmailAlreadyInUseException;
import com.example.rfid_backend.exception.RolesNotFoundException;
import com.example.rfid_backend.exception.UserNotFoundException;
import com.example.rfid_backend.exception.UsernameAlreadyTakenException;
import com.example.rfid_backend.interfaces.EmailService;
import com.example.rfid_backend.interfaces.UserService;
import com.example.rfid_backend.model.Contact;
import com.example.rfid_backend.model.MobileKey;
import com.example.rfid_backend.model.RfidKey;
import com.example.rfid_backend.model.Role;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.model.UserAccount;
import com.example.rfid_backend.repository.MobileKeyRepository;
import com.example.rfid_backend.repository.RfidKeyRepository;
import com.example.rfid_backend.repository.RoleRepository;
import com.example.rfid_backend.repository.UserAccountRepository;
import com.example.rfid_backend.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final RfidKeyRepository rfidKeyRepository;
    private final MobileKeyRepository mobileKeyRepository; 

    private final EmailService emailService;

    @Override
    public UserResponseDto getUserByUsername(String username) {
        UserAccount userAccount = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        User user = userAccount.getUser();
        if (user == null) {
            throw new UsernameNotFoundException("User profile not found for username: " + username);
        }
        
        return convertToUserResponseDto(user);
    }


    @Transactional
    @Override
    public UserResponseDto createUser(RegisterRequestDto requestDto) {
        if (userAccountRepository.findByUsername(requestDto.getUsername()).isPresent()) {
            throw new UsernameAlreadyTakenException(requestDto.getUsername());
        }
        if (userAccountRepository.findByEmail(requestDto.getEmail()).isPresent()) {
            throw new EmailAlreadyInUseException(requestDto.getEmail());
        }

        User user = modelMapper.map(requestDto, User.class);
        user.setIsActive(true);

        UserAccount userAccount = modelMapper.map(requestDto, UserAccount.class);
        if (requestDto.getPassword() != null && !requestDto.getPassword().isEmpty()) {
            userAccount.setPassword(passwordEncoder.encode(requestDto.getPassword()));
            user.setIsAccountActivated(true); // Админ сразу задал пароль -> аккаунт активирован
        } else {
            userAccount.setPassword(null); // Пользователь установит пароль позже
            user.setIsAccountActivated(false); // Ждем, пока пользователь перейдет по ссылке
        }

        user.setUserAccount(userAccount);
        userAccount.setUser(user);

        Set<Role> roles = new HashSet<>();
        if (requestDto.getRoleIds() != null && !requestDto.getRoleIds().isEmpty()) {
            roles = new HashSet<>(roleRepository.findAllById(requestDto.getRoleIds()));
            if (roles.size() != requestDto.getRoleIds().size()) {
                throw new RolesNotFoundException();
            }
        } else {
            Role defaultUserRole = roleRepository.findByRoleName(AppRoles.USER.name())
                    .orElseThrow(() -> new DefaultRoleNotFoundException(AppRoles.USER.name()));
            roles.add(defaultUserRole);
        }
        user.setRoles(roles);

        if (requestDto.getContacts() != null && !requestDto.getContacts().isEmpty()) {
            Set<Contact> contacts = requestDto.getContacts().stream()
                    .map(contactDto -> modelMapper.map(contactDto, Contact.class))
                    .peek(contact -> contact.setUser(user)) 
                    .collect(Collectors.toSet());
            user.setContacts(contacts);
        }

        User savedUser = userRepository.save(user);

        if (!savedUser.getIsAccountActivated() && requestDto.getEmail() != null) {
            emailService.sendWelcomeNewUserEmail(requestDto.getEmail(), requestDto.getUsername());
        }

        return convertToUserResponseDto(savedUser);
    }

    @Override
    public UserResponseDto getUserById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return convertToUserResponseDto(user);
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToUserResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public UserResponseDto updateUser(Integer id, UserRequestDto requestDto) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        modelMapper.map(requestDto, existingUser);

        if (requestDto.getRoleIds() != null) {
            Set<Role> updatedRoles = new HashSet<>(roleRepository.findAllById(requestDto.getRoleIds()));
            if (updatedRoles.size() != requestDto.getRoleIds().size()) {
                throw new RolesNotFoundException();
            }
            existingUser.setRoles(updatedRoles);
        }

        User updatedUser = userRepository.save(existingUser);
        return convertToUserResponseDto(updatedUser);
    }

    @Transactional
    @Override
    public void deleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // ← ДОБАВЛЕНО: Отвязываем все RFID-ключи перед удалением пользователя
        List<RfidKey> userKeys = rfidKeyRepository.findByUserId(id);
        for (RfidKey key : userKeys) {
            key.setUser(null);
            key.setAssignedAt(null);
        }
        if (!userKeys.isEmpty()) {
            rfidKeyRepository.saveAll(userKeys);
        }

        List<MobileKey> mobileKeys = mobileKeyRepository.findByUserId(id);
        for (MobileKey key : mobileKeys) {
            key.setUser(null);
            key.setAssignedAt(null);
            key.setIsActive(false); // Обязательно деактивируем мобильный пропуск
        }
        if (!mobileKeys.isEmpty()) {
            mobileKeyRepository.saveAll(mobileKeys);
        }

        userRepository.delete(user);
    }

    @Transactional
    @Override
    public UserResponseDto toggleBanStatus(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        user.setIsActive(!user.getIsActive());

        User updatedUser = userRepository.save(user);
        return convertToUserResponseDto(updatedUser);
    }

    private UserResponseDto convertToUserResponseDto(User user) {
        return modelMapper.map(user, UserResponseDto.class);
    }
}
