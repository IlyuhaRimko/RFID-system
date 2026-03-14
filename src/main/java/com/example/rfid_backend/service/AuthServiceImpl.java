package com.example.rfid_backend.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.rfid_backend.dto.LoginRequestDto;
import com.example.rfid_backend.dto.LoginResponseDto;
import com.example.rfid_backend.dto.TokenActivationRequestDto;
import com.example.rfid_backend.dto.UserStatusRequestDto;
import com.example.rfid_backend.exception.ErrorMessage;
import com.example.rfid_backend.exception.InvalidAccountStateException;
import com.example.rfid_backend.exception.InvalidCredentialsException;
import com.example.rfid_backend.exception.InvalidTokenException;
import com.example.rfid_backend.exception.TokenExpiredException;
import com.example.rfid_backend.exception.UserAccountNotFoundException;
import com.example.rfid_backend.exception.UserNotActiveException;
import com.example.rfid_backend.interfaces.AuthService;
import com.example.rfid_backend.interfaces.EmailService;
import com.example.rfid_backend.model.Role;
import com.example.rfid_backend.model.User;
import com.example.rfid_backend.model.UserAccount;
import com.example.rfid_backend.model.VerificationToken;
import com.example.rfid_backend.repository.UserAccountRepository;
import com.example.rfid_backend.repository.VerificationTokenRepository;
import com.example.rfid_backend.security.JwtUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserAccountRepository userAccountRepository;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponseDto login(LoginRequestDto request) {
        String loginInput = request.getUsername().trim();
        
        UserAccount account = findAccountByLogin(loginInput)
            .orElseThrow(() -> new InvalidCredentialsException());

        validatePassword(request.getPassword(), account);
        User user = validateUserActive(account.getUser());

        validateAdminRole(user);

        boolean remember = Boolean.TRUE.equals(request.getRememberMe());
        String token = jwtUtil.generateToken(
            account.getUsername(), 
            user.getId(), 
            "ADMIN", 
            remember
        );

        return LoginResponseDto.builder()
            .token(token)
            .userId(user.getId())
            .username(account.getUsername())
            .role("ADMIN")
            .build();
    }

    @Override
    public LoginResponseDto mobileLogin(LoginRequestDto request) {
        String loginInput = request.getUsername().trim();
        
        UserAccount account = findAccountByLogin(loginInput)
            .orElseThrow(() -> new InvalidCredentialsException());

        validatePassword(request.getPassword(), account);
        User user = validateUserActive(account.getUser());

        String userRole = determineUserRole(user);

        boolean remember = Boolean.TRUE.equals(request.getRememberMe());
        String token = jwtUtil.generateToken(
            account.getUsername(), 
            user.getId(), 
            userRole, 
            remember
        );

        return LoginResponseDto.builder()
            .token(token)
            .userId(user.getId())
            .username(account.getUsername())
            .role(userRole)
            .build();
    }

    @Override
    @Transactional
    public String activateByToken(@Valid TokenActivationRequestDto request) {
        VerificationToken verificationToken = tokenRepository.findByToken(request.getToken())
            .orElseThrow(() -> new InvalidTokenException(request.getToken()));

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }

        User user = verificationToken.getUser();
        UserAccount account = getUserAccount(user);

        account.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setIsAccountActivated(true);

        userAccountRepository.save(account);
        tokenRepository.delete(verificationToken);

        return "Account activated successfully";
    }

    @Override
    @Transactional
    public String resetPassword(@Valid TokenActivationRequestDto request) {
        VerificationToken verificationToken = tokenRepository.findByToken(request.getToken())
            .orElseThrow(() -> new InvalidTokenException(request.getToken()));

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }

        User user = verificationToken.getUser();
        UserAccount account = getUserAccount(user);

        account.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setIsAccountActivated(true);

        userAccountRepository.save(account);
        tokenRepository.delete(verificationToken);

        return "Пароль успешно изменен";
    }

    @Override
    public String requestActivationEmail(@Valid UserStatusRequestDto request) {
        UserAccount account = userAccountRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new UserAccountNotFoundException(0)); // Или можно добавить конструктор с email

        if (account.getPassword() != null && !account.getPassword().isEmpty()) {
            throw new InvalidAccountStateException(ErrorMessage.ACCOUNT_ALREADY_ACTIVATED.format());
        }

        User user = account.getUser();
        createAndSendActivationToken(user, account.getEmail());

        return "Activation email sent to " + request.getEmail();
    }

    @Override
    public String requestPasswordReset(@Valid UserStatusRequestDto request) {
        UserAccount account = userAccountRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new UserAccountNotFoundException(0)); // Или можно добавить конструктор с email

        if (account.getPassword() == null || account.getPassword().isEmpty()) {
            throw new InvalidAccountStateException(ErrorMessage.ACCOUNT_NOT_ACTIVATED.format());
        }

        User user = account.getUser();
        createAndSendResetToken(user, account.getEmail());

        return "Письмо для сброса пароля отправлено на " + request.getEmail();
    }

    // ================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ==================
    
    private Optional<UserAccount> findAccountByLogin(String loginInput) {
        return userAccountRepository.findByUsername(loginInput)
            .or(() -> userAccountRepository.findByEmail(loginInput));
    }

    private void validatePassword(String rawPassword, UserAccount account) {
        if (!passwordEncoder.matches(rawPassword, account.getPassword())) {
            throw new InvalidCredentialsException();
        }
    }

    private User validateUserActive(User user) {
        if (user == null || !user.getIsActive()) {
            throw new UserNotActiveException();
        }
        return user;
    }

    private void validateAdminRole(User user) {
        boolean isAdmin = user.getRoles().stream()
            .map(Role::getRoleName)
            .anyMatch(role -> "ADMIN".equalsIgnoreCase(role));

        if (!isAdmin) {
            throw new InvalidAccountStateException(ErrorMessage.ACCESS_DENIED_ADMIN_REQUIRED.format());
        }
    }

    private String determineUserRole(User user) {
        return user.getRoles().stream()
            .map(Role::getRoleName)
            .filter(r -> "ADMIN".equalsIgnoreCase(r))
            .findFirst()
            .orElse(user.getRoles().stream()
                .findFirst()
                .map(Role::getRoleName)
                .orElse("USER"));
    }

    private UserAccount getUserAccount(User user) {
        UserAccount account = user.getUserAccount();
        if (account == null) {
            throw new UserAccountNotFoundException(user.getId());
        }
        return account;
    }

    private void createAndSendActivationToken(User user, String email) {
        tokenRepository.findByUser(user).ifPresent(tokenRepository::delete);
        VerificationToken newToken = new VerificationToken(user);
        tokenRepository.save(newToken);
        emailService.sendActivationEmail(email, newToken.getToken());
    }

    private void createAndSendResetToken(User user, String email) {
        tokenRepository.findByUser(user).ifPresent(tokenRepository::delete);
        VerificationToken newToken = new VerificationToken(user);
        tokenRepository.save(newToken);
        emailService.sendPasswordResetEmail(email, newToken.getToken());
    }
}
