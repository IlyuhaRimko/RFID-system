package com.example.rfid_backend.dto;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequestDto {
    @NotBlank(message = "Имя не может быть пустым")
    @Size(max = 100, message = "Имя должно быть не более 100 символов")
    private String firstName;

    @NotBlank(message = "Фамилия не может быть пустой")
    @Size(max = 100, message = "Фамилия должна быть не более 100 символов")
    private String lastName;

    @Size(max = 100, message = "Отчество должно быть не более 100 символов")
    private String surname;

    @NotBlank(message = "Имя пользователя не может быть пустым")
    @Size(min = 4, max = 50, message = "Имя пользователя должно быть от 4 до 50 символов")
    private String username;

    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Некорректный формат email")
    @Size(max = 100, message = "Email должен быть не более 100 символов")
    private String email;

    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 6, message = "Пароль должен быть не менее 6 символов")
    private String password;

    private Set<ContactRequestDto> contacts;

    private Set<Integer> roleIds;
}