package com.example.rfid_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor; 

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactRequestDto {
    private Integer id;

    @NotBlank(message = "Тип контакта не может быть пустым")
    @Pattern(regexp = "PHONE|ADDRESS", message = "Тип контакта должен быть PHONE или ADDRESS") 
    private String type;

    @NotBlank(message = "Значение контакта не может быть пустым")
    @Size(max = 255, message = "Значение контакта должно быть не более 255 символов")
    private String value;
}