package com.example.rfid_backend.exception;

public enum ErrorMessage {
    USER_NOT_FOUND("Пользователь не найден с ID: %d"),
    CONTACT_NOT_FOUND("Контакт не найден с ID: %d"),
    RFID_KEY_NOT_FOUND("RFID-ключ не найден с ID: %d"),
    EVENT_LOG_NOT_FOUND("Запись журнала событий не найдена с ID: %d"),
    RFID_UID_EXISTS("RFID UID уже существует: %s"),
    NEW_RFID_UID_EXISTS("Новый RFID UID уже существует: %s"),
    ROLE_ALREADY_EXISTS("Роль с таким именем уже существует: %s"),
    ROLE_NOT_FOUND("Роль не найдена с ID: %d"),
    ACCOUNT_NOT_FOUND_BY_USER_ID("Учетная запись пользователя не найдена для ID пользователя: %d"),
    USERNAME_ALREADY_TAKEN("Имя пользователя '%s' уже занято другим аккаунтом."),
    EMAIL_ALREADY_IN_USE("Email '%s' уже используется другим аккаунтом."),
    USERNAME_TAKEN("Имя пользователя уже занято"),
    EMAIL_IN_USE("Email уже используется"),
    ROLES_NOT_FOUND("Одна или несколько ролей не найдены."),
    DEFAULT_ROLE_NOT_FOUND("Роль '%s' не найдена. Пожалуйста, убедитесь, что она создана при запуске приложения."),
    USER_NOT_FOUND_BY_ID("Пользователь не найден с ID: %d"),
    INVALID_TOKEN("Недействительный токен: %s"),
    TOKEN_EXPIRED("Срок действия токена истек"),
    USER_INACTIVE("Пользователь заблокирован или неактивен"),
    ACCESS_DENIED_ADMIN_REQUIRED("Отказано в доступе. Требуются права администратора."),
    ACCOUNT_ALREADY_ACTIVATED("Аккаунт уже активирован. Пожалуйста, войдите в систему."),
    ACCOUNT_NOT_ACTIVATED("Аккаунт еще не активирован. Сначала пройдите активацию.");

    private final String template;

    ErrorMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}  