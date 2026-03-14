package com.example.rfid_backend.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventLogRequestDto {
    @NotBlank(message = "Тип события не может быть пустым")
    @Pattern(regexp = "I|O",
             message = "Тип события должен быть одним из: I, O")
    private String type;

    @NotBlank(message = "Статус события не может быть пустым")
    @Pattern(regexp = "ACCESS_GRANTED|ACCESS_DENIED|KEY_ASSIGNED|KEY_REVOKED|SYSTEM_ERROR",
             message = "Статус события должен быть одним из: ACCESS_GRANTED, ACCESS_DENIED, KEY_ASSIGNED, KEY_REVOKED, SYSTEM_ERROR")
    private String eventStatus;

    private Integer rfidKeyId;

    private Integer userId;
    
    private Integer mobileKeyId;
}
